package team.sumus.number;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.RoundingMode;
import java.util.Random;

import org.apache.commons.configuration2.Configuration;
import org.apache.commons.configuration2.builder.fluent.Configurations;

import team.sumus.Sys;

public class RandomNumber {
	public final static String fname_test = "test_long_numbers.txt";
	public final static String cntx_int = "[INTEGER]";
	public final static String cntx_int_add = "[INTEGER ADD]";
	public final static String cntx_int_sub = "[INTEGER SUB]";
	public final static String cntx_int_mul = "[INTEGER MUL]";
	public final static String cntx_int_div = "[INTEGER DIV]";
	public final static String cntx_dec = "[DECIMAL]";
	public final static String cntx_dec_add = "[DECIMAL ADD]";
	public final static String cntx_dec_sub = "[DECIMAL SUB]";
	public final static String cntx_dec_mul = "[DECIMAL MUL]";
	public final static String cntx_dec_div = "[DECIMAL DIV]";

	final static String parname_fname_out = "fname_out";

	static final String parname_number_of_iterations = "number_of_iterations";
	static final String parname_min_digits = "min_digits";
	static final String parname_max_digits = "max_digits";
	static final String parname_min_digits_fraction = "min_digits_fraction";
	static final String parname_max_digits_fraction = "max_digits_fraction";

	public final static String[] const_sign = { "", "-" };
	public final static String[] const_integer = { //
			"0", "1", "42", "31415", "123456789101112131415161718" };
	public final static String[] const_decimal = { //
			"0.0", "0.0000", "0.000000000000000000000000", //
			"1.1", "1.10", "420.024", "31415.51413", //
			"123456789101112131415161718.181716151413121110987654321", //
			"0.000000000000000000000000000000000000181716151413121110987654321" //
	};

	static PrintWriter fout;

	static BigInteger load_int(String txt) {
		fout.printf("%s\n", txt);
		return new BigInteger(txt);
	}

	static BigDecimal load_dec(String txt) {
		fout.printf("%s\n", txt);
		return new BigDecimal(txt);
	}

	static void load_res(BigInteger a) {
		fout.printf("%s\n\n", a.toString());		
	}

	static void load_res(BigDecimal a) {
		fout.printf("%s\n\n", a.toPlainString());
	}

	static void load_int_add(String sa, String sb) {
		load_res(load_int(sa).add(load_int(sb)));
	}

	static void load_int_sub(String sa, String sb) {
		load_res(load_int(sa).subtract(load_int(sb)));
	}

	static void load_int_mul(String sa, String sb) {
		load_res(load_int(sa).multiply(load_int(sb)));
	}

	static void load_int_div(String sa, String sb) {
		BigInteger a = load_int(sa);
		BigInteger b = load_int(sb);
		if (b.equals(BigInteger.ZERO)) {
			fout.printf("%s\n\n", "NA");
			return;
		}
		a = a.shiftLeft(1);
		a = a.divide(b);
		if (a.signum() >= 0)
			a = a.add(BigInteger.ONE);
		else
			a = a.subtract(BigInteger.ONE);
		a = a.shiftRight(1);
		load_res(a);
	}

	static void load_dec_add(String sa, String sb) {
		BigDecimal a = load_dec(sa);
		BigDecimal b = load_dec(sb).setScale(a.scale(), RoundingMode.HALF_EVEN);
		load_res(a.add(b));
	}

	static void load_dec_sub(String sa, String sb) {
		BigDecimal a = load_dec(sa);
		BigDecimal b = load_dec(sb).setScale(a.scale(), RoundingMode.HALF_EVEN);
		load_res(a.subtract(b));
	}

	static void load_dec_mul(String sa, String sb) {
		BigDecimal a = load_dec(sa);
		BigDecimal b = load_dec(sb);
		load_res(a.multiply(b).setScale(a.scale(), RoundingMode.HALF_EVEN));
	}

	static void load_dec_div(String sa, String sb) {
		BigDecimal a = load_dec(sa);
		BigDecimal b = load_dec(sb);
		if (b.unscaledValue().equals(BigInteger.ZERO)) {
			fout.printf("%s\n\n", "NA");
			return;
		}
		load_res(a.divide(b, a.scale(), RoundingMode.HALF_EVEN));
	}

	public static void main(String[] args) {
		//
		Sys.log_time("Long Numbers Test Generation\n");
		Sys.log_time(">> START >>\n");
		try {
			String fname_config = args.length >= 1 ? args[0] : "config_RandomNumberTest.ini";
			//
			// Для использования "Configuration" нужно подключить в список построения:
			// commons-configuration2
			// commons-logging
			// commons-beanutils
			// commons-lang3
			Configuration config = (new Configurations()).properties(new File(fname_config));
			//
			String fname_out = config.getString(parname_fname_out, fname_test);
			//
			int number_of_iterations = config.getInt(parname_number_of_iterations, 1000);
			int min_digits = config.getInt(parname_min_digits, 1);
			int max_digits = config.getInt(parname_max_digits, 200);
			int min_digits_fraction = config.getInt(parname_min_digits_fraction, 0);
			int max_digits_fraction = config.getInt(parname_max_digits_fraction, 100);

			fout = new PrintWriter(new BufferedWriter(new FileWriter(fname_out)));
			RandomNumber rand = new RandomNumber(min_digits, max_digits, min_digits_fraction, max_digits_fraction);
			// -----------------------------------------------------------------
			fout.println(cntx_int);
			for (String sa : const_integer)
				for (String ssa : const_sign)
					load_res(load_int(ssa + sa));
			for (int i = 0; i < number_of_iterations; i++)
				load_res(load_int(rand.integer_str()));
			// -----------------------------------------------------------------
			fout.println(cntx_int_add);
			for (String sa : const_integer)
				for (String sb : const_integer)
					for (String ssa : const_sign)
						for (String ssb : const_sign)
							load_int_add(ssa + sa, ssb + sb);
			for (int i = 0; i < number_of_iterations; i++)
				load_int_add(rand.integer_str(), rand.integer_str());
			// -----------------------------------------------------------------
			fout.println(cntx_int_sub);
			for (String sa : const_integer)
				for (String sb : const_integer)
					for (String ssa : const_sign)
						for (String ssb : const_sign)
							load_int_sub(ssa + sa, ssb + sb);
			for (int i = 0; i < number_of_iterations; i++)
				load_int_sub(rand.integer_str(), rand.integer_str());
			// -----------------------------------------------------------------
			fout.println(cntx_int_mul);
			for (String sa : const_integer)
				for (String sb : const_integer)
					for (String ssa : const_sign)
						for (String ssb : const_sign)
							load_int_mul(ssa + sa, ssb + sb);
			for (int i = 0; i < number_of_iterations; i++)
				load_int_mul(rand.integer_str(), rand.integer_str());
			// -----------------------------------------------------------------
			fout.println(cntx_int_div);
			for (String sa : const_integer)
				for (String sb : const_integer)
					for (String ssa : const_sign)
						for (String ssb : const_sign)
							load_int_div(ssa + sa, ssb + sb);
			for (int i = 0; i < number_of_iterations; i++)
				load_int_div(rand.integer_str(), rand.integer_str());

			// -----------------------------------------------------------------
			fout.println(cntx_dec);
			for (String sa : const_decimal)
				for (String ssa : const_sign)
					load_res(load_dec(ssa + sa));
			for (int i = 0; i < number_of_iterations; i++)
				load_res(load_dec(rand.decimal_str()));
			// -----------------------------------------------------------------
			fout.println(cntx_dec_add);
			for (String sa : const_decimal)
				for (String sb : const_decimal)
					for (String ssa : const_sign)
						for (String ssb : const_sign)
							load_dec_add(ssa + sa, ssb + sb);
			for (int i = 0; i < number_of_iterations; i++)
				load_dec_add(rand.decimal_str(), rand.decimal_str());
			// -----------------------------------------------------------------
			fout.println(cntx_dec_sub);
			for (String sa : const_decimal)
				for (String sb : const_decimal)
					for (String ssa : const_sign)
						for (String ssb : const_sign)
							load_dec_sub(ssa + sa, ssb + sb);
			for (int i = 0; i < number_of_iterations; i++)
				load_dec_sub(rand.decimal_str(), rand.decimal_str());
			// -----------------------------------------------------------------
			fout.println(cntx_dec_mul);
			for (String sa : const_decimal)
				for (String sb : const_decimal)
					for (String ssa : const_sign)
						for (String ssb : const_sign)
							load_dec_mul(ssa + sa, ssb + sb);
			for (int i = 0; i < number_of_iterations; i++)
				load_dec_mul(rand.decimal_str(), rand.decimal_str());
			// -----------------------------------------------------------------
			fout.println(cntx_dec_div);
			for (String sa : const_decimal)
				for (String sb : const_decimal)
					for (String ssa : const_sign)
						for (String ssb : const_sign)
							load_dec_div(ssa + sa, ssb + sb);
			for (int i = 0; i < number_of_iterations; i++)
				load_dec_div(rand.decimal_str(), rand.decimal_str());
			// -----------------------------------------------------------------
			fout.close();
		} catch (Exception e) {
			Sys.log_error(e, "");
		}
		Sys.log_time("<< FINIS <<\n");
	}

	// =========================================================================

	Random rnd;

	int min_digits, max_digits;
	int min_digits_fraction, max_digits_fraction;

	public RandomNumber(int min_digits, int max_digits, int min_digits_fraction, int max_digits_fraction) {
		rnd = new Random(42); // seed
		//
		if (min_digits < 1 || min_digits > max_digits)
			throw new Error();
		if (min_digits_fraction < 1 || min_digits_fraction > max_digits_fraction)
			throw new Error();
		this.min_digits = min_digits;
		this.max_digits = max_digits;
		this.min_digits_fraction = min_digits_fraction;
		this.max_digits_fraction = max_digits_fraction;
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

	public String integer_str() {
		String s = rand(0, 1) == 0 ? "" : "-";
		return s + natural_str(rand(min_digits, max_digits));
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
		return sb.toString();
	}

	public String decimal_str() {
		String s = rand(0, 1) == 0 ? "" : "-";
		return s + decimal_str(rand(min_digits, max_digits), rand(min_digits_fraction, max_digits_fraction));
	}

}
