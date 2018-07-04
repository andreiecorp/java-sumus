package app_bigdecimal;

import java.util.Arrays;

public class LongInt {
	static final long SIGN_MASK = Long.MIN_VALUE;

	boolean neg;
	long[] val;

	// =========================================================================
	public LongInt(LongInt nmb) {
		neg = nmb.neg;
		val = Arrays.copyOf(nmb.val, nmb.val.length);
	}

	public LongInt(long nmb) {
		if (nmb == Long.MIN_VALUE) {
			neg = true;
			val = new long[2];
			val[1] = 1;
			return;
		}
		if (nmb == 0) {
			neg = false;
			val = new long[0];
			return;
		}
		val = new long[1];
		if (nmb < 0) {
			neg = true;
			nmb = -nmb;
		}
		val[0] = nmb;
	}

	public boolean is_neg() {
		return neg;
	}

	public void inv_neg() {
		neg = !neg;
	}

	public boolean is_zero() {
		return _value_words(val) == 0;
	}

	public void int_add(LongInt nmb) {
		if (neg == nmb.neg) {
			val = abs_add(val, nmb.val, true);
		} else {
			boolean negSave = neg;
			val = abs_sub(val, nmb.val);
			negSave ^= abs_absolute(val);
			if (negSave)
				inv_neg();
		}
	}

	public void int_sub(LongInt nmb) {
		nmb = new LongInt(nmb);
		nmb.inv_neg();
		int_add(nmb);
	}

	public String toString16() {
		if (val.length == 0)
			return "0";
		String res = "";
		for (int i = 0; i < val.length; i++) {
			String fmt = i == val.length - 1 ? "%x" : "%016x";
			res = String.format(fmt, val[i]) + res;
		}

		if (neg)
			res = "-" + res;
		return res;
	}

	public String toString10() {
		// TODO
		throw new Error();
	}

	// =========================================================================
	static void abs_complement(long[] nmb) {
		boolean carry = true;
		for (int i = 0; i < nmb.length; i++) {
			long v = ~nmb[i];
			if (carry) {
				v++;
				carry = v == 0;
			}
			nmb[i] = v;
		}
	}

	static boolean abs_absolute(long[] nmb) {
		if (nmb.length == 0)
			return false;
		boolean sign = (nmb[nmb.length - 1] & SIGN_MASK) != 0;
		if (sign)
			abs_complement(nmb);
		return sign;
	}

	static long[] abs_add(long[] nmb0, long[] nmb1, boolean ext_carry) {
		int len0 = nmb0.length;
		int len1 = nmb1.length;
		int lenr = Math.max(len0, len1) + (ext_carry ? 1 : 0);
		long[] res = new long[lenr];
		//
		long oper = 0;
		for (int i = 0; i < lenr; i++) {
			long ope0 = i < len0 ? nmb0[i] : 0;
			long ope1 = i < len1 ? nmb1[i] : 0;
			oper = ope0 + ope1 + oper;
			res[i] = oper;
			//
			if (((ope0 ^ ope1) & SIGN_MASK) != 0 && (oper & SIGN_MASK) == 0)
				oper = 1; // carry
			else
				oper = 0; // no carry
		}
		//
		return Arrays.copyOf(res, _value_words(res));
	}

	static long[] abs_sub(long[] nmb0, long[] nmb1) {
		int len0 = nmb0.length;
		int len1 = nmb1.length;
		int lenm = Math.max(len0, len1);
		if (len0 < lenm)
			nmb0 = _resize(nmb0, lenm);
		nmb1 = _resize(nmb1, lenm);
		abs_complement(nmb1);
		return abs_add(nmb0, nmb1, false);
	}

	static int _value_words(long[] nmb) {
		for (int i = nmb.length - 1; i >= 0; i--)
			if (nmb[i] != 0)
				return i + 1;
		return 0;
	}

	// =========================================================================
	static long[] _resize(long[] nmb, int len) {
		return Arrays.copyOf(nmb, len);
	}

}
