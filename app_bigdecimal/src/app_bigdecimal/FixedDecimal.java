package app_bigdecimal;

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
	final int digits;

	/**
	 * Количество десятичных цифр в дробной части.
	 */
	final int digitsFractional;

	/**
	 * Представление десятичного рационального числа.
	 */
	final int[] n;

	protected FixedDecimal(int digitsInteger, int digitsFractional) {
		if (digitsInteger < 0 || digitsFractional < 0)
			throw new Error();
		this.digits = digitsInteger + digitsFractional;
		this.digitsFractional = digitsFractional;
		int digitsDecimal = digitsInteger + digitsFractional;
		int bits = 1 + (int) Math.round(0.5001 + digitsDecimal * P10_TO_P2);
		int numberLength = (bits + Integer.SIZE - 1) / Integer.SIZE;
		n = new int[numberLength];
	}

	public int get_overflow() {
		return (digits == 0) ? 1 : 0;
	}

	/**
	 * @return Количество десятичных цифр в дробной части.
	 */
	public int get_digitsFractional() {
		return digitsFractional;
	}

	/**
	 * @return <b>false</b> если число неотрицательное, <b>true</b> если число
	 *         отрицательное.
	 */
	public boolean get_sign() {
		return n[n.length - 1] < 0;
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
		boolean isNeg = get_sign();
		boolean isNegArg = v < 0;
//		if(isNeg)
		// TODO
	}

	/**
	 * Создание числа по текстовой строке. Отрицательные числа начинаются с "-".
	 * 
	 * @param text             Текстовое представление числа.
	 * @param digitsInteger    Количество десятичных цифр в целой части.
	 * @param digitsFractional Количество десятичных цифр в дробной части.
	 * @return Полученное число.
	 */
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

	public FixedDecimal neg() {
		if (get_overflow() != 0)
			return this;
		// TODO
		throw new Error("not defined yet");
	}

	public FixedDecimal add(FixedDecimal n2) {
		// TODO
		throw new Error("not defined yet");
	}

	public FixedDecimal sub(FixedDecimal n2) {
		return add(n2.neg());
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
