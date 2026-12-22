package states;

import java.util.ArrayList;
import java.util.List;
import java.util.logging.Handler;
import java.util.logging.LogRecord;

/* A log handler that simply stores all log records it receives,
 * so that tests can inspect what has been logged.
 */
public class RecordingHandler extends Handler {

	public final List<LogRecord> records = new ArrayList<>();

	@Override public void publish(LogRecord logRecord) { records.add(logRecord); }
	@Override public void flush() { /* nothing to flush: records are kept in memory */ }
	@Override public void close() { /* nothing to close */ }

	// the messages of all records, in the order in which they were logged
	public List<String> messages() {
		return records.stream().map(LogRecord::getMessage).toList();
	}

}
