package team.sumus.Number;

import java.nio.ByteBuffer;
import java.util.Arrays;

public class LongNatural {
	// =========================================================================
	byte[] num = new byte[0];

	// =========================================================================
	// вспомогательные методы

	/**
	 * Преобразование размера в битах в достаточный размер в байтах.
	 * 
	 * @param bits размер в битах
	 * @return размер в байтах.
	 */
	static int _bits2bytes(int bits) {
		return (bits + Byte.SIZE - 1) / Byte.SIZE;
	}

	// =========================================================================
	// скрытые внутренние методы

	void _capacity(int len) {
		if (len < 0)
			throw new Error();
		if (len == 0) {
			signum(0);
			return;
		}
		int dif = len - num.length;
		if (dif == 0)
			return;
		byte[] n = num;
		num = new byte[len];
		if (dif > 0) {
			System.arraycopy(n, 0, num, dif, n.length);
		} else {
			System.arraycopy(n, -dif, num, 0, len);
		}
	}

	/** Перестановка байтов числа: первый-последний, второй-предпоследний, ... */
	void _reverseBytes() {
		int cnt = num.length / 2;
		if (cnt <= 0)
			return;
		int i0 = 0;
		int i1 = num.length - 1;
		for (int i = cnt; i > 0; i--) {
			byte a0 = num[i0];
			byte a1 = num[i1];
			num[i0++] = a1;
			num[i1--] = a0;
		}
	}

	/**
	 * Получение индекса старшего значащего байта. Если все байты нулевые, результат
	 * равен длине массива.
	 * 
	 * @return Индекс старшего значащего байта.
	 */
	int _byteHighest() {
		int i = 0;
		for (; i < num.length; i++)
			if (num[i] != 0)
				break;
		return i;
	}

	/**
	 * Найти старший ненулевой бит. Если все биты нулевые, результат -1.
	 * 
	 * @return Индекс старшего ненулевого бита.
	 */
	int _bitHighest() {
		for (int i = 0; i < num.length; i++) {
			byte b = num[i];
			if (b == 0)
				continue;
			int p = (num.length - i) * Byte.SIZE - 1;
			while ((b & 0x80) == 0) {
				b <<= 1;
				p--;
			}
			return p;
		}
		return -1;
	}

	/**
	 * Найти младший ненулевой бит. Если все биты нулевые, результат -1.
	 * 
	 * @return Индекс младшего ненулевого бита.
	 */
	int _bitLowest() {
		for (int i = num.length - 1; i >= 0; i--) {
			byte b = num[i];
			if (b == 0)
				continue;
			int p = (num.length - 1 - i) * Byte.SIZE;
			while ((b & 0x01) == 0) {
				b >>= 1;
				p++;
			}
			return p;
		}
		return -1;
	}

	/** Сокращение старших нулевых байтов. */
	void _update() {
		_capacity(num.length - _byteHighest());
	}

	// =========================================================================
	// Внутренние арифметические методы

	/**
	 * Прибавление (беззнаковой) константы. Переполнение игнорируется.
	 * 
	 * @param n Прибавляемая константа.
	 */
	void _increment(int n) {
		for (int i = num.length - 1; i >= 0; i--) {
			n += num[i] & 0xFF;
			num[i] = (byte) (n & 0xFF);
			n = (n >> Byte.SIZE) & Integer.MAX_VALUE;
		}
	}

	/** Бит-инверсия числа. */
	void _inverse() {
		for (int i = 0; i < num.length; i++) {
			num[i] = (byte) ~num[i];
		}
	}

	/** Дополнение числа. Представляет разность нуля и этого числа. */
	void _complement() {
		_inverse();
		_increment(1);
	}

	/**
	 * Сдвиг влево/умножить на степень 2.
	 * 
	 * @param p количество битов сдвига, должно быть положительным.
	 */
	void _shl(int p) {
		if (p < 0)
			throw new Error();
		if (p == 0)
			return;
		int p8 = p / Byte.SIZE; // размер байтового сдвига
		int siz = num.length - p8;
		if (p8 > 0) { // по-байтовый сдвиг = [x8] битов
			if (siz <= 0) { // сдвиг превышает размер
				Arrays.fill(num, (byte) 0);
				return;
			}
			System.arraycopy(num, p8, num, 0, siz);
			Arrays.fill(num, siz, num.length, (byte) 0);
		}
		int p0 = p % Byte.SIZE;
		if (p0 > 0) { // по-битовый сдвиг = [0..7] битов
			int x = 0;
			for (int i = siz - 1; i >= 0; i--) {
				x |= (num[i] & 0xFF) << p0;
				num[i] = (byte) (x & 0xFF);
				x >>= Byte.SIZE;
			}
		}
	}

	/**
	 * Сдвиг вправо/поделить на степень 2.
	 * 
	 * @param p количество битов сдвига, должно быть положительным.
	 */
	void _shr(int p) {
		if (p < 0)
			throw new Error();
		if (p == 0)
			return;
		int p8 = p / Byte.SIZE; // размер байтового сдвига
		int siz = num.length - p8;
		if (p8 > 0) { // по-байтовый сдвиг = [x8] битов
			if (siz <= 0) { // сдвиг превышает размер
				Arrays.fill(num, (byte) 0);
				return;
			}
			System.arraycopy(num, 0, num, p8, siz);
			Arrays.fill(num, 0, p8, (byte) 0);
		}
		int p0 = p % Byte.SIZE;
		if (p0 > 0) { // по-битовый сдвиг = [0..7] битов
			int pm = Byte.SIZE - p0;
			int x = 0;
			for (int i = p8; i < num.length; i++) {
				x |= (num[i] & 0xFF) << pm;
				num[i] = (byte) ((x >> Byte.SIZE) & 0xFF);
				x <<= Byte.SIZE;
			}
		}
	}

	/**
	 * Сложение двух чисел. Если второе слагаемое больше по размеру, то его старшие
	 * байты в сложении не участвуют. Перенос не вычисляется.
	 * 
	 * @param b второе слагаемое
	 * @param z входящий перенос
	 * @return 0, 1 исходящий перенос
	 */
	int _add(LongNatural b, int z) {
		byte[] nmb = b.num;
		for (int i = num.length - 1, j = nmb.length - 1; i >= 0; i--) {
			z += (num[i] & 0xFF) + (j < 0 ? 0 : nmb[j--] & 0xFF);
			num[i] = (byte) (z & 0xFF);
			z = z >> Byte.SIZE;
		}
		return z;
	}

	/**
	 * Вычитание двух чисел. Если вычитаемо больше по размеру, то его старшие байты
	 * в сложении не участвуют.
	 * 
	 * @param b вычитаемое
	 * @param z входящий заём
	 * @return 0, -1 исходящий заём
	 */
	int _sub(LongNatural b, int z) {
		byte[] nmb = b.num;
		for (int i = num.length - 1, j = nmb.length - 1; i >= 0; i--) {
			z += (num[i] & 0xFF) - (j < 0 ? 0 : nmb[j--] & 0xFF);
			num[i] = (byte) (z & 0xFF);
			z = z >> Byte.SIZE;
		}
		return z;
	}

	/**
	 * Умножение двух чисел.
	 * 
	 * @param b первый множитель
	 * @param c второй множитель
	 */
	void _mul(LongNatural b, LongNatural c) {
		byte[] nmb = b.num;
		byte[] nmc = c.num;
		num = new byte[nmb.length + nmc.length];
		//
		int l = num.length - 1;
		for (int i = nmb.length - 1; i >= 0; i--) {
			int k = l--;
			byte bb = nmb[i];
			int x = 0;
			for (int j = nmc.length - 1; j >= 0; j--) {
				x += (bb & 0xFF) * (nmc[j] & 0xFF);
				x += (num[k] & 0xFF);
				num[k--] = (byte) (x & 0xFF);
				x >>= Byte.SIZE;
			}
			while (x != 0) {
				x += (byte) (num[k] & 0xFF);
				num[k--] = (byte) (x & 0xFF);
				x >>= Byte.SIZE;
			}
		}
	}

	protected void _set16(String s) {
		int len = s.length();
		byte[] num = new byte[len / 2];
		for (int i = 0, j = 0; i < num.length; i++) {
			num[i] = (byte) (Character.digit(s.charAt(j++), 16) << 4);
			num[i] |= (byte) (Character.digit(s.charAt(j++), 16));
		}
	}

	protected void _set10(String s) {
		signum(0);
		//
		LongNatural m = new LongNatural();
		m.set(10);
		LongNatural b = new LongNatural();
		for (int j = 0; j < s.length(); j++) {
			if (j > 0)
				mul(m);
			b.set(Character.digit(s.charAt(j), 16));
			add(b);
		}
	}

	protected String _getString16(boolean removeLeadingZeroes) {
		if (num.length == 0)
			return "0";
		//
		StringBuilder sb = new StringBuilder(num.length * 2);
		for (int i = 0; i < num.length; i++)
			sb.append(String.format("%02x", num[i]));
		//
		if (!removeLeadingZeroes)
			return sb.toString();
		for (int p = 0; p < sb.length(); p++)
			if (sb.charAt(p) != '0')
				return sb.substring(p);
		return "0";
	}

	protected String _getString10() {
		LongNatural n = new LongNatural();
		n.set(num);
		if (n.signum() == 0)
			return "0";
		//
		StringBuilder sb = new StringBuilder(num.length * 2);
		while (n.signum() != 0) {
			LongNatural r = n.div((byte) 10, false);
			sb.insert(0, String.format("%d", r.num[0]));
		}
		//
		return sb.toString();
	}

	// =========================================================================
	public LongNatural() {
		signum(0);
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

	public void copy(Object o) {
		signum(0);
		if (o instanceof LongNatural) {
			LongNatural b = (LongNatural) o;
			set(b.num);
		}
	}

	// =========================================================================

	/**
	 * Получение знака числа.
	 * 
	 * @return 0, 1 если значение этого числа ноль или положительное.
	 */
	public int signum() {
		return (num.length == 0) ? 0 : 1;
	}

	public void signum(int sign) {
		if (sign == 0)
			num = new byte[0];
	}

	/**
	 * Задать примитивное значение.
	 * 
	 * @param v
	 */
	public void set(int v) {
		signum(0);
		if (v == 0)
			return;
		num = ByteBuffer.allocate(Integer.BYTES).putInt(v).array();
		_update();
	}

	public void set(byte[] num) {
		signum(0);
		this.num = Arrays.copyOf(num, num.length);
		_update();
	}

	/**
	 * Преобразование из строки.
	 * 
	 * @param s     Строка для преобразования.
	 * @param radix 10, 16 показатель системы счисления.
	 */
	public void set(String s, int radix) {
		switch (radix) {
		case 10:
			_set10(s);
			break;
		case 16:
			_set16(s);
			break;
		default:
			throw new Error("Argument isn't allowed");
		}
		_update();
	}

	/**
	 * Преобразование в строку.
	 * 
	 * @param radix 10, 16 показатель системы счисления.
	 * @return Строка результата.
	 */
	public String getString(int radix) {
		switch (radix) {
		case 10:
			return _getString10();
		case 16:
			return _getString16(true);
		default:
			throw new Error("Argument isn't allowed");
		}
	}

	/**
	 * Сравнение.
	 * 
	 * @param b второе число
	 * @return -1, 0, 1 если первое число меньше, равно или больше.
	 */
	public int compare(LongNatural b) {
		int d = _bitHighest() - b._bitHighest();
		if (d != 0)
			return d > 0 ? 1 : -1;
		for (int i = 0; i < num.length; i++) {
			d = (num[i] & 0xFF) - (b.num[i] & 0xFF);
			if (d != 0)
				return d > 0 ? 1 : -1;
		}
		return 0;
	}

	/**
	 * Умножение на степень 2 (сдвиг).
	 * 
	 * @param p Степень 2.
	 */
	public void shift(int p) {
		if (p == 0) // Сдвиг нулевой ?
			return;
		int numbits = _bitHighest() + 1; // количество значащих битов до операции
		if (numbits == 0) // Число == "0" ?
			return;
		//
		if (p < 0) { // сдвиг вправо
			_shr(-p);
		} else { // сдвиг влево
			int len = _bits2bytes(numbits + p);
			if (len != num.length)
				_capacity(len);
			_shl(p);
		}
		_update();
	}

	/**
	 * Сложение.
	 * 
	 * @param b Второе слагаемое.
	 */
	public void add(LongNatural b) {
		// Возможен перенос 1 бит, количество бит на 1 больше индекса старшего бита
		_capacity(_bits2bytes(Math.max(_bitHighest(), b._bitHighest()) + 2));
		_add(b, 0);
		_update();
	}

	/**
	 * Вычитание. Результатом будет модуль разности.
	 * 
	 * @param b вычитаемое.
	 * @return -1, 0, 1 знак разности
	 */
	public int subNatural(LongNatural b) {
		_capacity(Math.max(num.length, b.num.length));
		int sign = _sub(b, 0);
		if (sign < 0)
			_complement();
		_update();
		if (sign >= 0)
			sign = signum();
		return sign;
	}

	/**
	 * Умножение.
	 * 
	 * @param b сомножитель.
	 */
	public void mul(LongNatural b) {
		if (signum() == 0)
			return;
		if (b.signum() == 0)
			signum(0);
		else {
			_mul(this, b);
			_update();
		}
	}

	/**
	 * Деление на число (беззнаковый байт) с получением неполного частного и
	 * остатка.
	 * 
	 * @param b     Делитель.
	 * @param round Признак необходимости округления. Остаток при этом не меняется.
	 * @return Остаток деления.
	 */
	public LongNatural div(byte v, boolean round) {
		if (v == 0)
			throw new Error(); // Деление на 0
		//
		if (signum() == 0) // 0 при делении даёт 0/0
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
			_increment(1);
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
	public LongNatural div(LongNatural b, boolean round) {
		if (b.signum() == 0)
			throw new Error(); // Деление на 0
		//
		if (signum() == 0) // 0 при делении даёт 0/0
			return new LongNatural();
		//
		int nbit = _bitHighest() - b._bitHighest() + 1;
		if (nbit <= 0) {
			LongNatural res = new LongNatural();
			res.copy(this);
			set(0);
			return res;
		}

		LongNatural res = new LongNatural();
		res.copy(this);

		LongNatural div = new LongNatural();
		div.copy(b);
		div.shift(nbit - 1);

		num = new byte[_bits2bytes(nbit)];
		for (; nbit > 0; nbit--) {
			_shl(1);
			int cmp = res.compare(div);
			if (cmp >= 0) {
				res.subNatural(div);
				_increment(1);
			}
			if (nbit > 0)
				div.shift(-1);
		}

		if (round) {
			LongNatural res2 = new LongNatural();
			res2.copy(res);
			res2.shift(1);
			int sign = res.compare(div);
			if (sign >= 0)
				_increment(1);
		}

		_update();
		return res;
	}

	/**
	 * Возведение в неотрицательную степень.
	 * 
	 * @param p Степень.
	 */
	public void power(int p) {
		if (p < 0)
			throw new Error();
		if (p <= 1) {
			if (p == 0)
				set(1);
		} else {
			LongNatural b = new LongNatural();
			b.copy(this);
			for (int i = 1; i < p; i++)
				mul(b);
		}
	}

}
