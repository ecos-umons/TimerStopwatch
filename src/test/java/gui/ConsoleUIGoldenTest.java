package gui;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

import states.Context;
import states.stopwatch.AbstractStopwatch;
import states.timer.AbstractTimer;

/* "Golden file" test: runs a complete console session with the commands in
 * src/test/resources/console/session-input.txt, and compares the output with
 * src/test/resources/console/session-expected.txt.
 * The bell character (which is invisible) is written as <BELL> in the expected output.
 * This test fails on every change of the output format: in that case, check that the change
 * is intended, and then update session-expected.txt accordingly.
 */
class ConsoleUIGoldenTest {

	private static final String INPUT = "/console/session-input.txt";
	private static final String EXPECTED = "/console/session-expected.txt";

	private static BufferedReader resource(String name) {
		InputStream stream = ConsoleUIGoldenTest.class.getResourceAsStream(name);
		assertNotNull(stream, "missing test resource " + name);
		return new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8));
	}

	@Test
	void testCompleteSession() throws IOException {
		Context c = new Context();
		AbstractTimer.resetInitialValues();
		AbstractStopwatch.resetInitialValues();
		ByteArrayOutputStream bytes = new ByteArrayOutputStream();
		ConsoleUI ui = new ConsoleUI(c, new PrintStream(bytes, true, StandardCharsets.UTF_8));

		try (BufferedReader input = resource(INPUT)) {
			ui.run(input);
		}

		List<String> actual = bytes.toString(StandardCharsets.UTF_8).replace("\u0007", "<BELL>").lines().toList();
		List<String> expected;
		try (BufferedReader file = resource(EXPECTED)) {
			expected = file.lines().toList();
		}
		// compare as text, so that a failure shows a readable difference
		assertEquals(String.join("\n", expected), String.join("\n", actual));
	}

}
