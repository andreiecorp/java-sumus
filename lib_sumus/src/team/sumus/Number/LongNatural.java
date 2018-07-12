package team.sumus.Number;

import java.nio.ByteBuffer;
import java.util.Arrays;

import team.sumus.Log;

public class LongNatural {
	// =========================================================================
	// вспомогательные методы

	/**
	 * Получение количества значащих байтов числа.
	 * 
	 * @param a число
	 * @return Количество значащих байтов числа.
	 */
	public static int numSizeByte(byte[] a) {
		for (int i = 0; i < a.length; i++)
			if (a[i] != 0)
				return a.length - i;
		return 0;
	}

	/**
	 * Найти старший ненулевой бит. Если все биты нулевые, результат -1.
	 * 
	 * @param a число
	 * @return Индекс/степень старшего ненулевого бита.
	 */
	public static int numBitHighest(byte[] a) {
		for (int i = 0; i < a.length; i++) {
			byte b = a[i];
			if (b == 0)
				continue;
			int p = (a.length - i) * Byte.SIZE - 1;
			while ((b & 0x80) == 0) {
				b <<= 1;
				p--;
			}
			return p;
		}
		return -1;
	}

	/**
	 * Найти младший ненулевой бит. Есил все биты нулевые, результат -1.
	 * 
	 * @param a число
	 * @return Индекс младшего ненулевого бита.
	 */
	public static int numBitLowest(byte[] a) {
		for (int i = a.length - 1; i >= 0; i--) {
			byte b = a[i];
			if (b == 0)
				continue;
			int p = (a.length - 1 - i) * Byte.SIZE;
			while ((b & 0x01) == 0) {
				b >>= 1;
				p++;
			}
			return p;
		}
		return -1;
	}

	/**
	 * Бит-инверсия числа.
	 * 
	 * @param num число
	 */
	static void numInverse(byte[] num) {
		for (int i = 0; i < num.length; i++) {
			num[i] = (byte) ~num[i];
		}
	}

	/**
	 * Прибавление (беззнаковой) константы. Переполнение игнорируется.
	 * 
	 * @param a число
	 * @param n Прибавляемая константа.
	 */
	static void numIncrement(byte[] a, int n) {
		for (int i = a.length - 1; i >= 0; i--) {
			n += a[i] & 0xFF;
			a[i] = (byte) (n & 0xFF);
			n = (n >> Byte.SIZE) & Integer.MAX_VALUE;
		}
	}

	/**
	 * Дополнение числа. Представляет разность нуля и этого числа.
	 * 
	 * @param a число
	 */
	static void numComplement(byte[] a) {
		numInverse(a);
		numIncrement(a, (byte) 1);
	}

	/**
	 * Перестановка байтов числа: первый-последний, второй-предпоследний, ...
	 * 
	 * @param a число
	 */
	public static void reverseBytes(byte[] a) {
		int cnt = a.length / 2;
		if (cnt <= 0)
			return;
		int i0 = 0;
		int i1 = a.length - 1;
		for (int i = cnt; i > 0; i--) {
			byte a0 = a[i0];
			byte a1 = a[i1];
			a[i0++] = a1;
			a[i1--] = a0;
		}
	}

	/**
	 * Сложение двух чисел.
	 * 
	 * @param a первое слагаемое, результат
	 * @param b второе слагаемое
	 */
	public static void numAdd(byte[] a, byte[] b) {
		int z = 0;
		for (int i = a.length - 1, j = b.length - 1; i >= 0; i--, j--) {
			int x = a[i] & 0xFF;
			int y = j < 0 ? 0 : b[j] & 0xFF;
			z += x + y;
			a[i] = (byte) (z & 0xFF);
			z = (z >> Byte.SIZE) & 1;
		}
	}

	/**
	 * Умножение двух чисел.
	 * 
	 * @param a первый множитель
	 * @param b второй множитель
	 * @return результат
	 */
	public static byte[] numMul(byte[] a, byte[] b) {
		byte[] c = new byte[a.length + b.length];
		//
		int l = c.length - 1;
		for (int i = a.length - 1; i >= 0;) {
			int k = l--;
			int x = 0;
			int ma = a[i--] & 0xFF;
			for (int j = b.length - 1; j >= 0;) {
				int mb = b[j--] & 0xFF;
				int mc = ma * mb;
				x += mc;
				x += (byte) (c[k] & 0xFF);
				c[k--] = (byte) (x & 0xFF);
				x >>= Byte.SIZE;
				Log.message_debug("  mc=%04x  x=%04x  c=%s\n",mc, x, (new LongNatural(c)).toString(16));
			}
			
			while ((x != 0) && (k >= 0)) {
				x += (byte) (c[k] & 0xFF);
				c[k--] = (byte) (x & 0xFF);
				x >>= Byte.SIZE;
			}
				Log.message_debug("..c=%s\n", (new LongNatural(c)).toString(16));
			
			if(x!=0) Log.message("error!\n");
		//	Log.message_debug(" carry x=%x", x); Log.message_debug("  c=%s\n", (new LongNatural(c)).toString(16)); 
		}
		return c;
	}

	/**
	 * Сдвиг влево/умножить на степень 2.
	 * 
	 * @param a число.
	 * @param p количество битов сдвига, должно быть положительным.
	 */
	public static void numShl(byte[] a, int p) {
		if (p < 0)
			throw new Error();
		if (p == 0)
			return;
		int p8 = p / Byte.SIZE; // размер байтового сдвига
		int siz = a.length - p8;
		if (p8 > 0) { // по-байтовый сдвиг = [x8] битов
			if (siz <= 0) { // сдвиг превышает размер
				Arrays.fill(a, (byte) 0);
				return;
			}
			System.arraycopy(a, p8, a, 0, siz);
			Arrays.fill(a, siz, a.length, (byte) 0);
		}
		int p0 = p % Byte.SIZE;
		if (p0 > 0) { // по-битовый сдвиг = [0..7] битов
			int x = 0;
			for (int i = siz - 1; i >= 0; i--) {
				x |= (a[i] & 0xFF) << p0;
				a[i] = (byte) (x & 0xFF);
				x >>= Byte.SIZE;
			}
		}
	}

	/**
	 * Сдвиг вправо/поделить на степень 2.
	 * 
	 * @param a число.
	 * @param p количество битов сдвига, должно быть положительным.
	 */
	public static void numShr(byte[] a, int p) {
		if (p < 0)
			throw new Error();
		if (p == 0)
			return;
		int p8 = p / Byte.SIZE; // размер байтового сдвига
		int siz = a.length - p8;
		if (p8 > 0) { // по-байтовый сдвиг = [x8] битов
			if (siz <= 0) { // сдвиг превышает размер
				Arrays.fill(a, (byte) 0);
				return;
			}
			System.arraycopy(a, 0, a, p8, siz);
			Arrays.fill(a, 0, p8, (byte) 0);
		}
		int p0 = p % Byte.SIZE;
		if (p0 > 0) { // по-битовый сдвиг = [0..7] битов
			int pm = Byte.SIZE - p0;
			int x = 0;
			for (int i = p8; i < a.length; i++) {
				x |= (a[i] & 0xFF) << pm;
				a[i] = (byte) ((x >> Byte.SIZE) & 0xFF);
				x <<= Byte.SIZE;
			}
		}
	}

	// =========================================================================
	byte[] num;

	// =========================================================================
	void _capacity(int len) {
		if (len < 0)
			throw new Error();
		int dif = len - num.length;
		if (dif == 0)
			return;
		byte[] n = new byte[len];
		if (dif < 0)
			System.arraycopy(num, -dif, n, 0, len);
		else
			System.arraycopy(num, 0, n, dif, num.length);
		num = n;
	}

	/** Сокращение старших нулевых байтов. */
	void _update() {
		int len = numSizeByte(num);
		if (len != num.length)
			_capacity(len);
	}

	// =========================================================================
	public LongNatural() {
		setZero();
	}

	public LongNatural(long v) {
		set(v);
	}

	public LongNatural(byte[] num) {
		this.num = Arrays.copyOf(num, num.length);
		_update();
	}

	/** Задать нулевое значение. */
	public void setZero() {
		num = new byte[0];
	}

	/**
	 * Задать примитивное значение.
	 * 
	 * @param v
	 */
	public void set(long v) {
		ByteBuffer b = ByteBuffer.allocate(Long.BYTES);
		b.putLong(v);
		num = b.array();
		_update();
	}

	// =========================================================================
	@Override
	public boolean equals(Object o) {
		if (this == o)
			return true;
		if (o == null)
			return false;
		if (getClass() != o.getClass())
			return false;
		LongNatural n = (LongNatural) o;
		if (!Arrays.equals(num, n.num))
			return false;
		return true;
	}

	// =========================================================================
	public void copy(LongNatural b) {
		num = Arrays.copyOf(b.num, b.num.length);
	}

	public boolean isZero() {
		return num.length == 0;
	}

	public int sizeByte() {
		return num.length;
	}

	public int sizeBit() {
		return numBitHighest(num);
	}

	/**
	 * Сложение.
	 * 
	 * @param b Второе слагаемое.
	 */
	public void addNatural(LongNatural b) {
		_capacity(Math.max(num.length, b.num.length) + 1);
		numAdd(num, b.num);
		_update();
	}

	/**
	 * Умножение на степень 2 (сдвиг).
	 * 
	 * @param p Степень 2.
	 */
	public void shift(int p) {
		if (p == 0) // Сдвиг нулевой ?
			return;
		int numbits = numBitHighest(num) + 1; // количество значащих битов до операции
		if (numbits == 0) // Число == "0" ?
			return;
		//
		if (p < 0) { // сдвиг вправо
			p = -p;
			numShr(num, p);
		} else { // сдвиг влево
			int len = (numbits + p + Byte.SIZE - 1) / Byte.SIZE;
			if (len != num.length)
				_capacity(len);
			numShl(num, p);
		}
		_update();
	}

	/**
	 * Умножение.
	 * 
	 * @param b сомножитель.
	 */
	public void mulNatural(LongNatural b) {
		if (isZero())
			return;
		if (b.isZero()) {
			setZero();
			return;
		}
		num = numMul(num, b.num);
		_update();
	}

	public static String toHexString(byte[] a, boolean removeLeadingZeroes) {
		if (a.length == 0)
			return "0";
		//
		StringBuilder sb = new StringBuilder(a.length * 2);
		for (int i = 0; i < a.length; i++)
			sb.append(String.format("%02x", a[i]));
		//
		if (!removeLeadingZeroes)
			return sb.toString();
		for (int p = 0; p < sb.length(); p++)
			if (sb.charAt(p) != '0')
				return sb.substring(p);
		return "0";
	}

	// =========================================================================
	/**
	 * Преобразование в строку.
	 * 
	 * @return Строка результата.
	 */
	public String toString(int radix) {
		if (radix == 16)
			return toHexString(num, true);
		//
		throw new Error("Argument isn't allowed");
	}

}
