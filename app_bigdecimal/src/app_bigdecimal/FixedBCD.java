package app_bigdecimal;

import team.sumus.Log;

public class FixedBCD {
	public static void test() {
		Log.message_time(">> START TEST >>\n");
		//
		FixedBCD[] fbcd = new FixedBCD[10];
		//
		fbcd[0] = new FixedBCD(0);
		fbcd[0] = new FixedBCD(1);
		fbcd[0] = new FixedBCD(2);
		//
		Log.message_time("<< FINIS TEST <<\n");
	}

	// =========================================================================
	boolean negative;
	int dgtsFraction;
	byte[] bcd;

	/**
	 * Создание числа в заданном формате со значением "0".
	 * 
	 * @param dgtsFraction Количество десятичных цифр в дробной части.
	 */
	public FixedBCD(int dgtsFraction) {
		if (dgtsFraction < 0)
			throw new Error();
		this.dgtsFraction = dgtsFraction;
		bcd = new byte[_bcd_value_length(dgtsFraction)];
	}

	public boolean is_negative() {
		return negative;
	}

	public void set_negative(boolean negative) {
		this.negative = negative;
	}

	public boolean is_zero() {
		return _number_of_digits() == 0;
	}

	public void mul_pwr10(int pwr) {
	}

	// =========================================================================
	static int _bcd_value_length(int digits) {
		return (digits + 1) / 2;
	}

	int _number_of_digits() {
		for (int i = bcd.length - 1; i >= 0; i++) {
			byte b = bcd[i];
			if (b != 0) {
				if ((b & 0xF0) != 0)
					return 2 * i + 2;
				else
					return 2 * i + 1;
			}
		}
		return 0;
	}

	/**
	 * Удаляет нули из 
	 * @return
	 */
	int _trim_leading_zeroes() {
		int nod = _number_of_digits();
		if (nod <= dgtsFraction)
			return dgtsFraction;
		//
		int bvl = _bcd_value_length(nod);
		if (bvl < bcd.length) {
			byte[] bcd2 = new byte[bvl];
			System.arraycopy(bcd, 0, bcd2, 0, bvl);
			bcd = bcd2;
		}
		return nod;
	}

}
