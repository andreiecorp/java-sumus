package team.sumus;

import java.io.FileNotFoundException;
import java.io.PrintStream;
import java.nio.file.Paths;
import java.time.LocalTime;
import java.util.Random;

public final class Sys {
	////////////////////////////////////////////////////////////
	// RANDOM

	public static final Random rand = new Random(42);

	////////////////////////////////////////////////////////////
	// ROOT and FileNames

	public static String root = ".";

	/**
	 * Expand short file name
	 * 
	 * @param name
	 * @return
	 */
	public static String fname(String name) {
		return Paths.get(root, name).toString();
	}

	////////////////////////////////////////////////////////////
	// Log messages

	static PrintStream log_out;
	static boolean log_debug = false;

	public static void log_set(PrintStream xout) {
		if (log_out != null)
			log_out.close();
		log_out = xout;
	}

	/**
	 * set extra stream by name
	 * 
	 * @param xname
	 */
	public static void log_name(String xname) {
		if (xname != null) {
			try {
				log_set(new PrintStream(fname(xname)));
			} catch (FileNotFoundException e) {
				// e.printStackTrace();
			}
		} else
			log_set(null);
	}

	/**
	 * Set "debug status" flag
	 * 
	 * @param on
	 */
	public static void log_set_debug(boolean on) {
		log_debug = on;
	}

	/**
	 * log to console, and to extra stream
	 * 
	 * @param format
	 * @param args
	 */
	public static void log(String format, Object... args) {
		String s = String.format(format, args);
		//
		System.out.print(s);
		if (log_out != null)
			log_out.print(s);
	}

	public static void log_time(String format, Object... args) {
		String s = String.format("%tT ", LocalTime.now()) + String.format(format, args);
		//
		System.out.print(s);
		if (log_out != null)
			log_out.print(s);
	}

	/**
	 * log, if debug flag is set
	 * 
	 * @param format
	 * @param args
	 */
	public static void log_debug(String format, Object... args) {
		if (log_debug)
			log(format, args);
	}

	/**
	 * log exception, and throw this exception
	 * 
	 * @param e
	 * @param format
	 * @param args
	 */
	public static void log_error(Exception e, String format, Object... args) {
		if (e != null)
			e.printStackTrace();
		if (format != null)
			log(format, args);
		throw new Error();
	}

	////////////////////////////////////////////////////////////
	// sort
	public static void sort(int[] a, int length) {
		for (int i = 0; i < length - 1; i++)
			for (int j = i + 1; j < length; j++)
				if (a[i] > a[j]) {
					int v = a[i];
					a[i] = a[j];
					a[j] = v;
				}
	}
}
