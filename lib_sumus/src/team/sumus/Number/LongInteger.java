package team.sumus.Number;

import java.math.BigInteger;
import java.nio.ByteBuffer;
import java.util.Arrays;

public class LongInteger {
	/**
	 * Основание системы счисления представления числа. Важно для текстового
	 * представления и рациональных чисел.
	 */
	public static final byte radix = 10;

	/** признак отрицательного числа */
	boolean neg;

	/**
	 * Массив хранения числа BigEndian. После выполнения внутренних операций не
	 * должно быть нулевых байтов "слева". Ноль представлен значением "null"
	 */
	byte[] num;

	// =========================================================================
	public LongInteger() {
	}

	// =========================================================================
	// Создание по образцу

	/**
	 * Создание копии
	 * 
	 * @return новый экземпляр копии
	 */
	public final LongInteger create_integer() {
		LongInteger b = new LongInteger();
		b.set_integer(this);
		return b;
	}

	/**
	 * Создание экземпляра по текстовому значению
	 * 
	 * @return новый экземпляр
	 */
	public static final LongInteger create_integer(String txt) {
		LongInteger b = new LongInteger();
		b.set_integer(txt);
		return b;
	}

	// =========================================================================

	final int _size() {
		return (num == null) ? 0 : num.length;
	}

	/** Сокращение старших нулевых байтов. */
	final void _update() {
		num = _size_zero_trim(num);
		if (num == null)
			neg = false;
	}

	// =========================================================================
	// Задать значение.

	/**
	 * Задать примитивное значение.
	 * 
	 * @param v новое целое значение числа.
	 */
	public final void set_integer(int v) {
		if (neg = v < 0)
			v = -v;
		num = ByteBuffer.allocate(Integer.BYTES).putInt(v).array();
		_update();
	}

	/**
	 * Задать значение из строки.
	 * 
	 * @param txt строка
	 */
	public final void set_integer(String txt) {
		set_integer(0);
		boolean neg = txt.indexOf('-') == 0;
		if (neg)
			txt = txt.substring(1);
		//
		LongInteger dig = new LongInteger();
		LongInteger rdx = new LongInteger();
		rdx.set_integer(radix);
		for (int j = 0; j < txt.length(); j++) {
			if (j > 0)
				_mul_integer(rdx);
			dig.set_integer(Character.digit(txt.charAt(j), 16));
			_add_integer(dig);
		}
		//
		signum(neg ? -1 : 1);
	}

	/**
	 * Задать значение из объекта.
	 * 
	 * @param b источник содержимого
	 */
	public final void set_integer(LongInteger b) {
		num = (b.num == null) ? null : Arrays.copyOf(b.num, b.num.length);
		neg = b.neg;
	}

	// =========================================================================
	// Задать / получить значение числа

	/**
	 * Получение знака числа.
	 * 
	 * @return -1, 0, 1 если значение этого числа отрицательное, ноль или
	 *         положительное.
	 */
	public int signum() {
		return (num == null) ? 0 : (neg ? -1 : 1);
	}

	/**
	 * Задание знака числа. Если знак==0, то это обнуление числа.
	 * 
	 * @param v -1, 0, 1 новый знак числа
	 */
	public void signum(int v) {
		if (v == 0)
			set_integer(0);
		else
			neg = signum() == 0 ? false : v < 0;
	}

	public void negate() {
		if (signum() != 0)
			neg = !neg;
	}

	// =========================================================================
	// Сравнение

	final int _compare_integer(LongInteger b) {
		LongInteger a = create_integer();
		a.sub(b);
		return a.signum();
	}

	/**
	 * Сравнение.
	 * 
	 * @param b второе число
	 * @return -1, 0, 1 если первое число меньше, равно или больше.
	 */
	public int compare(LongInteger b) {
		return _compare_integer(b);
	}

	// =========================================================================
	// Сложение

	/**
	 * Сложение чисел. Если второе слагаемое больше по размеру, то его старшие байты
	 * в сложении не участвуют. Перенос не вычисляется. Если второе слагаемое
	 * нулевое, то фактически нет сложения независимо от переноса.
	 * 
	 * @param b второе слагаемое
	 * @param z входящий перенос
	 * @return 0, 1 исходящий перенос
	 */
	final int _add(LongInteger b, int z) {
		byte[] nmb = b.num;
		for (int i = num.length - 1, j = nmb.length - 1; i >= 0; i--) {
			z += (num[i] & 0xFF) + (j < 0 ? 0 : nmb[j--] & 0xFF);
			num[i] = (byte) (z & 0xFF);
			z = z >> Byte.SIZE;
		}
		return z;
	}

	/**
	 * Сложение динамических целых.
	 * 
	 * @param b второе слагаемое
	 */
	final void _add_integer(LongInteger b) {
		int sgb = b.signum();
		if (sgb == 0) // второе слагаемое == 0
			return;
		//
		int sga = signum();
		if (sga == 0) { // первое слагаемое == 0
			set_integer(b);
			return;
		}
		//
		if (sga == sgb) { // знаки ненулевых слагаемых равны.
			// Возможен перенос 1 бит, количество бит на 1 больше индекса старшего бита
			int siz = _bits2bytes(Math.max(_bitHighest(), b._bitHighest()) + 2);
			num = _size_set(num, siz);
			_add(b, 0);
		} else { // Знаки ненулевых слагаемых разные. Фактически это вычитание.
			num = _size_set(num, Math.max(num.length, b.num.length));
			if (_sub(b, 0) < 0) { // "вычитаемое" оказалось больше
				_complement();
				neg = !neg;
			}
		}
		_update();
	}

	/**
	 * Сложение динамических чисел.
	 * 
	 * @param b второе слагаемое
	 */
	public void add(LongInteger b) {
		_add_integer(b);
	}

	// =========================================================================
	// Вычитание

	/**
	 * Вычитание чисел. Если вычитаемо больше по размеру, то его старшие байты в
	 * сложении не участвуют.
	 * 
	 * @param b вычитаемое
	 * @param z входящий заём
	 * @return 0, -1 исходящий заём
	 */
	final int _sub(LongInteger b, int z) {
		byte[] nmb = b.num;
		for (int i = num.length - 1, j = nmb.length - 1; i >= 0; i--) {
			z += (num[i] & 0xFF) - (j < 0 ? 0 : nmb[j--] & 0xFF);
			num[i] = (byte) (z & 0xFF);
			z = z >> Byte.SIZE;
		}
		return z;
	}

	/**
	 * Вычитание динамических чисел.
	 * 
	 * @param b вычитаемое
	 */
	final void _sub_integer(LongInteger b) {
		negate();
		_add_integer(b);
		negate();
	}

	/**
	 * Вычитание динамических целых.
	 * 
	 * @param b вычитаемое
	 */
	public void sub(LongInteger b) {
		_sub_integer(b);
	}

	// =========================================================================
	// Умножение

	/**
	 * Умножение чисел.
	 * 
	 * @param b первый множитель, результат.
	 * @param c второй множитель
	 */
	final void _mul(LongInteger b, LongInteger c) {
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

	final void _mul_integer(LongInteger b) {
		int sga = signum();
		if (sga == 0)
			return;
		int sgb = b.signum();
		if (sgb == 0)
			signum(0);
		else {
			_mul(this, b);
			_update();
			signum(sga * sgb);
		}
	}

	/**
	 * Умножение.
	 * 
	 * @param b сомножитель.
	 */
	public void mul(LongInteger b) {
		_mul_integer(b);
	}

	// =========================================================================
	// Деление

	final byte _div_integer(byte v, boolean round) {
		if (v == 0)
			throw new Error(); // Деление на 0
		//
		if (signum() == 0) // 0 при делении даёт 0/0
			return 0;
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
		return (byte) x; // остаток
	}

	final LongInteger _div_integer(LongInteger b, boolean round) {
		int sgb = b.signum();
		if (sgb == 0)// Деление на 0
			throw new Error();
		int sga = signum();
		if (sga == 0) // 0 при делении даёт 0
			return new LongInteger();
		//
		int nbit = _bitHighest() - b._bitHighest();
		// при округлении может понадобиться работа с заведомо нулевым результатом, но
		// ненулевым остатком
		if (round)
			nbit++;
		if (nbit < 0) {
			LongInteger res = create_integer();
			set_integer(0);
			return res;
		}
		//
		LongInteger res = create_integer();
		res.signum(1);
		//
		LongInteger div = b.create_integer();
		div.signum(1);
		div.shift(nbit);
		//
		num = new byte[_bits2bytes(nbit + 1)];
		for (; nbit >= 0; nbit--) {
			_shl(1);
			int cmp = res.compare(div);
			if (cmp >= 0) {
				res._sub_integer(div);
				_increment(1);
			}
			if (nbit > 0)
				div.shift(-1);
		}
		//
		if (round) {
			LongInteger res2 = res.create_integer();
			res2.shift(1);
			int sign = res2.compare(div);
			if (sign >= 0)
				_increment(1);
		}
		//
		_update();
		signum(sga * sgb);
		res.signum(sga);
		return res;
	}

	/**
	 * Деление на число (беззнаковый байт) с получением неполного частного и
	 * остатка.
	 * 
	 * @param b     Делитель.
	 * @param round Признак необходимости округления. Остаток при этом не меняется.
	 * @return Остаток деления.
	 */
	public byte div(byte v, boolean round) {
		return _div_integer(v, round);
	}

	/**
	 * Деление с получением неполного частного и остатка.
	 * 
	 * <b>ВАЖНО!</b> В Java операция получения остатка деления чисел со знаком
	 * отличается от математической. Знак остатка приравнивается к знаку делимого. В
	 * математике остаток всегда неотрицательный.
	 * 
	 * @param b     Делитель.
	 * @param round Признак необходимости округления. Остаток при этом не меняется.
	 * @return Остаток деления.
	 */
	public LongInteger div(LongInteger b, boolean round) {
		return _div_integer(b, round);
	}

	// =========================================================================
	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		//
		LongInteger b = (LongInteger) obj;
		if (neg != b.neg)
			return false;
		if (!Arrays.equals(num, b.num))
			return false;
		return true;
	}

	public final boolean equals_integer(BigInteger b) {
		if (b == null)
			return false;
		if (signum() != b.signum())
			return false;
		if (signum() == 0)
			return true;
		if (b.signum() < 0)
			b = b.negate();
		byte[] nmb = _size_zero_trim(b.toByteArray());
		if (!Arrays.equals(num, nmb))
			return false;
		return true;
	}

	// =========================================================================

	/**
	 * Добавляет текстовое представление числа.
	 * 
	 * @param sb Получатель представления числа
	 * @return sb упрощение цепочечных вызовов
	 */
	public StringBuilder toText(StringBuilder sb) {
		int sig = signum();
		if (sig == 0) {
			sb.append('0');
			return sb;
		}
		//
		LongInteger b = create_integer();
		b.neg = false;
		//
		int sbs = sb.length();
		while (b.signum() != 0) {
			byte r = b._div_integer(radix, false);
			sb.insert(sbs, Integer.toHexString(r));
		}
		// Вставка знака
		if (sig < 0)
			sb.insert(sbs, '-');
		return sb;
	}

	public String toString() {
		return toText(new StringBuilder()).toString();
	}

	// =========================================================================

	/**
	 * Умножение на степень 2 (сдвиг).
	 * 
	 * @param p Степень 2.
	 */
	public void shift(int p) {
		if (num == null)
			return;
		if (p == 0) // Сдвиг нулевой ?
			return;
		//
		int numbits = _bitHighest() + 1; // количество значащих битов до операции
		if (numbits == 0) // Число == "0" ?
			return;
		//
		if (p < 0) { // сдвиг вправо
			_shr(-p);
		} else { // сдвиг влево
			num = _size_set(num, _bits2bytes(numbits + p));
			_shl(p);
		}
		_update();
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
				set_integer(1);
			return;
		}
		LongInteger b = create_integer();
		for (int i = 1; i < p; i++)
			mul(b);
	}

	// =========================================================================
	// скрытые внутренние методы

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

	// =========================================================================
	// вспомогательные величины и методы

	/**
	 * Преобразование размера в битах в достаточный размер в байтах.
	 * 
	 * @param bits размер в битах
	 * @return размер в байтах.
	 */
	static int _bits2bytes(int bits) {
		return (bits + Byte.SIZE - 1) / Byte.SIZE;
	}

	/**
	 * Получение индекса старшего значащего байта. Если все байты нулевые, результат
	 * равен длине массива.
	 * 
	 * @return Индекс старшего значащего байта.
	 */
	static int _byte_highest(byte[] n) {
		int i = 0;
		for (; i < n.length; i++)
			if (n[i] != 0)
				break;
		return i;
	}

	static final int _size(byte[] n) {
		return (n == null) ? 0 : n.length;
	}

	/**
	 * Изменение размера массива числа с сохранением содержимого. Байты
	 * добавляются/удаляются в старших разрядах. Добавляемые байты = 0. Если нет
	 * изменения размер, возвращается исходный массив.
	 * 
	 * @param n    исходный массив.
	 * @param size новый размер
	 * @return новый массив.
	 */
	static final byte[] _size_set(byte[] n, int size) {
		if (size == 0)
			return null;
		//
		int size0 = _size(n);
		int dSize = size - size0;
		if (dSize == 0)
			return n;
		//
		if (dSize < 0)
			return Arrays.copyOfRange(n, -dSize, size0);
		else {
			byte[] m = new byte[size];
			System.arraycopy(n, 0, m, dSize, size0);
			return m;
		}

	}

	static final byte[] _size_zero_trim(byte[] n) {
		if (n == null)
			return null;
		return _size_set(n, n.length - _byte_highest(n));
	}

}
