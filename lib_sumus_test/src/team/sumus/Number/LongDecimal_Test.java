package team.sumus.Number;

import org.junit.*;
import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.math.MathContext;

public class LongDecimal_Test {
	final static int NUM_ITER = 1000;

	public final static String[] fix = { //
			"0", "1", "-1", "420", "-31415", "123456789101112131415161718", //
			"0.0000", "1.1", "-1.10", "420.024", "-31415.51413", //
			"123456789101112131415161718.181716151413121110987654321" };

	RandomNumber rnd = new RandomNumber(100, 100);

	boolean check_set_text(String txta) {
		LongDecimal a = new LongDecimal();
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
			String txta = rnd.decimal_str();
			assertTrue(check_set_text(txta));
		}
	}

	boolean check_equals(String txta) {
		LongDecimal a = new LongDecimal();
		LongDecimal b = new LongDecimal();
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
			String txta = rnd.decimal_str();
			assertTrue(check_equals(txta));
		}
	}

	boolean check_set_int(String txta) {
		if (txta.length() > 9)
			txta = txta.substring(0, 9);
		int val = Integer.parseInt(txta);
		LongDecimal a = new LongDecimal();
		a.set(val);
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
		LongDecimal a = new LongDecimal();
		LongDecimal b = new LongDecimal();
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
			String txta = rnd.decimal_str();
			assertTrue(check_copy(txta));
		}
	}

	boolean check_add(String txta, String txtb) {
		BigDecimal biga = new BigDecimal(txta);
		BigDecimal bigb = new BigDecimal(txtb);
		LongDecimal a = new LongDecimal();
		LongDecimal b = new LongDecimal();
		a.set(txta);
		b.set(txtb);
		//
//		MathContext mc = new MathContext(a.fraction());
		int f =a.fraction();
		biga = biga.add(bigb);
		biga = biga.setScale(f,BigDecimal. ROUND_HALF_UP);
		a.add(b);
		//
		String txt_big = biga.toString();
		String txt_lon = a.toString();

//		if (!txt_big.equals(txt_lon)) {
		{
			System.out.printf(" %s + %s = \n", txta, txtb);
			System.out.printf(" %s\n %s\n\n", txt_big, txt_lon);
		}

		return biga.toString().equals(a.toString());
	}

	@Test
	public void test_add() {
		assertTrue(check_add("1.1", "-1.10"));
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

}
