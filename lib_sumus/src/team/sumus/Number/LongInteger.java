package team.sumus.Number;

import java.util.Arrays;
import java.util.Formatter;

import team.sumus.Convert;
import team.sumus.Log;

public class LongInteger {
//	static final long SIGN_MASK = Byte.MIN_VALUE;

	boolean neg;
	byte[] nn;

	// =========================================================================
	/**
	 * Получение количества значащих ячеек. Фактически это номер самой старшей
	 * ненулевой ячейки.
	 * 
	 * @param aa Массив числа.
	 * @return Количество значащих ячеек числа.
	 */
	static int _length(byte[] aa) {
		for (int i = aa.length - 1; i >= 0; i--)
			if (aa[i] != 0)
				return i + 1;
		return 0;
	}

	/**
	 * Бит-инверсия числа.
	 * 
	 * @param aa Число.
	 */
	static void _inverse(byte[] aa) {
		for (int i = 0; i < aa.length; i++) {
			aa[i] = (byte) ~aa[i];
		}
	}

	/**
	 * Инкремент числа.
	 * 
	 * @param aa Число.
	 * @return Перенос в старший разряд.
	 */
	static int _inc(byte[] aa) {
		int z = 1;
		for (int i = 0; i < aa.length; i++) {
			z += aa[i] & 0xFF;
			aa[i] = (byte) (z & 0xFF);
			z = (z >> Byte.SIZE) & 1;
		}
		return z;
	}

	/**
	 * Дополнение числа. Представляет разность нуля и этого числа.
	 * 
	 * @param aa Число.
	 * @return Перенос в старший разряд.
	 */
	static int _complement(byte[] aa) {
		_inverse(aa);
		return _inc(aa);
//		int z = 1;
//		for (int i = 0; i < aa.length; i++) {
//			z = (~aa[i] & 0xFF) + z;
//			aa[i] = (byte) (z & 0xFF);
//			z = (z >> Byte.SIZE) & 1;
//		}
//		return z;
	}

	/**
	 * Сложение двух чисел в формате результата. Отсутствующие разряды слагаемых
	 * считаются нулями. Избыточные разряды слагаемых игнорируются. Допустимо в
	 * качестве результата использовать любой из операндов.
	 * 
	 * @param aa Первое слагаемое.
	 * @param bb Второе слагаемое.
	 * @param cc Результат.
	 * @return Перенос в старший разряд.
	 */
	static int _add(byte[] aa, byte[] bb, byte[] cc) {
		int z = 0;
		for (int i = 0; i < cc.length; i++) {
			int x = i < aa.length ? aa[i] & 0xFF : 0;
			int y = i < bb.length ? bb[i] & 0xFF : 0;
			z += x + y;
			cc[i] = (byte) (z & 0xFF);
			z = (z >> Byte.SIZE) & 1;
		}
		return z;
	}

	/**
	 * Преобразование между представлением неотрицательных чисел в
	 * <b>little-endian</b> и <b>big-endian</b>.
	 * 
	 * @param aa преобразуемый массив.
	 */
	public static void transpose(byte[] aa) {
		int cnt = aa.length / 2;
		if (cnt <= 0)
			return;
		int i0 = 0;
		int i1 = aa.length - 1;
		for (int i = cnt; i > 0; i--) {
			byte b0 = aa[i0];
			byte b1 = aa[i1];
			aa[i0++] = b1;
			aa[i1--] = b0;
		}
	}

	// =========================================================================
	LongInteger() {
	}

	public LongInteger(LongInteger lng) {
		copy(lng);
		update();
	}

	/**
	 * Translates a byte array containing the two's-complement binary representation
	 * of a number into a number. The input array is assumed to be in little-endian
	 * byte-order: the least significant byte is in the zeroth element.
	 * 
	 * @param aa little-endian two's-complement binary representation of number.
	 */
	public LongInteger(byte[] aa) {
		int len = aa.length;
		if (len == 0) {
			nn = new byte[0];
			return;
		}
		nn = Arrays.copyOf(aa, len);
		if (nn[len - 1] < 0) {
			neg = true;
			_complement(nn);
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
		if (neg != b.neg)
			return false;
		if (!Arrays.equals(nn, b.nn))
			return false;
		return true;
	}

	/**
	 * Получение знака числа.
	 * 
	 * @return -1, 0, 1 если значение этого числа отрицательное, ноль или
	 *         положительное.
	 */
	public byte signum() {
		if (_length(nn) == 0)
			return 0;
		return (byte) (neg ? -1 : 1);
	}

	public byte byteValue() {
		if (nn.length > 1)
			throw new Error();
		if (nn.length == 0)
			return 0;
		return nn[0];
	}

	/**
	 * Устранение старших нулевых ячеек.
	 */
	public LongInteger update() {
		int len = _length(nn);
		if (len < nn.length)
			nn = Arrays.copyOf(nn, len);
		return this;
	}

	/**
	 * Инвертирование знака.
	 */
	public LongInteger negate() {
		neg = !neg;
		return this;
	}

	/**
	 * Создание копии содержимого.
	 * 
	 * @param b Образец для копирования.
	 */
	public LongInteger copy(LongInteger b) {
		neg = b.neg;
		nn = Arrays.copyOf(b.nn, b.nn.length);
		return this;
	}

	/**
	 * Сложение двух целых чисел.
	 * 
	 * @param b Второе число.
	 * @return Результат.
	 */
	public LongInteger int_add(LongInteger b) {
		LongInteger a = this;
		byte siga = a.signum();
		if (siga == 0) {
			// первое слагаемое == 0
			return (new LongInteger(b));
		}
		byte sigb = b.signum();
		if (sigb == 0) {
			// второе слагаемое == 0
			return new LongInteger(this);
		}
		LongInteger c = new LongInteger();
		int len = Math.max(a.nn.length, b.nn.length);
		if (siga == sigb) {
			// знаки ненулевых слагаемых равны. Перенос, возможно, потребует расширения
			// числа.
			c.neg = neg;
			c.nn = new byte[len + 1];
			_add(a.nn, b.nn, c.nn);
		} else {
			// Знаки ненулевых слагаемых разные.
			c.neg = neg;
			c.nn = Arrays.copyOf(a.nn, len);
			_complement(c.nn); // A = N-a
			int z = _add(c.nn, b.nn, c.nn); // C.A = N-a + b = N + (b - a)
			if (z != 0)
				c.negate(); // |b| >= |a|
			else
				_complement(c.nn); // |b| < |a|
		}
		return c.update();
	}

	/**
	 * Разность двух целых чисел.
	 * 
	 * @param b Второе число.
	 * @return Результат.
	 */
	public LongInteger int_sub(LongInteger b) {
		b.negate();
		LongInteger c = int_add(b);
		b.negate();
		return c;
	}

//		dmsg("--------------------------------\n");
//		dmsg("        %s\n", Convert.bytes_to_string16(a.nn, true));

	public static boolean debug = false;

	static void ddmsg(String format, Object... args) {
		if (debug)
			Log.message(format, args);
	}

	public LongInteger int_mul(LongInteger b) {
		LongInteger a = this;
		//
		byte siga = a.signum();
		if (siga == 0)
			return new LongInteger(a);
		byte sigb = b.signum();
		if (sigb == 0)
			return new LongInteger(b);

		int lenc = a.nn.length + b.nn.length;
		LongInteger c = new LongInteger();
		c.neg = siga != sigb;
		c.nn = new byte[lenc];

		for (int j = 0; j < a.nn.length; j++) {
			final byte v = a.nn[j];
			for (int i = 0; i < b.nn.length; i++) {
				final byte w = b.nn[i];
				int x = (v & 0xFF) * (w & 0xFF);
				//
				int k = j + i;
				int z = (c.nn[k + 0] & 0xFF) | ((c.nn[k + 1] & 0xFF) << 8);
				x += z;
				c.nn[k++] = (byte) (x & 0xFF);
				x >>= 8;
				c.nn[k++] = (byte) (x & 0xFF);
				//
				while (true) {
					x >>= 8;
					byte u = (byte) (x & 0xFF);
					if (u == 0)
						break;
					x = (c.nn[k] & 0xFF) + u;
					c.nn[k++] = (byte) (x & 0xFF);
				}
			}
		}
		//
		return c.update();
	}

	/**
	 * Деление на число с получением остатка и возможностью округения.
	 * 
	 * <b>ВАЖНО!</b> В Java операция получения остатка деления чисел со знаком
	 * отличается от математической. Знак остатка приравнивается к знаку делимого. В
	 * математике остаток всегда неотрицательный.
	 * 
	 * @param b     Делитель.
	 * @param round Признак необходимости округления.
	 * @return Пара "неполное частное", "остаток".
	 */
	public LongInteger[] int_div(byte b, boolean round) {
		if (b == 0)
			return null;
		//
		LongInteger[] qr = new LongInteger[2];
		LongInteger q = qr[0] = new LongInteger();
		LongInteger r = qr[1] = new LongInteger();
		//
		LongInteger a = this;
		int siga = a.signum();
		if (siga == 0) {
			q.nn = new byte[0];
			r.nn = new byte[0];
			return qr;
		}
		//
		q.neg = (siga < 0) != (b < 0);
		q.nn = new byte[a.nn.length];
		r.neg = a.neg;
		r.nn = new byte[Byte.BYTES];
		//
		int x = 0;
		int y = Math.abs(b);
		for (int j = a.nn.length - 1; j >= 0; j--) {
			x = (x << 8) | (a.nn[j] & 0xFF);
			q.nn[j] = (byte) (x / y);
			x = x % y;
		}
		r.nn[0] = (byte) x;
		//
		if (round && (x >= (y / 2)))
			_inc(q.nn);
		//
		q.update();
		r.update();
		return qr;
	}

	public LongInteger[] int_div(LongInteger b, boolean round) {
		int sigb = b.signum();
		if (sigb == 0)
			return null;
		// TODO
		return null;
	}

	// =========================================================================
	/**
	 * Преобразование в шестнадцатеричный вид со знаком.
	 * 
	 * @return Строка результата.
	 */
	public String toString16() {
		byte sign = signum();
		if (sign == 0)
			return "0";
		return (sign < 0 ? "-" : "") + Convert.bytes_to_string16(nn, false);
	}

	/**
	 * Преобразование в десятичный вид со знаком.
	 * 
	 * @return Строка результата.
	 */
	public String toString10() {
		byte sign = signum();
		if (sign == 0)
			return "0";
		LongInteger[] cc = new LongInteger[2];
		cc[0] = this;
		StringBuilder sb = new StringBuilder((8 * nn.length + 2) / 3);
		while (cc[0].signum() != 0) {
			cc = cc[0].int_div((byte) 10, false);
			sb.insert(0, String.format("%d", cc[1].byteValue()));
		}
		if (sign < 0)
			sb.insert(0, '-');
		return sb.toString();
	}

}
