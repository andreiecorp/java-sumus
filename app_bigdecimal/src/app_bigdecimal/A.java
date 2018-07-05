package app_bigdecimal;

import java.math.BigInteger;
import java.util.Random;

import team.sumus.Log;

public class A {

	public static void main(String[] args) {
		test_LongInt();
	}

	final static int maxNDigs = 200;
	static Random rnd = new Random(42); // seed

	static class Pair {
		BigInteger big;
		LongInteger lng;

		//
		public void random() {
			// создать случайное целое из массива байтов.
			int nlen = rnd.nextInt(maxNDigs) + 1;
			byte[] nval = new byte[nlen];
			rnd.nextBytes(nval);
			//
			big = new BigInteger(nval);
			LongInteger.transpose(nval);
			lng = new LongInteger(nval);
		}

		String bigText;
		String lngText;

		public boolean equals_toString16() {
			bigText = big.toString(16);
			lngText = lng.toString16();
			return bigText.equals(lngText);
		}

		public boolean add(Pair a, Pair b) {
			big = a.big.add(b.big);
			lng = a.lng.int_add(b.lng);
			return equals_toString16();
		}

		public boolean sub(Pair a, Pair b) {
			big = a.big.subtract(b.big);
			lng = a.lng.int_sub(b.lng);
			return equals_toString16();
		}
	}

	public static void test_LongInt() {
		Log.message_time(">> START TEST >>\n");
		boolean ok = true;
		//
		Pair a = new Pair();
		Pair b = new Pair();
		Pair c = new Pair();
		Pair d = new Pair();
		// тест создания из массива
		for (int i = 0; ok && (i < 1000); i++) {
			a.random();
			ok &= a.equals_toString16();
			//
			b.random();
			c.add(a, b);
			ok &= c.equals_toString16();
			//
			d.sub(a, b);
			ok &= d.equals_toString16();
		}

		Log.message_time("test: %s\n", ok ? "passed" : "failed");
		Log.message_time("<< FINIS TEST <<\n");
	}

}
