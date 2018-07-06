package app_bigdecimal;

import java.math.BigInteger;
import java.util.Random;

import team.sumus.Log;
import team.sumus.Number.LongInteger;

public class A {

	public static void main(String[] args) {
		test_LongInt();
	}

	final static int maxNDigs = 100;
	static Random rnd = new Random(42); // seed

	static class Big_Lng {
		BigInteger big;
		LongInteger lng;

		BigInteger[] big2;
		LongInteger[] lng2;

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

		public void add(Big_Lng a, Big_Lng b) {
			big = a.big.add(b.big);
			lng = a.lng.int_add(b.lng);
		}

		public void sub(Big_Lng a, Big_Lng b) {
			big = a.big.subtract(b.big);
			lng = a.lng.int_sub(b.lng);
		}

		public void mul(Big_Lng a, Big_Lng b) {
			big = a.big.multiply(b.big);
			lng = a.lng.int_mul(b.lng);
		}

		public void div_d(Big_Lng a, byte d) {
			BigInteger b = new BigInteger(new byte[] { d });
			big2 = a.big.divideAndRemainder(b);
			lng2 = a.lng.int_div(d, false);
		}

		public String[] compare_toString16(BigInteger bi, LongInteger li) {
			String bigText = bi.toString(16);
			String lngText = li.toString16();
			String[] ss;
			if (bigText.equals(lngText)) {
				ss = new String[1];
			} else {
				ss = new String[2];
				ss[1] = lngText;
			}
			ss[0] = bigText;
			return ss;
		}

		public boolean show_text_ne(int idx, String msg) {
			String[] ss;
			ss = compare_toString16(big, lng);
			if (ss.length > 1) {
				Log.message("\n");
				Log.message("(%d) %s : Big[ %s ], Lng[ %s ]\n", idx, msg, ss[0], ss[1]);
				return false;
			}
			return true;
		}

		public boolean show_text_ne10(int idx, String msg) {
			String bigText = big.toString(10);
			String lngText = lng.toString10();
			if (!bigText.equals(lngText)) {
				Log.message("\n");
				Log.message("(%d) %s : Big[ %s ], Lng[ %s ]\n", idx, msg, bigText, lngText);
				return false;
			}
			return true;
		}

		public boolean show_text_ne2(int idx, String msg) {
			String[] ss;
			for (int i = 0; i < big2.length; i++) {
				ss = compare_toString16(big2[i], lng2[i]);
				if (ss.length > 1) {
					Log.message("(%d-%d) %s : Big[ %s ], Lng[ %s ]\n", idx, i, msg, ss[0], ss[1]);
					return false;
				}
			}
			return true;
		}
	}

	public static void test_LongInt() {
		Log.message_time(">> START TEST >>\n");
		boolean ok = true;
		//
		Big_Lng a = new Big_Lng();
		Big_Lng b = new Big_Lng();
		Big_Lng c = new Big_Lng();
		//
		for (int i = 0; ok && (i < 1000); i++) {
			a.random();
			b.random();
			//
			ok &= a.show_text_ne10(i, "to decimal");
			ok &= b.show_text_ne10(i, "to decimal");
			if (i == 10) {
				String bigText = a.big.toString(10);
				String lngText = a.lng.toString10();
				Log.message("\n(%d) :\n Big[ %s ],\n Lng[ %s ]\n\n", i, bigText, lngText);
			}
			//
			c.add(a, b);
			ok &= c.show_text_ne(i, "add");
			//
			c.sub(a, b);
			ok &= c.show_text_ne(i, "sub");
			//
			if (i == 0)
				LongInteger.debug = false;
			c.mul(a, b);
			ok &= c.show_text_ne(i, "mul");
			//
			byte d = (byte) rnd.nextInt(255);
			d++;
			c.div_d(a, d);
			ok &= c.show_text_ne2(i, String.format("div %s / %x", a.big.toString(16), d));

			LongInteger.debug = false;
		}

		Log.message_time("test: %s\n", ok ? "passed" : "failed");
		Log.message_time("<< FINIS TEST <<\n");
	}

}
