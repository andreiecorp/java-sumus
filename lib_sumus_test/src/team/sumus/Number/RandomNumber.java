package team.sumus.Number;

import java.util.Random;

public class RandomNumber {
	Random rnd;

	public final int maxDigits;
	public final int maxDecimals;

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
