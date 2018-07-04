package app_bigdecimal;

import java.util.Arrays;

import team.sumus.Log;

public class BCD {
	public static void test() {
		Log.message_time(">> START TEST >>\n");
		//
		BCD[] bcd = new BCD[10];
		//
		bcd[0] = new BCD(0);
		bcd[0] = new BCD(1);
		bcd[0] = new BCD(2);
		//
		Log.message_time("<< FINIS TEST <<\n");
	}

	// =========================================================================
	boolean neg;
	byte[] val;

	public BCD(long v) {
		if (v == Long.MIN_VALUE)
			throw new Error();
		//
		neg = v < 0;
		if (neg)
			v = -v;
		//
		int len = _number_of_digits(v);
		val = new byte[len];
		for (int i = 0; i < len; i++) {
			byte d0 = (byte) (v % 10);
			v = v / 10;
			byte d1 = (byte) (v % 10);
			v = v / 10;
			val[i] = (byte) ((d1 << 4) | d0);
		}
	}

	public BCD(BCD bcd) {
		this.neg = bcd.neg;
		this.val = Arrays.copyOf(bcd.val, bcd.val.length);
	}

	public boolean is_negative() {
		return neg;
	}

	public void inv_negative() {
		neg = !neg;
	}

	public void set_negative(boolean negative) {
		this.neg = negative;
	}

	public boolean is_zero() {
		return _number_of_digits(val) == 0;
	}

	// =========================================================================
	public void int_add(BCD bcd) {
		if (is_negative() == bcd.is_negative()) {
			abs_add(bcd.val);
		} else {
			boolean neg = is_negative();
			abs_sub(bcd.val);
			if (neg)
				inv_negative();
		}
	}

	public void int_sub(BCD bcd) {
		boolean neg = bcd.is_negative();
		bcd.set_negative(!neg);
		int_add(bcd);
		bcd.set_negative(neg);
	}

	// =========================================================================
	public void abs_add(byte[] val1) {
		int nod0 = _number_of_digits(val);
		int len0 = val.length;

		int nod1 = _number_of_digits(val1);
		int len1 = val1.length;

		int nod2 = Math.max(nod0, nod1) + 1;
		int len2 = _bcd_length(nod2);

		byte[] vv = new byte[len2];
		int v2 = 0; // carry inside
		for (int i = 0; i < len2; i++) {
			int v0 = i < len0 ? val[i] & 0xFF : 0;
			int v1 = i < len1 ? val1[i] & 0xFF : 0;
			//
			v2 += (v0 & 0xF) + (v1 & 0xF);
			if (v2 > 9)
				v2 += 6;
			//
			v2 += (v0 & 0xF0) + (v1 & 0xF0);
			if (v2 > 0x90)
				v2 += 0x60;
			//
			vv[i] = (byte) (v2 & 0xFF);
			v2 >>= 8;
		}

		nod0 = _number_of_digits(vv);
		len0 = _bcd_length(nod0);
		val = new byte[len0];
		System.arraycopy(vv, 0, val, 0, len0);
	}

	public void abs_sub(byte[] v) {

	}

	// =========================================================================
	static int _bcd_length(int digits) {
		return (digits + 1) / 2;
	}

	static int _number_of_digits(long v) {
		int z = 0;
		while (v > 0) {
			v = v / 10;
			z++;
		}
		return z;
	}

	static int _number_of_digits(byte[] v) {
		for (int i = v.length - 1; i >= 0; i++) {
			byte b = v[i];
			if (b != 0) {
				if ((b & 0xF0) != 0)
					return 2 * i + 2;
				else
					return 2 * i + 1;
			}
		}
		return 0;
	}

	// =========================================================================
}
