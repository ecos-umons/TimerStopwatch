package gui;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.util.List;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

import states.Context;
import states.stopwatch.*;
import states.timer.*;

/* Tests for the text-based console user interface in manual mode:
 * the clock only advances when the user enters a tick command.
 * - the exact format of the status line is only tested by the statusLine tests;
 * - the effect of the commands is tested on the state machine, independently of the format;
 * - a complete session is compared with the expected output in ConsoleUIGoldenTest.
 */
class ConsoleUITest {

	private static final char BELL = '\u0007';

	private Context c;
	private ByteArrayOutputStream bytes;
	private ConsoleUI ui;

	@BeforeEach
	void setup() {
		c = new Context();
		//before each test, reset the timer values to avoid interference between tests:
		AbstractTimer.resetInitialValues();
		AbstractStopwatch.resetInitialValues();
		bytes = new ByteArrayOutputStream();
		ui = new ConsoleUI(c, new PrintStream(bytes, true, StandardCharsets.UTF_8));
	}

	// the lines printed so far (independent of the line separator of the OS)
	private List<String> output() {
		return bytes.toString(StandardCharsets.UTF_8).lines().toList();
	}

	private String lastLine() {
		List<String> lines = output();
		return lines.get(lines.size() - 1);
	}

	// handle each of the given commands, and check that none of them quits
	private void handleAll(String... commands) {
		for (String command : commands) assertTrue(ui.handle(command), "command " + command);
	}

	// bring the timer from IdleTimer into the RingingTimer state, directly through the context
	private void goToRingingTimer() {
		c.right(); c.tick(); c.right(); // memTimer = 1
		c.up(); c.tick();               // timer = 0, so RunningTimer --> RingingTimer
		assertSame(RingingTimer.Instance(), c.currentState);
	}

	// ---------- the format of the status line ----------

	@Test
	void testStatusLineFormat() {
		assertEquals("[timer] IdleTimer | memTimer = 0 | l: change mode  u: run  r: set", ui.statusLine());
	}

	@Test
	void testStatusLineHidesUnusedButtons() {
		c.left(); // go to stopwatch mode: the right button is unused in ResetStopwatch
		assertEquals("[stopwatch] ResetStopwatch | totalTime = 0 | l: change mode  u: run", ui.statusLine());
	}

	@Test
	void testStatusLineBellWhileRinging() {
		assertEquals(-1, ui.statusLine().indexOf(BELL));
		goToRingingTimer();
		assertEquals(BELL, ui.statusLine().charAt(ui.statusLine().length() - 1));
		c.right(); // reset, so the timer stops ringing
		assertEquals(-1, ui.statusLine().indexOf(BELL));
	}

	@Test
	void testPrintStatus() {
		ui.printStatus();
		assertEquals(List.of(ui.statusLine()), output());
	}

	// ---------- the effect of the commands ----------

	@Test
	void testButtonCommands() {
		handleAll("r"); // IdleTimer --right--> SetTimer
		assertSame(SetTimer.Instance(), c.currentState);
		handleAll("u"); // memTimer + 5
		assertEquals(5, AbstractTimer.getMemTimer());
		handleAll("l"); // reset memTimer
		assertEquals(0, AbstractTimer.getMemTimer());
	}

	@Test
	void testEachCommandPrintsNewStatus() {
		handleAll("r");
		assertEquals(ui.statusLine(), lastLine());
		handleAll("t 2");
		assertEquals(ui.statusLine(), lastLine());
		assertEquals(2, output().size()); // one status line per command
	}

	@Test
	void testFullCommandNamesIgnoringCaseAndSpaces() {
		handleAll("  RIGHT ");
		assertSame(SetTimer.Instance(), c.currentState);
		handleAll("Up");
		assertEquals(5, AbstractTimer.getMemTimer());
		handleAll("left");
		assertEquals(0, AbstractTimer.getMemTimer());
		handleAll("TICK  2");
		assertEquals(2, AbstractTimer.getMemTimer());
	}

	@Test
	void testUnusedButtonHasNoEffect() {
		c.left(); // go to stopwatch mode: the right button is unused in ResetStopwatch
		handleAll("r");
		assertSame(ResetStopwatch.Instance(), c.currentState);
	}

	@Test
	void testTickDefaultsToOneTick() {
		handleAll("r", "t");
		assertEquals(1, AbstractTimer.getMemTimer());
		handleAll("tick");
		assertEquals(2, AbstractTimer.getMemTimer());
	}

	@Test
	void testTickWithNumberOfTicks() {
		handleAll("r", "t 3");
		assertEquals(3, AbstractTimer.getMemTimer());
		handleAll("tick   4");
		assertEquals(7, AbstractTimer.getMemTimer());
	}

	@Test
	void testInvalidNumberOfTicks() {
		handleAll("r");
		for (String command : List.of("t x", "t 0", "t -2")) {
			handleAll(command);
			assertTrue(lastLine().startsWith("Invalid"), command);
		}
		assertEquals(0, AbstractTimer.getMemTimer()); // no ticks have been executed
	}

	@Test
	void testUnknownCommand() {
		handleAll("jump");
		assertSame(IdleTimer.Instance(), c.currentState);
		assertTrue(lastLine().startsWith("Unknown"));
	}

	@Test
	void testStatusCommandAndEmptyLine() {
		handleAll("s", "");
		assertEquals(List.of(ui.statusLine(), ui.statusLine()), output());
		assertSame(IdleTimer.Instance(), c.currentState);
	}

	@Test
	void testHelp() {
		handleAll("h");
		assertEquals(List.of(ConsoleUI.HELP), output());
	}

	@Test
	void testQuit() {
		assertFalse(ui.handle("q"));
		assertFalse(ui.handle("quit"));
	}

	// ---------- reading the commands from the input ----------

	@Test
	void testRunStopsAtQuit() {
		ui.run(new BufferedReader(new StringReader("r\nq\nr\n")));
		assertSame(SetTimer.Instance(), c.currentState); // the command after q is ignored
		assertEquals(3, output().size()); // help hint, initial status, and status after r
	}

	@Test
	void testRunStopsAtEndOfInput() {
		ui.run(new BufferedReader(new StringReader("r\nt 2")));
		assertSame(SetTimer.Instance(), c.currentState);
		assertEquals(2, AbstractTimer.getMemTimer());
	}

}
