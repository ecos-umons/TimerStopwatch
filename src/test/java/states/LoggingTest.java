package states;

import java.util.ArrayList;
import java.util.List;
import java.util.logging.Handler;
import java.util.logging.Level;
import java.util.logging.LogRecord;
import java.util.logging.Logger;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

import states.stopwatch.*;
import states.timer.*;

class LoggingTest {

	/* Handler that simply stores all log records it receives,
	 * so that the tests can inspect what has been logged.
	 */
	private static class RecordingHandler extends Handler {
		final List<LogRecord> records = new ArrayList<>();
		@Override public void publish(LogRecord logRecord) { records.add(logRecord); }
		@Override public void flush() {}
		@Override public void close() {}
	}

	// keep a strong reference to the logger, so that its configuration is not garbage collected
	private final Logger logger = Logger.getLogger(ClockState.class.getName());
	private RecordingHandler handler;
	private Context context;

	@BeforeEach
	void setup() {
		context = new Context(); // create the state machine context
		AbstractTimer.resetInitialValues();
		handler = new RecordingHandler();
		logger.addHandler(handler);
	}

	@AfterEach
	void tearDown() {
		logger.removeHandler(handler);
	}

	private List<String> loggedMessages() {
		return handler.records.stream().map(LogRecord::getMessage).toList();
	}

	@Test
	void testTransitionLogsExitAndEntry() {
		// IdleTimer --right--> SetTimer
		context.right();
		assertSame(SetTimer.Instance(), context.currentState);
		// the exit action of the source state is logged before the entry action of the target state
		assertEquals(List.of("exiting " + IdleTimer.class.getName(),
		                     "entering " + SetTimer.class.getName()),
		             loggedMessages());
		for (LogRecord logRecord : handler.records) {
			assertEquals(Level.INFO, logRecord.getLevel());
			assertEquals(ClockState.class.getName(), logRecord.getLoggerName());
		}
	}

	@Test
	void testOverriddenEntryStillLogs() {
		// LaptimeStopwatch overrides entry(), but should still log that it is being entered
		AbstractStopwatch.resetInitialValues();
		context.currentState = RunningStopwatch.Instance();
		context.up(); // RunningStopwatch --up--> LaptimeStopwatch
		assertSame(LaptimeStopwatch.Instance(), context.currentState);
		assertEquals(List.of("exiting " + RunningStopwatch.class.getName(),
		                     "entering " + LaptimeStopwatch.class.getName()),
		             loggedMessages());
	}

	@Test
	void testNoTransitionLogsNothing() {
		// IdleTimer --up--> IdleTimer, since memTimer = 0 (no transition takes place)
		context.up();
		assertSame(IdleTimer.Instance(), context.currentState);
		assertTrue(handler.records.isEmpty());
	}

	@Test
	void testLoggingCanBeDisabled() {
		Level originalLevel = logger.getLevel();
		try {
			logger.setLevel(Level.WARNING); // INFO messages are no longer logged
			context.right();
			assertSame(SetTimer.Instance(), context.currentState);
			assertTrue(handler.records.isEmpty());
		} finally {
			logger.setLevel(originalLevel);
		}
	}

}
