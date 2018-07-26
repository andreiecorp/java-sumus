package team.sumus.Number;

import org.junit.*;
import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;

public class LongDecimal_Test {
	final static int NUM_ITER = 1000;

	public final static String[] fix = { //
			"0", "1", "-1", "420", "-31415", "123456789101112131415161718", //
			"0.0000", "1.1", "-1.10", "420.024", "-31415.51413", //
			"123456789101112131415161718.181716151413121110987654321" };

	RandomNumber rnd = new RandomNumber(100, 100);

	void log_message(String[] txt, BigDecimal[] big, LongDecimal[] lon, String test) {
		System.out.printf("test %s: ", test);
		for (int i = 0; i < txt.length; i++)
			System.out.printf("  %s", txt[i]);
		System.out.println();

		System.out.printf("  %s: ", "big ");
		for (int i = 0; i < big.length; i++)
			System.out.printf("  %s", big[i].toString());
		System.out.println();

		System.out.printf("  %s: ", "long");
		for (int i = 0; i < big.length; i++)
			System.out.printf("  %s", lon[i].toString());
		System.out.println();
	}

	boolean check_set_text(String txta) {
		LongDecimal a = new LongDecimal(txta);
		return (txta.equals(a.toString()));
	}

	@Test
	public void test_set_text() {
		// fixed numbers
		for (String s : fix)
			assertTrue(check_set_text(s));
		// random digits, numbers
		for (int i = 0; i < NUM_ITER; i++) {
			String txta = rnd.decimal_str();
			assertTrue(check_set_text(txta));
		}
	}

	boolean check_equals(String txta) {
		LongDecimal a = new LongDecimal(txta);
		LongDecimal b = new LongDecimal(txta);
		return (a.equals(b));
	}

	@Test
	public void test_equals() {
		// fixed numbers
		for (String s : fix)
			assertTrue(check_equals(s));
		// random digits, numbers
		for (int i = 0; i < NUM_ITER; i++) {
			String txta = rnd.decimal_str();
			assertTrue(check_equals(txta));
		}
	}

	boolean check_set_int(String txta) {
		if (txta.length() > 9)
			txta = txta.substring(0, 9);
		int val = Integer.parseInt(txta);
		LongDecimal a = new LongDecimal(0);
		a.set_decimal(val);
		return (val == Integer.parseInt(a.toString()));
	}

	@Test
	public void test_set_int() {
		// fixed numbers
		for (String s : LongInteger_Test.fix)
			assertTrue(check_set_int(s));
		// random digits, numbers
		for (int i = 0; i < NUM_ITER; i++) {
			String txta = Integer.toString(rnd.rand());
			assertTrue(check_set_int(txta));
		}
	}

	boolean check_copy(String txta) {
		LongDecimal a = new LongDecimal(txta);
		LongDecimal b = a.copy_decimal();
		return (a.equals(b));
	}

	@Test
	public void test_copy() {
		// fixed numbers
		for (String s : fix)
			assertTrue(check_copy(s));
		// random digits, numbers
		for (int i = 0; i < NUM_ITER; i++) {
			String txta = rnd.decimal_str();
			assertTrue(check_copy(txta));
		}
	}

	boolean check_add(String txta, String txtb) {
		BigDecimal biga = new BigDecimal(txta);
		BigDecimal bigb = (new BigDecimal(txtb)).setScale(biga.scale(), BigDecimal.ROUND_HALF_UP);
		LongDecimal a = new LongDecimal(txta);
		LongDecimal b = new LongDecimal(txtb);
		//
		biga = biga.add(bigb);
		a.add(b);
		//
		return a.equals_decimal(biga);
	}

	@Test
	public void test_add() {
		// fixed numbers
		for (String s0 : fix)
			for (String s1 : fix)
				assertTrue(check_add(s0, s1));
		// random digits, numbers
		for (int i = 0; i < NUM_ITER; i++) {
			String txta = rnd.decimal_str();
			String txtb = rnd.decimal_str();
			assertTrue(check_add(txta, txtb));
		}
	}

	boolean check_sub(String txta, String txtb) {
		BigDecimal biga = new BigDecimal(txta);
		BigDecimal bigb = (new BigDecimal(txtb)).setScale(biga.scale(), BigDecimal.ROUND_HALF_UP);
		LongDecimal a = new LongDecimal(txta);
		LongDecimal b = new LongDecimal(txtb);
		//
		biga = biga.subtract(bigb);
		a.sub(b);
		//
		return a.equals_decimal(biga);
	}

	@Test
	public void test_sub() {
		// fixed numbers
		for (String s0 : fix)
			for (String s1 : fix)
				assertTrue(check_sub(s0, s1));
		// random digits, numbers
		for (int i = 0; i < NUM_ITER; i++) {
			String txta = rnd.decimal_str();
			String txtb = rnd.decimal_str();
			assertTrue(check_sub(txta, txtb));
		}
	}

	boolean check_mul(String txta, String txtb) {
		BigDecimal biga = new BigDecimal(txta);
		BigDecimal bigb = new BigDecimal(txtb);
		LongDecimal a = new LongDecimal(txta);
		LongDecimal b = new LongDecimal(txtb);
		//
		BigDecimal bigc = biga.multiply(bigb).setScale(biga.scale(), BigDecimal.ROUND_HALF_UP);
		a.mul(b);
		//
		return a.equals_decimal(bigc);
	}

	@Test
	public void test_mul() {
		// fixed numbers
		for (String s0 : fix)
			for (String s1 : fix)
				assertTrue(check_mul(s0, s1));
		// random digits, numbers
		for (int i = 0; i < NUM_ITER; i++) {
			String txta = rnd.decimal_str();
			String txtb = rnd.decimal_str();
			assertTrue(check_mul(txta, txtb));
		}
	}

	boolean check_div(String txta, String txtb) {
		BigDecimal biga = new BigDecimal(txta);
		BigDecimal bigb = new BigDecimal(txtb);
		LongDecimal a = new LongDecimal(txta);
		LongDecimal b = new LongDecimal(txtb);
		if (b.signum() == 0)
			return true;
		//
		BigDecimal bigc = biga.divide(bigb, biga.scale(), BigDecimal.ROUND_HALF_UP);
		a.div(b, true);
		//
		return a.equals_decimal(bigc);
	}

	@Test
	public void test_div() {
		// fixed numbers
		for (String s0 : fix)
			for (String s1 : fix)
				assertTrue(check_div(s0, s1));
		// random digits, numbers
		for (int i = 0; i < NUM_ITER; i++) {
			String txta = rnd.decimal_str();
			String txtb = rnd.decimal_str();
			assertTrue(check_div(txta, txtb));
		}
	}

}
