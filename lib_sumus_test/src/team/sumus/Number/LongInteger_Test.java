package team.sumus.Number;

import org.junit.*;

import team.sumus.Number.LongInteger;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigInteger;

public class LongInteger_Test {
	final static int NUM_ITER = 1000;
	final static int MAX_DIGITS = 100;

	String[] fix = { "0", "1", "-1", "42", "-31415", "123456789101112131415161718" };

	RandomNumber rnd = new RandomNumber();

	boolean check_equals(String txta) {
		LongInteger a = new LongInteger();
		LongInteger b = new LongInteger();
		a.set(txta);
		b.set(txta);
		return (a.equals(b));
	}

	@Test
	public void test_equals() {
		// fixed numbers
		for (String s : fix)
			assertTrue(check_equals(s));
		// random digits, numbers
		for (int i = 0; i < NUM_ITER; i++) {
			String txta = rnd.integer_str(rnd.rand(1, MAX_DIGITS));
			assertTrue(check_equals(txta));
		}
	}

	boolean check_set_int(String txta) {
		if (txta.length() > 9)
			txta = txta.substring(0, 9);
		int val = Integer.parseInt(txta);
		LongInteger a = new LongInteger();
		a.set(val);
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

	boolean check_set_text(String txta) {
		LongInteger a = new LongInteger();
		a.set(txta);
		return (txta.equals(a.toString()));
	}

	@Test
	public void test_set_text() {
		// fixed numbers
		for (String s : fix)
			assertTrue(check_set_text(s));
		// random digits, numbers
		for (int i = 0; i < NUM_ITER; i++) {
			String txta = rnd.integer_str(rnd.rand(1, MAX_DIGITS));
			assertTrue(check_set_text(txta));
		}
	}

	boolean check_copy(String txta) {
		LongInteger a = new LongInteger();
		LongInteger b = new LongInteger();
		a.set(txta);
		b.copy(a);
		return (a.equals(b));
	}

	@Test
	public void test_copy() {
		// fixed numbers
		for (String s : fix)
			assertTrue(check_copy(s));
		// random digits, numbers
		for (int i = 0; i < NUM_ITER; i++) {
			String txta = rnd.integer_str(rnd.rand(1, MAX_DIGITS));
			assertTrue(check_copy(txta));
		}
	}

	boolean check_add(String txta, String txtb) {
		BigInteger biga = new BigInteger(txta);
		BigInteger bigb = new BigInteger(txtb);
		LongInteger a = new LongInteger();
		LongInteger b = new LongInteger();
		a.set(txta);
		b.set(txtb);
		//
		biga = biga.add(bigb);
		a.add(b);
		//
		return biga.toString().equals(a.toString());
	}

	@Test
	public void test_add() {
		// fixed numbers
		for (String s0 : fix)
			for (String s1 : fix)
				assertTrue(check_add(s0, s1));
		// random digits, numbers
		for (int i = 0; i < NUM_ITER; i++) {
			String txta = rnd.integer_str(rnd.rand(1, MAX_DIGITS));
			String txtb = rnd.integer_str(rnd.rand(1, MAX_DIGITS));
			assertTrue(check_add(txta, txtb));
		}
	}

	boolean check_sub(String txta, String txtb) {
		BigInteger biga = new BigInteger(txta);
		BigInteger bigb = new BigInteger(txtb);
		LongInteger a = new LongInteger();
		LongInteger b = new LongInteger();
		a.set(txta);
		b.set(txtb);
		//
		biga = biga.subtract(bigb);
		a.sub(b);
		//
		return biga.toString().equals(a.toString());
	}

	@Test
	public void test_sub() {
		// fixed numbers
		for (String s0 : fix)
			for (String s1 : fix)
				assertTrue(check_sub(s0, s1));
		// random digits, numbers
		for (int i = 0; i < NUM_ITER; i++) {
			String txta = rnd.integer_str(rnd.rand(1, MAX_DIGITS));
			String txtb = rnd.integer_str(rnd.rand(1, MAX_DIGITS));
			assertTrue(check_sub(txta, txtb));
		}
	}

	boolean check_mul(String txta, String txtb) {
		BigInteger biga = new BigInteger(txta);
		BigInteger bigb = new BigInteger(txtb);
		LongInteger a = new LongInteger();
		LongInteger b = new LongInteger();
		a.set(txta);
		b.set(txtb);
		//
		biga = biga.multiply(bigb);
		a.mul(b);
		//
		return biga.toString().equals(a.toString());
	}

	@Test
	public void test_mul() {
		// fixed numbers
		for (String s0 : fix)
			for (String s1 : fix)
				assertTrue(check_mul(s0, s1));
		// random digits, numbers
		for (int i = 0; i < NUM_ITER; i++) {
			String txta = rnd.integer_str(rnd.rand(1, MAX_DIGITS));
			String txtb = rnd.integer_str(rnd.rand(1, MAX_DIGITS));
			assertTrue(check_mul(txta, txtb));
		}
	}

	boolean check_div(String txta, String txtb) {
		BigInteger biga = new BigInteger(txta);
		BigInteger bigb = new BigInteger(txtb);
		LongInteger a = new LongInteger();
		LongInteger b = new LongInteger();
		a.set(txta);
		b.set(txtb);
		//
		if (b.signum() == 0)
			return true; // do not check division on zero
		//
		BigInteger[] dd = biga.divideAndRemainder(bigb);
		LongInteger c = a.div(b, false);
		//
		boolean ok = true;
		ok &= dd[0].toString().equals(a.toString());
		ok &= dd[1].toString().equals(c.toString());
		if(!ok) {
			System.out.printf("  %s / %s\n", txta, txtb);
			System.out.printf("  %s : %s\n", dd[0].toString(), dd[1].toString());
			System.out.printf("  %s : %s\n", a.toString(), c.toString());
		}
		return ok;
	}

	@Test
	public void test_div() {
		// fixed numbers
		for (String s0 : fix)
			for (String s1 : fix)
				assertTrue(check_div(s0, s1));
		// random digits, numbers
		for (int i = 0; i < NUM_ITER; i++) {
			String txta = rnd.integer_str(rnd.rand(1, MAX_DIGITS));
			String txtb = rnd.integer_str(rnd.rand(1, MAX_DIGITS));
			assertTrue(check_div(txta, txtb));
		}
	}

}
