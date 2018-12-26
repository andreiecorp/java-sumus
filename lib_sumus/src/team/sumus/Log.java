package team.sumus;

import java.io.PrintStream;
import java.time.LocalTime;

/** @deprecated Use <b>"team.susmus.Sys"</b> class instead */
@Deprecated 
public abstract class Log {
	static PrintStream xout;
	static boolean debug = false;

	public static void setup(PrintStream xout) {
		Log.xout = xout;
	}

	public static void debug(boolean on) {
		debug = on;
	}

	public static void message(String format, Object... args) {
		String s = String.format(format, args);
		System.out.print(s);
		if (xout != null)
			xout.print(s);
	}

	public static void message_debug(String format, Object... args) {
		if (debug)
			message(format, args);
	}

	public static void message_time(String format, Object... args) {
		String time = String.format("%tT ", LocalTime.now());
		message(time + " ");
		message(format, args);
	}

	public static void error(Exception e, String format, Object... args) {
		if (e != null)
			e.printStackTrace();
		if (format != null)
			message(format, args);
		throw new Error();
	}

}
