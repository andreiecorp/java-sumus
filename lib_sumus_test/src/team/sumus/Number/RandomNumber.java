package team.sumus.Number;

import java.io.File;
import java.util.Random;

import org.apache.commons.configuration2.Configuration;
import org.apache.commons.configuration2.builder.fluent.Configurations;

import team.sumus.Log;

public class RandomNumber {
	Random rnd;

	static final String parname_action = "action";
	static final String action_random_integer = "random_integer";
	static final String action_random_decimal = "random_decimal";
	static final String parname_number_of_iterations = "number_of_iterations";
	static final String parname_min_digits = "min_digits";
	static final String parname_max_digits = "max_digits";
	static final String parname_min_digits_fraction = "min_digits_fraction";
	static final String parname_max_digits_fraction = "max_digits_fraction";

	public static void main(String[] args) {
		Log.message_time("Big Random Numbers Generation\n");
		Log.message_time(">> START >>\n");

		String fname = args.length >= 1 ? args[0] : "config.ini";
		try {
			Configuration config = (new Configurations()).properties(new File(fname));
			String action = config.getString(parname_action, "");
			//
			int number_of_iterations = config.getInt(parname_number_of_iterations, 1000);
			int min_digits = config.getInt(parname_min_digits, 1);
			int max_digits = config.getInt(parname_max_digits, 200);
			int min_digits_fraction = config.getInt(parname_min_digits_fraction, 0);
			int max_digits_fraction = config.getInt(parname_max_digits_fraction, 100);
			//
			if (action.equalsIgnoreCase(action_random_integer)) {

			}
			//
			if (action.equalsIgnoreCase(action_random_decimal)) {

			}
		} catch (Exception e) {
			Log.error(e, "");
		}

		Log.message_time("<< FINIS <<\n");
	}

	public RandomNumber(String fname) {
		// TODO Load structured randoms args and results from file
	}

	int maxDigits;
	int maxDecimals;

	public RandomNumber(int maxDigits, int maxDecimals) {
		this.maxDigits = maxDigits;
		this.maxDecimals = maxDecimals;
		rnd = new Random(42); // seed
	}

	public int rand() {
		return rnd.nextInt();
	}

	public int rand(int min, int max) {
		return rnd.nextInt(max + 1 - min) + min;
	}

	public StringBuilder natural_sb(StringBuilder sb, int ndig) {
		sb.setLength(0);
		sb.append(Integer.toHexString(rand(1, 9)));
		for (int i = 1; i < ndig; i++)
			sb.append(Integer.toHexString(rand(0, 9)));
		return sb;
	}

	public String natural_str(int ndig) {
		return natural_sb(new StringBuilder(ndig), ndig).toString();
	}

	public String integer_str(int ndig) {
		StringBuilder sb = natural_sb(new StringBuilder(ndig), ndig);
		//
		if (rnd.nextInt(2) > 0)
			sb.insert(0, '-');
		return sb.toString();
	}

	public String decimal_str(int ndig, int ndec) {
		StringBuilder sb = natural_sb(new StringBuilder(ndig), ndig);
		//
		if (ndec < 0)
			ndec = 0;
		while (ndig <= ndec) {
			sb.insert(0, '0');
			ndig++;
		}
		sb.insert(ndig - ndec, '.');
		//
		if (rnd.nextInt(2) > 0)
			sb.insert(0, '-');
		return sb.toString();
	}

	public String integer_str() {
		return integer_str(rand(1, maxDigits));
	}

	public String decimal_str() {
		return decimal_str(rand(1, maxDigits), rand(1, maxDecimals));
	}

}
