package states;

import java.util.List;
import java.util.logging.Level;
import java.util.logging.LogRecord;
import java.util.logging.Logger;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

import states.stopwatch.*;
import states.timer.*;

class LoggingTest {

	// keep a strong reference to the logger, so that its configuration is not garbage collected
	private final Logger logger = Logger.getLogger(ClockState.class.getName());
	private RecordingHandler handler;
	private Context context;

	@BeforeEach
	void setup() {
		context = new Context(); // create the state machine context
		handler = new RecordingHandler();
		logger.addHandler(handler);
	}

	@AfterEach
	void tearDown() {
		logger.removeHandler(handler);
	}

	@Test
	void testTransitionLogsExitAndEntry() {
		// IdleTimer --right--> SetTimer
		context.right();
		assertSame(SetTimer.getInstance(), context.getCurrentState());
		// the exit action of the source state is logged before the entry action of the target state
		assertEquals(List.of("exiting " + IdleTimer.class.getName(),
		                     "entering " + SetTimer.class.getName()),
		             handler.messages());
		for (LogRecord logRecord : handler.records) {
			assertEquals(Level.INFO, logRecord.getLevel());
			assertEquals(ClockState.class.getName(), logRecord.getLoggerName());
		}
	}

	@Test
	void testOverriddenEntryStillLogs() {
		// LaptimeStopwatch overrides entry(), but should still log that it is being entered
		context.left(); // go to stopwatch mode
		context.up(); // RunningStopwatch
		handler.records.clear(); // only record what happens from now on
		context.up(); // RunningStopwatch --up--> LaptimeStopwatch
		assertSame(LaptimeStopwatch.getInstance(), context.getCurrentState());
		assertEquals(List.of("exiting " + RunningStopwatch.class.getName(),
		                     "entering " + LaptimeStopwatch.class.getName()),
		             handler.messages());
	}

	@Test
	void testNoTransitionLogsNothing() {
		// IdleTimer --up--> IdleTimer, since memTimer = 0 (no transition takes place)
		context.up();
		assertSame(IdleTimer.getInstance(), context.getCurrentState());
		assertTrue(handler.records.isEmpty());
	}

	@Test
	void testLoggingCanBeDisabled() {
		Level originalLevel = logger.getLevel();
		try {
			logger.setLevel(Level.WARNING); // INFO messages are no longer logged
			context.right();
			assertSame(SetTimer.getInstance(), context.getCurrentState());
			assertTrue(handler.records.isEmpty());
		} finally {
			logger.setLevel(originalLevel);
		}
	}

}
