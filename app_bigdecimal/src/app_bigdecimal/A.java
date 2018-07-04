package app_bigdecimal;

import java.math.BigInteger;
import java.util.Random;

import team.sumus.Log;

public class A {

	public static void main(String[] args) {
		test_LongInt();
	}

	public static void test_LongInt() {
		Log.message_time(">> START TEST >>\n");
		//
		Random rnd = new Random(42);
		for (int i = 0; i < 10; i++) {
			long n0 = rnd.nextLong();
			long n1 = rnd.nextLong();
			LongInt x0 = new LongInt(n0);
			LongInt x1 = new LongInt(n1);
			Log.message("nn= %s, %s\n", toSgnHex(n0), toSgnHex(n1));
			Log.message("xx= %s, %s\n", x0.toString16(), x1.toString16());

			n0 += n1;
			x0.int_add(x1);
			Log.message("nn= %s\n", toSgnHex(n0));
			Log.message("xx= %s\n", x0.toString16());
			
			x0.is_zero();

			Log.message("\n");
		}

		//
		Log.message_time("<< FINIS TEST <<\n");

	}

	static String toSgnHex(long n) {
		if (n >= 0)
			return String.format("%x", n);
		else
			return String.format("-%x", -n);
	}
}
