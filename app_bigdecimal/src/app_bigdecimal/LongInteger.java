package app_bigdecimal;

import java.util.Arrays;
import java.util.Formatter;

public class LongInteger {
	static final long SIGN_MASK = Byte.MIN_VALUE;

	boolean sign;
	byte[] val;

	// =========================================================================
	/**
	 * Получение количества значащих ячеек. Фактически это номер самой старшей
	 * ненулевой ячейки.
	 * 
	 * @param nmbA Массив числа.
	 * @return Количество значащих ячеек числа.
	 */
	static int _length(byte[] nmbA) {
		for (int i = nmbA.length - 1; i >= 0; i--)
			if (nmbA[i] != 0)
				return i + 1;
		return 0;
	}

	/**
	 * Бит-инверсия числа.
	 * 
	 * @param nmbA Число.
	 */
	static void _inverse(byte[] nmbA) {
		for (int i = 0; i < nmbA.length; i++) {
			nmbA[i] = (byte) ~nmbA[i];
		}
	}

	/**
	 * Дополнение числа. Представляет разность нуля и этого числа.
	 * 
	 * @param nmbA Число.
	 * @return Перенос в старший разряд.
	 */
	static int _complement(byte[] nmbA) {
		int c = 1;
		for (int i = 0; i < nmbA.length; i++) {
			c = (~nmbA[i] & 0xFF) + c;
			nmbA[i] = (byte) (c & 0xFF);
			c = (c >> Byte.SIZE) & 1;
		}
		return c;
	}

	/**
	 * Сложение двух чисел в формате результата. Отсутствующие разряды слагаемых
	 * считаются нулями. Избыточные разряды слагаемых игнорируются. Допустимо в
	 * качестве результата использовать любой из операндов.
	 * 
	 * @param nmbA Первое слагаемое.
	 * @param nmbB Второе слагаемое.
	 * @param nmbC Результат.
	 * @return Перенос в старший разряд.
	 */
	static int _add(byte[] nmbA, byte[] nmbB, byte[] nmbC) {
		int c = 0;
		for (int i = 0; i < nmbC.length; i++) {
			int a = i < nmbA.length ? nmbA[i] & 0xFF : 0;
			int b = i < nmbB.length ? nmbB[i] & 0xFF : 0;
			c += a + b;
			nmbC[i] = (byte) (c & 0xFF);
			c = (c >> Byte.SIZE) & 1;
		}
		return c;
	}

	/**
	 * Преобразование между представлением неотрицательных чисел в
	 * <b>little-endian</b> и <b>big-endian</b>.
	 * 
	 * @param nmbA преобразуемый массив.
	 */
	public static void transpose(byte[] nmbA) {
		int cnt = nmbA.length / 2;
		if (cnt <= 0)
			return;
		int i0 = 0;
		int i1 = nmbA.length - 1;
		for (int i = cnt; i > 0; i--) {
			byte b0 = nmbA[i0];
			byte b1 = nmbA[i1];
			nmbA[i0++] = b1;
			nmbA[i1--] = b0;
		}
	}

	// =========================================================================
	LongInteger() {
	}

	public LongInteger(LongInteger nmb) {
		copy(nmb);
		update();
	}

	/**
	 * Translates a byte array containing the two's-complement binary representation
	 * of a number into a number. The input array is assumed to be in little-endian
	 * byte-order: the least significant byte is in the zeroth element.
	 * 
	 * @param nmb little-endian two's-complement binary representation of number.
	 */
	public LongInteger(byte[] nmb) {
		int len = nmb.length;
		if (len == 0) {
			val = new byte[0];
			return;
		}
		val = Arrays.copyOf(nmb, len);
		if (val[len - 1] < 0) {
			sign = true;
			_complement(val);
		}
		update();
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		LongInteger b = (LongInteger) obj;
		if (sign != b.sign)
			return false;
		if (!Arrays.equals(val, b.val))
			return false;
		return true;
	}

	/**
	 * Получение знака числа.
	 * 
	 * @return -1, 0, 1 если значение этого числа отрицательное, ноль или
	 *         положительное.
	 */
	public int signum() {
		if (_length(val) == 0)
			return 0;
		return sign ? -1 : 1;
	}

	/**
	 * Устранение старших нулевых ячеек.
	 */
	public LongInteger update() {
		int len = _length(val);
		if (len < val.length)
			val = Arrays.copyOf(val, len);
		return this;
	}

	/**
	 * Инвертирование знака.
	 */
	public LongInteger negate() {
		sign = !sign;
		return this;
	}

	/**
	 * Создание копии содержимого.
	 * 
	 * @param nmbB Образец для копирования.
	 */
	public LongInteger copy(LongInteger nmbB) {
		sign = nmbB.sign;
		val = Arrays.copyOf(nmbB.val, nmbB.val.length);
		return this;
	}

	/**
	 * Сложение двух целых чисел.
	 * 
	 * @param nmbB Второе число.
	 * @return Результат.
	 */
	public LongInteger int_add(LongInteger nmbB) {
		int sign1 = nmbB.signum();
		if (sign1 == 0) {
			// второе слагаемое == 0
			return new LongInteger(this);
		}
		int sign0 = signum();
		if (sign0 == 0) {
			// первое слагаемое == 0
			return (new LongInteger(nmbB)).negate();
		}
		int len = Math.max(this.val.length, nmbB.val.length);
		LongInteger nmbC = new LongInteger();
		if (sign0 == sign1) {
			// знаки ненулевых слагаемых равны.
			// Перенос возможно потребует расширения числа
			nmbC.sign = sign;
			nmbC.val = new byte[len + 1];
			_add(this.val, nmbB.val, nmbC.val);
		} else {
			// Знаки ненулевых слагаемых разные.
			nmbC.sign = sign;
			nmbC.val = Arrays.copyOf(this.val, len);
			_complement(nmbC.val); // A = N-a
			int c = _add(nmbC.val, nmbB.val, nmbC.val); // C.A = N-a + b = N + (b - a)
			if (c != 0)
				nmbC.negate(); // |b| >= |a|
			else
				_complement(nmbC.val); // |b| < |a|
		}
		return nmbC.update();
	}

	/**
	 * Разность двух целых чисел.
	 * 
	 * @param nmbB Второе число.
	 * @return Результат.
	 */
	public LongInteger int_sub(LongInteger nmbB) {
		nmbB.negate();
		LongInteger nmbC = this.int_add(nmbB);
		nmbB.negate();
		return nmbC;
	}

	/**
	 * Преобразование в шестнадцатеричный вид со знаком.
	 * 
	 * @return Строка результата.
	 */
	public String toString16() {
		int sign = signum();
		if (sign == 0)
			return "0";
		Formatter formatter = new Formatter();
		formatter.format(sign < 0 ? "-" : "");
		String fmt = "%x";
		for (int i = val.length - 1; i >= 0; i--) {
			formatter.format(fmt, val[i]);
			fmt = "%02x";
		}
		String s = formatter.toString();
		formatter.close();
		return s;
	}

}
