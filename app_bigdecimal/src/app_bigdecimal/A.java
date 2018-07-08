package app_bigdecimal;

import java.math.BigInteger;
import java.util.Random;

import team.sumus.Log;
import team.sumus.Number.LongInteger;
import team.sumus.Number.LongNatural;

public class A {

	public static void main(String[] args) {
		Log.message_time(">> START >>\n");
		test_natural();
		test_integer();
		Log.message_time("<< FINIS <<\n");
	}

	final static int numIter = 1000;
	final static int maxNDigs = 10;
	static Random rnd = new Random(42); // seed
	//

	public static class Big {
		BigInteger bn;
		BigInteger bg;
		LongNatural n;
		LongInteger g;

		public void copy(Big big) {
			bn = big.bn;

			bg = big.bg;

			n = new LongNatural();
			n.copy(big.n);

			g = new LongInteger();
			g.copy(big.g);
		}
	}

	static void random(Big big) {
		final int nonzero = 100;
		int sign = rnd.nextInt(2 * nonzero + 1) - nonzero;
		if (sign < 0)
			sign = -1;
		if (sign > 0)
			sign = 1;
		//
		if (sign == 0) {
			big.bn = new BigInteger("0");
			big.bg = new BigInteger("0");
			big.n = new LongNatural();
			big.g = new LongInteger();
			return;
		}
		int len = rnd.nextInt(maxNDigs) + 1;
		byte[] num = new byte[len];
		rnd.nextBytes(num);
		if (num[0] == 0)
			num[0]++;
		//
		big.bn = new BigInteger(1, num);
		big.bg = new BigInteger(sign, num);
		//
		LongNatural.reverseBytes(num);
		big.n = new LongNatural(num);
		big.g = new LongInteger(sign, num);
	}

	static Big a = new Big();
	static Big b = new Big();
	static Big c = new Big();
	//
	static String[] ss = new String[4]; // bn, bg, n, g

	static void comp_s16(Big x) {
		ss[0] = x.bn.toString(16);
		ss[1] = x.bg.toString(16);
		//
		String text;
		//
		text = x.n.toString(16);
		ss[2] = (text.equals(ss[0])) ? null : text;
		//
		text = x.g.toString(16);
		ss[3] = (text.equals(ss[1])) ? null : text;
	}

	static boolean ne_print(Big x, int p, int msgIdx, String msg) {
		comp_s16(x);
		//
		if (ss[p + 2] == null)
			return true;
		Log.message("(%d) %s :\n  big[ %s ]\n  num[ %s ]\n", msgIdx, msg, ss[p], ss[p + 2]);
		return false;
	}

	static void test_natural() {
		Log.message_time("== TEST NATURAL\n");
		final int p = 0;
		final String pref = "natural: ";
		boolean ok = true;
		//
		for (int i = 0; ok && (i < numIter); i++) {
			random(a);
			random(b);
			ok &= ne_print(a, p, i, pref + "create");
			//
			c.copy(a);
			ok &= ne_print(c, p, i, pref + "copy");
			//
			c.bn = a.bn.add(b.bn);
			c.n.add_natural(b.n);
			ok &= ne_print(c, p, i, pref + "add");
			//
			if (i == 0)
				Log.message("debug\n");
			c.copy(a);
			int pow = 9;
			c.bn = a.bn.shiftLeft(pow);
			c.n.shift(pow);
			ok &= ne_print(c, p, i, pref + "shl");
		}
	}

	static void test_integer() {
		Log.message_time("== TEST INTEGER\n");
		final int p = 1;
		final String pref = "integer: ";
		boolean ok = true;
		//
		for (int i = 0; ok && (i < numIter); i++) {
			random(a);
			random(b);
			ok &= ne_print(a, p, i, pref + "create");
			//
			c.copy(a);
			ok &= ne_print(c, p, i, pref + "copy");
			//
			c.bg = a.bg.add(b.bg);
			c.g.add_integer(b.g);
			ok &= ne_print(c, p, i, pref + "add");

		}
	}

}
