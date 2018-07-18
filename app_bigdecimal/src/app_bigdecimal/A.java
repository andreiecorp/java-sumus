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
		byte dvd;
		BigInteger big;
		LongInteger lng;

		public Big() {
			big = new BigInteger("0");
			lng = new LongInteger();
		}

		public void copy(Big b) {
			pow = b.pow;
			dvd = b.dvd;
			big = b.big;
			lng = new LongInteger();
			lng.copy(b.lng);
		}
	}

	static void random(Big big, boolean signed) {
		final int nonzero = 100;

		big.pow = rnd.nextInt(2 * nonzero + 1) - nonzero;
		big.dvd = (byte) (rnd.nextInt(Byte.MAX_VALUE - 1) + 1);

		int sign = rnd.nextInt(2 * nonzero + 1) - nonzero;
		if (sign < 0)
			sign = -1;
		if (sign > 0)
			sign = 1;
		//
		if (sign == 0) {
			big.big = new BigInteger("0");
			big.lng = new LongInteger();
			return;
		}
		int len = rnd.nextInt(maxNDigs) + 1;
		byte[] num = new byte[len];
		rnd.nextBytes(num);
		if (num[0] == 0)
			num[0]++;
		//
		if (!signed)
			sign = 1;
		big.big = new BigInteger(sign, num);
		big.lng = new LongInteger();
		big.lng.set(num);
		big.lng.signum(sign);
	}

	static Big a = new Big();
	static Big b = new Big();
	static Big c = new Big();
	//
	static String[] ss = new String[2]; // b, n

	static void comp_s16(Big a) {
		ss[0] = a.big.toString(16);
		String text = a.lng.getString(16);
		ss[1] = (text.equals(ss[0])) ? null : text;
	}

	static boolean ne_print(Big x, int msgIdx, String msg) {
		comp_s16(x);
		//
		if (ss[1] == null)
			return true;
		Log.message("(%d) %s :\n  big[ %s ]\n  num[ %s ]\n\n", msgIdx, msg, ss[0], ss[1]);
		return false;
	}

	static void test_natural() {
		BigInteger[] cc;
		LongNatural rem;
		Log.message_time("== TEST NATURAL\n");
		final String pref = "natural: ";
		boolean ok = true;
		//
		for (int i = 0; ok && (i < numIter); i++) {
			random(a, false);
			random(b, false);
			ok &= ne_print(a, i, pref + "create");

			// shift
			c.lng.copy(a.lng);
			c.big = a.big.shiftLeft(a.pow);
			c.lng.shift(a.pow);
			ok &= ne_print(c, i, pref + "shift");

			// add
			c.lng.copy(a.lng);
			c.big = a.big.add(b.big);
			c.lng.add(b.lng);
			ok &= ne_print(c, i, pref + "add");

			// subtract
			c.lng.copy(a.lng);
			c.big = a.big.subtract(b.big);
			int sign = c.lng.subNatural(b.lng);
			if (sign < 0)
				c.lng.negate();
			ok &= ne_print(c, i, pref + "sub");

			// mult
			c.lng.copy(a.lng);
			c.big = a.big.multiply(b.big);
			c.lng.mul(b.lng);
			ok &= ne_print(c, i, pref + "mult");

			// divide (byte)
			c.lng.copy(a.lng);
			BigInteger dvd = new BigInteger(new byte[] { a.dvd });

			cc = a.big.divideAndRemainder(dvd);
			rem = c.lng.div(a.dvd, false);

			c.big = cc[0];
			ok &= ne_print(c, i, pref + "divide.quotient");

			c.big = cc[1];
			c.lng.copy(rem);
			ok &= ne_print(c, i, pref + "divide.remainder");

			// divide
			if (b.lng.signum() != 0) {
				c.lng.copy(a.lng);
				cc = a.big.divideAndRemainder(b.big);
				rem = c.lng.div(b.lng, false);

				c.big = cc[0];
				ok &= ne_print(c, i, pref + "divide.quotient");

				c.big = cc[1];
				c.lng.copy(rem);
				ok &= ne_print(c, i, pref + "divide.remainder");
			}
		}
	}
//			if (i < 1) Log.debug(true); else Log.debug(false);
//			Log.message_debug("c= %s ( %s  |  %s )\n", c.big.toString(16), a.big.toString(16), b.big.toString(16));
//			Log.message_debug("C= %s\n", c.lng.toString(16));

	static void test_integer() {
		Log.message_time("== TEST INTEGER\n");
		final String pref = "integer: ";
		boolean ok = true;
		//
		for (int i = 0; ok && (i < numIter); i++) {
			random(a, true);
			random(b, true);
			ok &= ne_print(a, i, pref + "create");
			//
			c.big = a.big.add(b.big);
			c.lng.copy(a.lng);
			c.lng.add(b.lng);
			ok &= ne_print(c, i, pref + "add");
			//
			c.big = a.big.subtract(b.big);
			c.lng.copy(a.lng);
			c.lng.sub(b.lng);
			ok &= ne_print(c, i, pref + "sub");
			//
			if (i == 85) 
				Log.debug(true); 
			else Log.debug(false);
			c.big = a.big.multiply(b.big);
			c.lng.copy(a.lng);
			c.lng.mul(b.lng);
			ok &= ne_print(c, i, pref + "mult");
		}
	}

}
