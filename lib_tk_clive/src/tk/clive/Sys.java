package tk.clive;

import java.io.PrintStream;
import java.time.LocalTime;

public abstract class Sys {
	
	static PrintStream xout;

	public static void msg(String format, Object... args) {
		System.out.printf(format, args);
	}

	public static void set_log(PrintStream xout) {
		Sys.xout = xout;
	}

	public static void log(String format, Object... args) {
		String s = String.format(format, args);
		System.out.print(s);
		if (xout != null)
			xout.print(s);
	}

	public static String format_time() {
		return String.format("%tT ", LocalTime.now());
	}

	public static String format_hex(byte[] a) {
		String s = "";
		for (int i = 0; i < a.length; i++)
			s += String.format("%02X", a[i]);
		return s;
	}

	public static String format_hex_bw(byte[] a) {
		String s = "";
		for (int i = a.length - 1; i >= 0; i--)
			s += String.format("%02x", a[i]);
		return s;
	}

	public static void log_time(String format, Object... args) {
		log(format_time() + " ");
		log(format, args);
	}

	public static void log_fail(Exception e, String format, Object... args) {
		if (e != null)
			e.printStackTrace();
		if (format != null)
			log(format, args);
		throw new Error();
	}

}
