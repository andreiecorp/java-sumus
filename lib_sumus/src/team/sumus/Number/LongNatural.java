package team.sumus.Number;

import java.util.Arrays;

import team.sumus.Convert;

public class LongNatural {
	public static boolean debug = false;
	// =========================================================================
	// вспомогательные методы

	/**
	 * Получение количества значащих байтов числа.
	 * 
	 * @param num число
	 * @return Количество значащих байтов числа.
	 */
	public static int _byte_length(byte[] num) {
		for (int i = num.length - 1; i >= 0; i--)
			if (num[i] != 0)
				return i + 1;
		return 0;
	}

	/**
	 * Найти старший ненулевой бит. Если все биты нулевые, результат -1.
	 * 
	 * @param num число
	 * @return Индекс/степень старшего ненулевого бита.
	 */
	public static int _bit_highest(byte[] num) {
		for (int i = num.length - 1; i >= 0; i--) {
			byte b = num[i];
			if (b == 0)
				continue;
			int j = 7;
			while ((b & 0x80) == 0) {
				b <<= 1;
				j--;
			}
			return i * 8 + j;
		}
		return -1;
	}

	/**
	 * Найти младший ненулевой бит. Есил все биты нулевые, результат -1.
	 * 
	 * @param num число
	 * @return Индекс младшего ненулевого бита.
	 */
	public static int _bit_lowest(byte[] num) {
		for (int i = 0; i < num.length; i++) {
			byte b = num[i];
			if (b == 0)
				continue;
			int j = 0;
			while ((b & 0x01) == 0) {
				b >>= 1;
				j++;
			}
			return i * 8 + j;
		}
		return -1;
	}

	/**
	 * Бит-инверсия числа.
	 * 
	 * @param num число
	 */
	static void _inverse(byte[] num) {
		for (int i = 0; i < num.length; i++) {
			num[i] = (byte) ~num[i];
		}
	}

	/**
	 * Прибавление (беззнаковой) константы. Переполнение игнорируется.
	 * 
	 * @param num число
	 * @param n   Прибавляемая константа.
	 * @return перенос
	 */
	static int _increment(byte[] num, byte n) {
		int x = n & 0xFF;
		for (int i = 0; i < num.length; i++) {
			x += num[i] & 0xFF;
			num[i] = (byte) (x & 0xFF);
			x = (x >> Byte.SIZE) & 1;
		}
		return x;
	}

	/**
	 * Дополнение числа. Представляет разность нуля и этого числа.
	 * 
	 * @param num число
	 */
	static void _complement(byte[] num) {
		_inverse(num);
		_increment(num, (byte) 1);
	}

	/**
	 * Перестановка байтов числа: первый-последний, второй-предпоследний, ...
	 * 
	 * @param num число
	 */
	public static void reverseBytes(byte[] num) {
		int cnt = num.length / 2;
		if (cnt <= 0)
			return;
		int i0 = 0;
		int i1 = num.length - 1;
		for (int i = cnt; i > 0; i--) {
			byte b0 = num[i0];
			byte b1 = num[i1];
			num[i0++] = b1;
			num[i1--] = b0;
		}
	}

	/**
	 * Сложение двух чисел.
	 * 
	 * @param anum первое слагаемое, результат
	 * @param bnum второе слагаемое
	 * @return перенос
	 */
	static int _add(byte[] anum, byte[] bnum) {
		int lena = anum.length;
		int lenb = bnum.length;
		int z = 0;
		for (int i = 0; i < lena; i++) {
			int x = anum[i] & 0xFF;
			int y = i < lenb ? bnum[i] & 0xFF : 0;
			z += x + y;
			anum[i] = (byte) (z & 0xFF);
			z = (z >> Byte.SIZE) & 1;
		}
		return z;
	}

	/**
	 * Сдвиг влево/умножить на степень 2.
	 * 
	 * @param num число.
	 * @param pwr количество битов сдвига, должно быть положительным.
	 */
	static void _shl(byte[] num, int pwr) {
		if (pwr < 0)
			throw new Error();
		if (pwr == 0)
			return;

		int p8 = pwr / Byte.SIZE; // размер байтового сдвига
		int siz = num.length - p8;
		if (p8 > 0) { // по-байтовый сдвиг = [x8] битов
			if (siz <= 0) { // сдвиг превышает размер
				Arrays.fill(num, (byte) 0);
				return;
			}
			System.arraycopy(num, 0, num, p8, siz);
			Arrays.fill(num, 0, p8, (byte) 0);
		}
		int p0 = pwr % Byte.SIZE;
		if (p0 > 0) { // по-битовый сдвиг = [0..7] битов
			siz++;
			int pp = Byte.SIZE - p0;
			int i = 0;
			int x = 0;
			while (i < siz) {
				x |= (num[i] & 0xFF) << Byte.SIZE; // взять старший байт
				num[i++] = (byte) ((x >> pp) & 0xFF);
				x >>= 8;
			}
		}
	}

	/**
	 * Сдвиг вправо/поделить на степень 2.
	 * 
	 * @param num число.
	 * @param pwr количество битов сдвига, должно быть положительным.
	 */
	static void _shr(byte[] num, int pwr) {
		if (pwr < 0)
			throw new Error();
		if (pwr == 0)
			return;

		int p8 = pwr / Byte.SIZE; // размер байтового сдвига
		int siz = num.length - p8;
		if (p8 > 0) { // по-байтовый сдвиг = [x8] битов
			if (siz <= 0) { // сдвиг превышает размер
				Arrays.fill(num, (byte) 0);
				return;
			}
			System.arraycopy(num, p8, num, 0, siz);
			Arrays.fill(num, siz, num.length, (byte) 0);
		}
		int p0 = pwr % Byte.SIZE;
		if (p0 > 0) { // по-битовый сдвиг = [0..7] битов
			int i = 0;
			int j = 0;
			int x = (num[i++] & 0xFF);
			while (i < siz) {
				x |= (num[i++] & 0xFF) << Byte.SIZE; // взять старший байт
				num[j++] = (byte) ((x >> p0) & 0xFF);
				x >>= 8;
			}
			num[j++] = (byte) ((x >> p0) & 0xFF);
		}
	}

	// =========================================================================
	public byte[] num;

	// =========================================================================
	public LongNatural() {
		num = new byte[0];
	}

	public LongNatural(byte[] num) {
		this.num = Arrays.copyOf(num, num.length);
		update();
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

	public boolean zero() {
		return num.length == 0;
	}

	/** Сокращение старших нулевых байтов. */
	public void update() {
		int len = _byte_length(num);
		if (len == num.length)
			return;
		num = Arrays.copyOf(num, len);
	}

	/**
	 * Задать значение числа из примитива <b>long</b>
	 * 
	 * @param v значение.
	 */
	public void set(long v) {
		num = new byte[Long.BYTES];
		for (int i = 0; i < num.length; i++)
			num[i] = (byte) (v & 0xFF);
		update();
	}

	/**
	 * Сложение.
	 * 
	 * @param b Второе слагаемое.
	 */
	public void add_natural(LongNatural b) {
		int lena = this.num.length;
		int lenb = b.num.length;
		if (lena < lenb)
			num = Arrays.copyOf(num, lena = lenb);
		int z = _add(this.num, b.num);
		if (z != 0) {
			num = Arrays.copyOf(num, lena + 1);
			num[lena] = (byte) (z & 0xFF); // = 1
		}
	}

	/**
	 * Умножение на степень 2 (сдвиг).
	 * 
	 * @param pwr Степень 2.
	 */
	public void shift(int pwr) {
		if (pwr == 0) // Сдвиг нулевой ?
			return;
		int numbits = _bit_highest(num)+1; // количество значащих битов до операции
		if (numbits == 0) // Число == "0" ?
			return;
		//
		if (pwr < 0) { // сдвиг вправо
			pwr = -pwr;
			_shr(num, pwr);
		} else { // сдвиг влево
			int len = (numbits + pwr + Byte.SIZE - 1) / Byte.SIZE;
			if (len != num.length)
				num = Arrays.copyOf(num, len);
			_shl(num, pwr);
		}
		update();
	}

	// =========================================================================
	/**
	 * Преобразование в строку.
	 * 
	 * @return Строка результата.
	 */
	public String toString(int radix) {
		if (radix == 16)
			return Convert.bytes_to_string16(num, false);
		//
		throw new Error("Argument isn't allowed");
	}

}
