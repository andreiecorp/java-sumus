package team.sumus.Number;

import java.util.Random;

public class RandomNumber {
	Random rnd = new Random(42); // seed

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
		String sig = (rnd.nextInt(2) == 0) ? "" : "-";
		return sig + natural_sb(new StringBuilder(ndig), ndig).toString();
	}

}
