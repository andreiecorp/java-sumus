package team.sumus.Number;

import java.nio.ByteBuffer;
import java.util.Arrays;

public class LongNatural {
	// =========================================================================
	// вспомогательные методы

	/**
	 * Преобразование размера в битах в достаточный размер в байтах.
	 * 
	 * @param bits размер в битах
	 * @return размер в байтах.
	 */
	static int bits2bytes(int bits) {
		return (bits + Byte.SIZE - 1) / Byte.SIZE;
	}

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
	 * Получение количества значащих битов числа.
	 * 
	 * @param a число
	 * @return Количество значащих байтов числа.
	 */
	public static int numSizeBit(byte[] a) {
		return numBitHighest(a) + 1;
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
	 * Сравнение двух чисел.
	 * 
	 * @param a первое число
	 * @param b второе число
	 * @return -1, 0, 1 если первое число меньше, равно или больше.
	 */
	public static int numCompare(byte[] a, byte[] b) {
		int d = numBitHighest(a) - numBitHighest(b);
		if (d != 0)
			return d > 0 ? 1 : -1;
		for (int i = 0; i < a.length; i++) {
			d = (a[i] & 0xFF) - (b[i] & 0xFF);
			if (d != 0)
				return d > 0 ? 1 : -1;
		}
		return 0;
	}

	/**
	 * Сложение двух чисел. Если второе слагаемое больше по размеру, то его старшие
	 * байты в сложении не участвуют. Перенос не вычисляется.
	 * 
	 * @param a первое слагаемое, результат
	 * @param b второе слагаемое
	 */
	public static void numAdd(byte[] a, byte[] b) {
		int z = 0;
		for (int i = a.length - 1, j = b.length - 1; i >= 0; i--) {
			z += (a[i] & 0xFF) + (j < 0 ? 0 : b[j--] & 0xFF);
			a[i] = (byte) (z & 0xFF);
			z = z >> Byte.SIZE;
		}
	}

	/**
	 * Вычитание двух чисел. Если вычитаемо больше по размеру, то его старшие байты
	 * в сложении не участвуют. Заём не вычисляется.
	 * 
	 * @param a уменьшаемое, результат
	 * @param b вычитаемое
	 */
	public static void numSub(byte[] a, byte[] b) {
		int z = 0;
		for (int i = a.length - 1, j = b.length - 1; i >= 0; i--) {
			z += (a[i] & 0xFF) - (j < 0 ? 0 : b[j--] & 0xFF);
			a[i] = (byte) (z & 0xFF);
			z = z >> Byte.SIZE;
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
		for (int i = a.length - 1; i >= 0; i--) {
			int k = l--;
			byte ba = a[i];
			int x = 0;
			for (int j = b.length - 1; j >= 0; j--) {
				x += (ba & 0xFF) * (b[j] & 0xFF);
				x += (c[k] & 0xFF);
				c[k--] = (byte) (x & 0xFF);
				x >>= Byte.SIZE;
			}
			while (x != 0) {
				x += (byte) (c[k] & 0xFF);
				c[k--] = (byte) (x & 0xFF);
				x >>= Byte.SIZE;
			}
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

	public static String toDecimalString(byte[] a) {
		LongNatural n = new LongNatural(a);
		if (n.isZero())
			return "0";
		//
		StringBuilder sb = new StringBuilder(a.length * 2);
		while (!n.isZero()) {
			LongNatural r = n.divNatural((byte) 0, false);
			sb.insert(0, String.format("%d", r.num[0]));
		}
		//
		return sb.toString();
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
		set(0);
	}

	public LongNatural(int v) {
		set(v);
	}

	public LongNatural(byte[] num) {
		this.num = Arrays.copyOf(num, num.length);
		_update();
	}

	/**
	 * Задать примитивное значение.
	 * 
	 * @param v
	 */
	public void set(int v) {
		if (v == 0) {
			num = new byte[0];
			return;
		}
		num = ByteBuffer.allocate(Integer.BYTES).putLong(v).array();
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
	public LongNatural copyNatural(LongNatural b) {
		num = Arrays.copyOf(b.num, b.num.length);
		return this;
	}

	public boolean isZero() {
		return num.length == 0;
	}

	public int sizeByte() {
		return num.length;
	}

	public int sizeBit() {
		return numSizeBit(num);
	}

	public int compareNatural(LongNatural b) {
		return numCompare(num, b.num);
	}

	/**
	 * Сложение.
	 * 
	 * @param b Второе слагаемое.
	 */
	public LongNatural addNatural(LongNatural b) {
		_capacity(bits2bytes(Math.max(sizeBit(), b.sizeBit()) + 1));
		numAdd(num, b.num);
		_update();
		return this;
	}

	/**
	 * Вычитание. Результатом будет модуль разности.
	 * 
	 * @param b вычитаемое.
	 * @return -1, 0, 1 знак разности
	 */
	public int subNatural(LongNatural b) {
		int sign = numCompare(num, b.num);
		if (sign >= 0) {
			numSub(num, b.num);
		} else {
			byte[] b_num = Arrays.copyOf(b.num, b.num.length);
			numSub(b_num, num);
			num = b_num;
		}
		_update();
		return sign;
	}

	/**
	 * Умножение на степень 2 (сдвиг).
	 * 
	 * @param p Степень 2.
	 */
	public LongNatural shiftNatural(int p) {
		if (p == 0) // Сдвиг нулевой ?
			return this;
		int numbits = sizeBit(); // количество значащих битов до операции
		if (numbits == 0) // Число == "0" ?
			return this;
		//
		if (p < 0) { // сдвиг вправо
			p = -p;
			numShr(num, p);
		} else { // сдвиг влево
			int len = bits2bytes(numbits + p);
			if (len != num.length)
				_capacity(len);
			numShl(num, p);
		}
		_update();
		return this;
	}

	/**
	 * Возведение в неотрицательную степень.
	 * 
	 * @param p Степень.
	 */
	public LongNatural powNatural(int p) {
		if (p < 0)
			throw new Error();
		if (p <= 1) {
			if (p == 0)
				set(1);
		} else {
			LongNatural b = new LongNatural();
			b.copyNatural(this);
			for (int i = 1; i < p; i++)
				mulNatural(b);
		}
		return this;
	}

	/**
	 * Умножение.
	 * 
	 * @param b сомножитель.
	 */
	public LongNatural mulNatural(LongNatural b) {
		if (isZero())
			return this;
		if (b.isZero())
			set(0);
		else {
			num = numMul(num, b.num);
			_update();
		}
		return this;
	}

	/**
	 * Деление на число (беззнаковый байт) с получением неполного частного и
	 * остатка.
	 * 
	 * @param b     Делитель.
	 * @param round Признак необходимости округления. Остаток при этом не меняется.
	 * @return Остаток деления.
	 */
	public LongNatural divNatural(byte v, boolean round) {
		if (v == 0)
			throw new Error(); // Деление на 0
		//
		if (isZero()) // 0 при делении даёт 0/0
			return new LongNatural();
		//
		int x = 0;
		int y = (v & 0xFF);
		for (int i = 0; i < num.length; i++) {
			x = (x << 8);
			x = x | (num[i] & 0xFF);
			num[i] = (byte) (x / y);
			x = x % y;
		}
		if (round && (x >= (y / 2)))
			numIncrement(num, 1);
		_update();
		//
		LongNatural r = new LongNatural(); // остаток
		r.set(x);
		return r;
	}

	/**
	 * Деление на число с получением неполного частного и остатка.
	 * 
	 * @param b     Делитель.
	 * @param round Признак необходимости округления. Остаток при этом не меняется.
	 * @return Остаток деления.
	 */
	public LongNatural divNatural(LongNatural b, boolean round) {
		if (b.isZero())
			throw new Error(); // Деление на 0
		//
		if (isZero()) // 0 при делении даёт 0/0
			return new LongNatural();
		//
		int nbit = numBitHighest(num) - numBitHighest(b.num) + 1;
		if (nbit <= 0) {
			LongNatural res = new LongNatural();
			res.copyNatural(this);
			set(0);
			return res;
		}

		LongNatural res = new LongNatural();
		res.copyNatural(this);

		LongNatural div = new LongNatural();
		div.copyNatural(b);
		div.shiftNatural(nbit - 1);

		num = new byte[bits2bytes(nbit)];
		for (; nbit > 0; nbit--) {
			numShl(num, 1);
			int cmp = res.compareNatural(div);
			if (cmp >= 0) {
				res.subNatural(div);
				numIncrement(num, 1);
			}
			if (nbit > 0)
				div.shiftNatural(-1);
		}

		if (round) {
			LongNatural res2 = new LongNatural();
			res2.copyNatural(res);
			res2.shiftNatural(1);
			int sign = res.compareNatural(div);
			if (sign >= 0)
				numIncrement(num, 1);
		}

		_update();

		return res;
	}

	/**
	 * Преобразование в строку.
	 * 
	 * @return Строка результата.
	 */
	public String toString(int radix) {
		if (radix == 16)
			return toHexString(num, true);
		if (radix == 10)
			return toDecimalString(num);
		//
		throw new Error("Argument isn't allowed");
	}

}
