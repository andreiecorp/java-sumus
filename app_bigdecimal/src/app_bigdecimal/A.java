package app_bigdecimal;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.MathContext;
import java.util.Random;

import team.sumus.Log;
import team.sumus.Number.LongDecimal;
import team.sumus.Number.LongInteger;

public class A {

	public static void main(String[] args) {
		Log.message_time(">> START >>\n");
		test_decs();
		Log.message_time("<< FINIS <<\n");
	}

	final static int numIter = 100;
	final static int maxNDigs = 10;
	static Random rnd = new Random(42); // seed
	//

	static StringBuilder randNatural(StringBuilder sb, int ndig) {
		sb.setLength(0);
		int len = rnd.nextInt(ndig) + 1;
		sb.append(Integer.toHexString(1 + rnd.nextInt(9)));
		for (int i = 1; i < len; i++)
			sb.append(Integer.toHexString(rnd.nextInt(10)));
		return sb;
	}

	static StringBuilder randInteger(StringBuilder sb, int ndig) {
		randNatural(sb, ndig);
		if (rnd.nextInt(2) == 0)
			sb.insert(0, '-');
		return sb;
	}

	static StringBuilder randDecimal(StringBuilder sb, int ndig, int ndec) {
		randNatural(sb, ndig);
		int ppos = sb.length() - ndec;
		if (ppos < 0)
			ppos = 0;
		sb.insert(ppos, '.');
		if (rnd.nextInt(2) == 0)
			sb.insert(0, '-');
		return sb;
	}

	static boolean comp_text(String s1, String s2, String msg0, String msg1, String msg2, String msg3) {
		if (s1.equals(s2))
			return true;
		Log.message("%s %s : %s %s\n  %s\n  %s\n\n", msg0, msg1, msg2, msg3, s1, s2);
		return false;
	}

	static boolean test_dec(int i, int j, String txta, String txtb) {
		String msg = String.format("[%d-%d] ", i, j);

		BigDecimal biga = new BigDecimal(txta);
		BigDecimal bigb = new BigDecimal(txtb);
		BigDecimal bigc;
		BigDecimal[] bigr;
		//
		LongDecimal a = new LongDecimal();
		LongDecimal b = new LongDecimal();
		LongDecimal c = new LongDecimal();
		LongDecimal r;
		//
		txta = biga.toString();
		txtb = bigb.toString();
		// set
		a.set(txta);
		if (!comp_text(txta, a.toString(), msg, "set", "", ""))
			return false;
		b.set(txtb);
		if (!comp_text(txtb, b.toString(), msg, "set", "", ""))
			return false;
		//
		MathContext mc = new MathContext(a.fraction());
		// copy
		c.copy(a);
		if (!comp_text(a.toString(), c.toString(), msg, "copy", "", ""))
			return false;
		// add
		bigc = biga.add(bigb).round(mc);
		c.copy(a);
		c.add(b);
		if (!comp_text(bigc.toString(), c.toString_no_trailing_zeroes(), msg, "add", txta, txtb))
			return false;
		// sub
		bigc = biga.subtract(bigb).round(mc);
		c.copy(a);
		c.sub(b);
		if (!comp_text(bigc.toString(), c.toString_no_trailing_zeroes(), msg, "sub", txta, txtb))
			return false;
		// mul
		bigc = biga.multiply(bigb).round(mc);
		c.copy(a);
		c.mul(b);
		if (!comp_text(bigc.toString(), c.toString_no_trailing_zeroes(), msg, "mul", txta, txtb))
			return false;

		return true;
	}

	static boolean test_decs() {
		Log.message("== DECIMALS\n");
		StringBuilder sb = new StringBuilder(maxNDigs);
		//
		for (int j = 4; j >= 0; j--) {
			int ndig = (j > 0) ? j : maxNDigs;
			for (int i = 1; i <= numIter; i++) {
				String txta = randDecimal(sb, ndig, 8).toString();
				String txtb = randDecimal(sb, ndig, 8).toString();
				if (!test_dec(i, ndig, txta, txtb))
					return false;
			}
		}
		//
		if (!test_dec(0, 1, "0", "-0"))
			return false;
		if (!test_dec(0, 2, "-1", "1"))
			return false;
		return true;
	}

}
