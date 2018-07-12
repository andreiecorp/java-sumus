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
		int pow;

		BigInteger bn;
		BigInteger bg;
		LongNatural n;
		LongInteger g;

		public void copy(Big big) {
			pow = big.pow;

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

		big.pow = rnd.nextInt(2 * nonzero + 1) - nonzero;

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
		int len = 2;//rnd.nextInt(maxNDigs) + 1;
		byte[] num = new byte[len];
		rnd.nextBytes(num);
		if (num[0] == 0)
			num[0]++;
		//
		big.bn = new BigInteger(1, num);
		big.bg = new BigInteger(sign, num);
		//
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
		Log.message("(%d) %s :\n  big[ %s ]\n  num[ %s ]\n\n", msgIdx, msg, ss[p], ss[p + 2]);
		return false;
	}

	static void test_natural() {
		Log.message_time("== TEST NATURAL\n");
		final int p = 0;
		final String pref = "natural: ";
		boolean ok = true;
		//
		for (int i = 0; ok && (i < numIter); i++) {
			if (i == 2)
				Log.debug(true);
			else
				Log.debug(false);
			random(a);
			random(b);
			ok &= ne_print(a, p, i, pref + "create");
			//
			c.copy(a);
			ok &= ne_print(c, p, i, pref + "copy");
			//
			c.bn = a.bn.add(b.bn);
			c.n.addNatural(b.n);
			ok &= ne_print(c, p, i, pref + "add");
			//
			c.copy(a);
			c.bn = a.bn.shiftLeft(a.pow);
			c.n.shift(a.pow);
			ok &= ne_print(c, p, i, pref + "shift");
			//
			c.copy(a);
			c.bn = a.bn.multiply(b.bn);
			Log.message_debug("a= %s,  b= %s,  c= %s\n", a.bn.toString(16), b.bn.toString(16), c.bn.toString(16));
			
			c.n.mulNatural(b.n);
			Log.message_debug("A= %s,  B= %s,  C= %s\n\n", a.n.toString(16), b.n.toString(16), c.n.toString(16));
			ok &= ne_print(c, p, i, pref + "mult");
		}
	}

	static void test_integer() {
		Log.message_time("== TEST INTEGER\n");
		final int p = 1;
		final String pref = "integer: ";
		boolean ok = true;
		//
		for (int i = 0; ok && (i < numIter); i++) {
			if (i == 0)
				Log.debug(true);
			else
				Log.debug(false);
			random(a);
			random(b);
			ok &= ne_print(a, p, i, pref + "create");
			//
			c.copy(a);
			ok &= ne_print(c, p, i, pref + "copy");
			//
			c.bg = a.bg.add(b.bg);
			c.g.addInteger(b.g);
			ok &= ne_print(c, p, i, pref + "add");
			//
			c.copy(a);
			c.bg = a.bg.subtract(b.bg);
			Log.message_debug("a= %s,  b= %s,  c= %s\n", a.bg.toString(16), b.bg.toString(16), c.bg.toString(16));

			c.g.subInteger(b.g);
			Log.message_debug("A= %s,  B= %s,  C= %s\n", a.g.toString(16), b.g.toString(16), c.g.toString(16));
			
			ok &= ne_print(c, p, i, pref + "sub");
		}
	}

}
