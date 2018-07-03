package app_bigdecimal;

import java.util.Arrays;

/**
 * Если произошло переполнение, результат операции
 * 
 * @author Engi Sumus
 *
 */
public class FixedDecimal {
	static final int SIGN_MASK = Integer.MIN_VALUE;
	static final long CARRY_MASK = 1L << Integer.SIZE;
	static final long INTGR_MASK = CARRY_MASK - 1;

	static final double P10_TO_P2 = 1 / Math.log10(2);
	static final FixedDecimal OVERFLOW = new FixedDecimal(0, 0);

	/**
	 * Общее количество десятичных цифр в числе.
	 */
	int digts;

	/**
	 * Количество десятичных цифр в дробной части.
	 */
	int fracs;

	/**
	 * Признак отрицательного числа.
	 */
	boolean negative;

	/**
	 * Представление десятичного рационального числа.
	 */
	int[] n;

	/**
	 * Создание числа в заданном формате со значением "0".
	 * 
	 * @param digts Общее количество десятичных цифр в числе.
	 * @param fracs Количество десятичных цифр в дробной части.
	 */
	public FixedDecimal(int digts, int fracs) {
		if ((digts < fracs) || (fracs < 0))
			throw new Error();
		this.digts = digts;
		this.fracs = fracs;
		n = new int[_n_length(digts)];
	}

	/**
	 * Получение размера массива, который может вместить требуемое число.
	 * 
	 * @param digits количество десятичных цифр.
	 * @return размер массива.
	 */
	static int _n_length(int digits) {
		int bits = 1 + (int) Math.round(0.5001 + digits * P10_TO_P2);
		int len = (bits + Integer.SIZE - 1) / Integer.SIZE;
		return len;
	}

	/**
	 * Создание копии числа.
	 * 
	 * @param fd образец для копирования.
	 */
	public FixedDecimal(FixedDecimal fd) {
		digts = fd.digts;
		fracs = fd.fracs;
		negative = fd.negative;
		n = Arrays.copyOf(fd.n, fd.n.length);
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		FixedDecimal fd = (FixedDecimal) obj;
		if (digts != fd.digts)
			return false;
		if (fracs != fd.fracs)
			return false;
		if (negative != fd.negative)
			return false;
		if (!Arrays.equals(n, fd.n))
			return false;
		return true;
	}

	public void set_value_on_pwr10(int pwr10) {
		// TODO
	}

	/**
	 * Задание значения по текстовой строке. Отрицательные числа начинаются с "-".
	 * 
	 * @param text Текстовое представление числа.
	 */
	public void set_value_on_text(String text) {
		negative = text.startsWith("-");
		if (negative)
			text = text.substring(1);
		int posPoint = text.indexOf(".");
		int numDigFra;
		if (posPoint < 0)
			numDigFra = 0;
		else { // есть дробная часть
			numDigFra = text.length() - 1 - posPoint;
			text = text.replace(".", "");
		}
		if (digts < text.length())
			throw new Error();
		if (fracs < numDigFra)
			throw new Error();
		// Преобразовать строку из десятичных цифр в "длинное целое".
		final int pp = 9; // максимальное количество цифр в одной порции.
		int pwr = 0; // степень 10 для порции.
		int p = text.length(); // позиция границы порции.
		while (true) {
			int b = p - pp; // позиция начала порции.
			if (b < 0)
				b = 0;
			if (b >= p)
				break;
			// порция
			String s = text.substring(b, p);
			int x = Integer.parseInt(s);
			_add_pwr(x, pwr);
			//
			p = b;
			pwr += 9;
		}
	}

	/**
	 * Представление значения как текстовая строка.
	 * 
	 * @return Значение с удалёнными нулями справа и слева.
	 */
	public String get_value_as_text() {
		if (is_overflow())
			return "OVERFLOW";
		final int pw = 1000 * 1000 * 1000;
		FixedDecimal fd = new FixedDecimal(this);
		//
		String text = "";
		int res = _div_res(pw);

		// TODO

		if (fracs > 0) {
			int posPoint = digts - fracs;
			int numDigFra = fracs;
			int numDig = digts;
			while (numDigFra > 1) {
				if (text.charAt(numDig - 1) != '0')
					break;
				numDigFra--;
				numDig--;
			}
			text = text.substring(0, numDig);

			text = text.substring(0, posPoint) + "." + text.substring(posPoint, text.length());

		}
		if (negative)
			text = "-" + text;
		return text;
	}

	public boolean is_overflow() {
		return (digts == 0);
	}

	public boolean is_negative() {
		return negative;
	}

	public boolean is_zero() {
		if (is_overflow())
			return false;
		for (int i = 0; i < n.length; i++)
			if (n[i] != 0)
				return false;
		return true;
	}

	public void set_negative(boolean negative) {
		this.negative = negative;
	}

	/**
	 * Изменить формат числа: количество цифр в дробной части. При сокращении
	 * количества цифр дробной части производится округление.
	 * 
	 * @param fracs новое количество цифр дробной части
	 */
	public void set_format_fractional(int fracs) {
		if (this.fracs > fracs) {
			int digts2del = this.fracs - fracs;
			FixedDecimal fd = new FixedDecimal(digts2del + 1, 0);
			fd.set_value_on_pwr10(digts2del);
			div(fd);
			this.fracs = fracs;
			return;
		}
		if (this.fracs < fracs) {
			int digts2add = fracs - this.fracs;
			FixedDecimal fd = new FixedDecimal(digts2add + 1, 0);
			fd.set_value_on_pwr10(digts2add);
			mul(fd);
			this.fracs = fracs;
			return;
		}
	}

	/**
	 * Изменить формат числа. При сокращении количества цифр дробной части
	 * производится округление.
	 * 
	 * @param digts новое общее количество цифр
	 * @param fracs новое количество цифр дробной части
	 */
	public void set_format_fractional(int digts, int fracs) {
		if (this.fracs > fracs) {
			int digts2del = this.fracs - fracs;
			FixedDecimal fd = new FixedDecimal(digts2del + 1, 0);
			div(fd);
			this.fracs = fracs;
		}
		if (this.fracs < fracs) {
			for (int digts2add = fracs - this.fracs; digts2add > 0; digts2add--)
				_mul(10);
			this.fracs = fracs;
		}
		if (this.digts != digts) {
			int len = _n_length(digts);
			if (n.length != len) {
				int[] m = new int[len];
				int cpy = len <= n.length ? len : n.length;
				System.arraycopy(n, 0, m, 0, cpy);
				n = m;
			}
			this.digts = digts;
		}
	}

	/**
	 * Прибавить неформатированное целое со степенью 10.
	 * 
	 * @param v   неформатированное целое
	 * @param pwr степень 10.
	 */
	void _add_pwr(int v, int pwr) {
		// TODO
	}

	/**
	 * Разделить на целое с получением остатка.
	 * 
	 * @param d
	 * @return
	 */
	int _div_res(int d) {
		// TODO
		return 0;
	}

	/**
	 * Разделить на целое с округлением остатка.
	 * 
	 * @param d
	 * @return
	 */
	void _div_round(int d) {
		// TODO
	}

	public static FixedDecimal create_on_text(String text, int digitsInteger, int digitsFractional) {
		FixedDecimal r = new FixedDecimal(digitsInteger, digitsFractional);
		boolean isNegSign = text.startsWith("-");
		if (isNegSign)
			text = text.substring(1);
		int posPoint = text.indexOf(".");

		int numDigFra = 0;
		if (posPoint >= 0) { // есть дробная часть
			numDigFra = text.length() - 1 - posPoint;
			text = text.replace(".", "");
		}

		// TODO
		throw new Error("not defined yet");

	}

	/**
	 * @return Количество десятичных цифр в дробной части.
	 */
	public int get_digitsFractional() {
		return fracs;
	}

	/**
	 * Получить текстовое представление числа без "лидирующих" и "завершающих"
	 * нулей.
	 * 
	 * @return Текстовое представление числа.
	 */
	public String get_number_as_text() {
		// TODO
		throw new Error("not defined yet");
	}

	void _neg() {
		for (int i = 0; i < n.length; i++)
			n[i] = ~n[i];
		_add(1);
	}

	void _add(int v) {
		long w = 0;
		for (int i = 0; i < n.length; i++) {
			w = (w >> Integer.SIZE) & 1L;
			w += n[i] + v;
			n[i] = (int) (w & INTGR_MASK);
			v = 0;
		}
	}

	void _add(FixedDecimal fd) {
		long w = 0;
		for (int i = 0; i < n.length; i++) {
			w = (w >> Integer.SIZE) & 1L;
			w += n[i] + fd.n[i];
			n[i] = (int) (w & INTGR_MASK);
		}
	}

	void _mul(int v) {
		// TODO
	}

	/**
	 * Создание числа по целому.
	 * 
	 * @param integer          Целочисленное представление числа.
	 * @param digitsInteger    Количество десятичных цифр в целой части.
	 * @param digitsFractional Количество десятичных цифр в дробной части.
	 * @return Полученное число.
	 */
	public static FixedDecimal create_on_integer(long integer, int digitsInteger, int digitsFractional) {
		// TODO
		throw new Error("not defined yet");
	}

	/**
	 * Изменение формата представления числа. Если количество цифр в дробной части
	 * меньше чем раньше, будет произведено округление.
	 * 
	 * @param digitsInteger    Количество десятичных цифр в целой части.
	 * @param digitsFractional Количество десятичных цифр в дробной части.
	 * @return Число в новом формате.
	 */
	public FixedDecimal change_format(int digitsInteger, int digitsFractional) {
		// TODO
		throw new Error("not defined yet");
	}

	public FixedDecimal add(FixedDecimal n2) {
		// TODO
		throw new Error("not defined yet");
	}

	public FixedDecimal sub(FixedDecimal n2) {
		// return add(n2.neg());
		// TODO
		throw new Error("not defined yet");
	}

	public FixedDecimal mul(FixedDecimal n2) {
		// TODO
		throw new Error("not defined yet");
	}

	public FixedDecimal div(FixedDecimal n2) {
		// TODO
		throw new Error("not defined yet");
	}

}
