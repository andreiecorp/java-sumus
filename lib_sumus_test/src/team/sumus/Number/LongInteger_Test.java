package team.sumus.Number;

import org.junit.*;

import team.sumus.Number.LongInteger;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigInteger;

public class LongInteger_Test {
	final static int NUM_ITER = 1000;

	public final static String[] fix = { "0", "1", "-1", "42", "-31415", "123456789101112131415161718" };

	RandomNumber rnd = new RandomNumber(100, 0);

	boolean log_message(String txta, BigInteger biga, LongInteger a, String test) {
		boolean ok = a.equals_integer(biga);
		if (!ok) {
			System.out.printf("test %s: src %s\n", test, txta);
			System.out.printf(" big  %s\n", biga.toString());
			System.out.printf(" long %s\n\n", a.toString());
		}
		return ok;
	}

	boolean check_set_text(String txta) {
		BigInteger biga = new BigInteger(txta);
		LongInteger a = LongInteger.create_integer(txta);
		return log_message(txta, biga, a, "set text");
	}

	@Test
	public void test_set_text() {
		// fixed numbers
		for (String s : fix)
			assertTrue(check_set_text(s));
		// random digits, numbers
		for (int i = 0; i < NUM_ITER; i++) {
			String txta = rnd.integer_str();
			assertTrue(check_set_text(txta));
		}
	}

	boolean check_copy(String txta) {
		LongInteger a = LongInteger.create_integer(txta);
		LongInteger b = a.create_integer();
		return a.equals(b);
	}

	@Test
	public void test_copy() {
		// fixed numbers
		for (String s : fix)
			assertTrue(check_copy(s));
		// random digits, numbers
		for (int i = 0; i < NUM_ITER; i++) {
			String txta = rnd.integer_str();
			assertTrue(check_copy(txta));
		}
	}

	boolean check_set_int(String txta) {
		if (txta.length() > 9)
			txta = txta.substring(0, 9);
		int val = Integer.parseInt(txta);
		LongInteger a = new LongInteger();
		a.set_integer(val);
		return (val == Integer.parseInt(a.toString()));
	}

	@Test
	public void test_set_int() {
		// fixed numbers
		for (String s : fix)
			assertTrue(check_set_int(s));
		// random digits, numbers
		for (int i = 0; i < NUM_ITER; i++) {
			String txta = Integer.toString(rnd.rand());
			assertTrue(check_set_int(txta));
		}
	}

	boolean check_add(String txta, String txtb) {
		BigInteger biga = new BigInteger(txta);
		BigInteger bigb = new BigInteger(txtb);
		LongInteger a = LongInteger.create_integer(txta);
		LongInteger b = LongInteger.create_integer(txtb);
		//
		biga = biga.add(bigb);
		a.add(b);
		//
		return a.equals_integer(biga);
	}

	@Test
	public void test_add() {
		// fixed numbers
		for (String s0 : fix)
			for (String s1 : fix)
				assertTrue(check_add(s0, s1));
		// random digits, numbers
		for (int i = 0; i < NUM_ITER; i++) {
			String txta = rnd.integer_str();
			String txtb = rnd.integer_str();
			assertTrue(check_add(txta, txtb));
		}
	}

	boolean check_sub(String txta, String txtb) {
		BigInteger biga = new BigInteger(txta);
		BigInteger bigb = new BigInteger(txtb);
		LongInteger a = LongInteger.create_integer(txta);
		LongInteger b = LongInteger.create_integer(txtb);
		//
		biga = biga.subtract(bigb);
		a.sub(b);
		//
		return a.equals_integer(biga);
	}

	@Test
	public void test_sub() {
		// fixed numbers
		for (String s0 : fix)
			for (String s1 : fix)
				assertTrue(check_sub(s0, s1));
		// random digits, numbers
		for (int i = 0; i < NUM_ITER; i++) {
			String txta = rnd.integer_str();
			String txtb = rnd.integer_str();
			assertTrue(check_sub(txta, txtb));
		}
	}

	boolean check_mul(String txta, String txtb) {
		BigInteger biga = new BigInteger(txta);
		BigInteger bigb = new BigInteger(txtb);
		LongInteger a = LongInteger.create_integer(txta);
		LongInteger b = LongInteger.create_integer(txtb);
		//
		biga = biga.multiply(bigb);
		a.mul(b);
		//
		return a.equals_integer(biga);
	}

	@Test
	public void test_mul() {
		// fixed numbers
		for (String s0 : fix)
			for (String s1 : fix)
				assertTrue(check_mul(s0, s1));
		// random digits, numbers
		for (int i = 0; i < NUM_ITER; i++) {
			String txta = rnd.integer_str();
			String txtb = rnd.integer_str();
			assertTrue(check_mul(txta, txtb));
		}
	}

	boolean check_div(String txta, String txtb) {
		BigInteger biga = new BigInteger(txta);
		BigInteger bigb = new BigInteger(txtb);
		LongInteger a = LongInteger.create_integer(txta);
		LongInteger b = LongInteger.create_integer(txtb);
		//
		if (b.signum() == 0)
			return true; // do not check division on zero
		//
		BigInteger[] dd = biga.divideAndRemainder(bigb);
		LongInteger c = a._div_integer(b, false);
		//
		return (a.equals_integer(dd[0])) && (c.equals_integer(dd[1]));
	}

	@Test
	public void test_div() {
		// fixed numbers
		for (String s0 : fix)
			for (String s1 : fix)
				assertTrue(check_div(s0, s1));
		// random digits, numbers
		for (int i = 0; i < NUM_ITER; i++) {
			String txta = rnd.integer_str();
			String txtb = rnd.integer_str();
			assertTrue(check_div(txta, txtb));
		}
	}

}
