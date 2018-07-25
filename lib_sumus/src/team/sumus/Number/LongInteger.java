package team.sumus.Number;

import java.nio.ByteBuffer;
import java.util.Arrays;

public class LongInteger {
	/**
	 * Основание системы счисления представления числа. Важно для текстового
	 * представления и рациональных чисел.
	 */
	public final byte radix;

	// =========================================================================
	/** Массив хранения числа BigEndian */
	byte[] num;

	/** признак отрицательного числа */
	boolean neg;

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
		int cap = num.length - _byteHighest();
		_capacity(cap);
		neg &= cap != 0;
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
	 * байты в сложении не участвуют. Перенос не вычисляется. Если второе слагаемое
	 * нулевое, то фактически нет сложения независимо от переноса.
	 * 
	 * @param b второе слагаемое
	 * @param z входящий перенос
	 * @return 0, 1 исходящий перенос
	 */
	int _add(LongInteger b, int z) {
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
	int _sub(LongInteger b, int z) {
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
	void _mul(LongInteger b, LongInteger c) {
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

	// =========================================================================
	public LongInteger(int radix) {
		if (radix < 2 || radix > 16)
			throw new Error();
		this.radix = (byte) radix;
		signum(0);
	}

	public LongInteger() {
		this(10);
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

	public void copy(Object obj) {
		if (!(obj instanceof LongInteger))
			return;
		LongInteger b = (LongInteger) obj;
		num = Arrays.copyOf(b.num, b.num.length);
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
		return (num.length == 0) ? 0 : (neg ? -1 : 1);
	}

	/**
	 * Задание знака числа. Если знак==0, то это обнуление числа.
	 * 
	 * @param v -1, 0, 1 новый знак числа
	 */
	public void signum(int v) {
		if (v == 0)
			set(0);
		else
			neg = signum() == 0 ? false : v < 0;
	}

	public void negate() {
		if (signum() != 0)
			neg = !neg;
	}

	/**
	 * Задать примитивное значение.
	 * 
	 * @param v новое целое значение числа.
	 */
	public void set(int v) {
		if (v == 0) {
			num = new byte[0];
			neg = false;
			return;
		}
		//
		int sig;
		if (v < 0) {
			v = -v;
			sig = -1;
		} else
			sig = 1;
		//
		num = ByteBuffer.allocate(Integer.BYTES).putInt(v).array();
		//
		_update();
		signum(sig);
	}

	/**
	 * Задать целое неотрицательное значение из массива байтов.
	 * 
	 * @param num
	 */
	public void set(byte[] num) {
		this.num = Arrays.copyOf(num, num.length);
		_update();
		signum(1);
	}

	/**
	 * Задать значение из строки.
	 * 
	 * @param txt Текстовое представление числа.
	 */
	public void set(String txt) {
		set(0);
		boolean neg = txt.indexOf('-') == 0;
		if (neg)
			txt = txt.substring(1);
		//
		LongInteger dig = new LongInteger();
		LongInteger rad = new LongInteger();
		rad.set(radix);
		for (int j = 0; j < txt.length(); j++) {
			if (j > 0)
				mulInteger(rad);
			dig.set(Character.digit(txt.charAt(j), 16));
			addInteger(dig);
		}
		//
		signum(neg ? -1 : 1);
	}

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
		LongInteger n = new LongInteger();
		n.copy(this);
		//
		int sbs = sb.length();
		while (n.signum() != 0) {
			LongInteger r = n.div(radix, false);
			int d = r.num.length == 0 ? 0 : r.num[0] & 0xFF;
			sb.insert(sbs, Integer.toHexString(d));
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
	 * Сравнение.
	 * 
	 * @param b второе число
	 * @return -1, 0, 1 если первое число меньше, равно или больше.
	 */
	public int compare(LongInteger b) {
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

	public final void addInteger(LongInteger b) {
		int sgb = b.signum();
		if (sgb == 0) // второе слагаемое == 0
			return;
		//
		int sga = signum();
		if (sga == 0) { // первое слагаемое == 0
			copy(b);
			return;
		}
		//
		if (sga == sgb) { // знаки ненулевых слагаемых равны.
			// Возможен перенос 1 бит, количество бит на 1 больше индекса старшего бита
			_capacity(_bits2bytes(Math.max(_bitHighest(), b._bitHighest()) + 2));
			_add(b, 0);
		} else { // Знаки ненулевых слагаемых разные. Фактически это вычитание.
			_capacity(Math.max(num.length, b.num.length));
			if (_sub(b, 0) < 0) { // "вычитаемое" оказалось больше
				_complement();
				neg = !neg;
			}
		}
		_update();
	}

	/**
	 * Сложение.
	 * 
	 * @param b Второе слагаемое.
	 */
	public void add(LongInteger b) {
		addInteger(b);
	}

	public void sub(LongInteger b) {
		negate();
		add(b);
		negate();
	}

	public final void mulInteger(LongInteger b) {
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
		mulInteger(b);
	}

	/**
	 * Деление на число с получением неполного частного и остатка.
	 * 
	 * <b>ВАЖНО!</b> В Java операция получения остатка деления чисел со знаком
	 * отличается от математической. Знак остатка приравнивается к знаку делимого. В
	 * математике остаток всегда неотрицательный. В этом методе остаток
	 * неотрицательный.
	 * 
	 * @param b     Делитель.
	 * @param round Признак необходимости округления. Остаток при этом не меняется.
	 * @return Остаток деления.
	 */
	public LongInteger div(LongInteger b, boolean round) {
		int sgb = b.signum();
		if (sgb == 0)// Деление на 0
			throw new Error();
		int sga = signum();
		if (sga == 0) // 0 при делении даёт 0
			new LongInteger();
		//
		int nbit = _bitHighest() - b._bitHighest();
		if (nbit < 0) {
			LongInteger res = new LongInteger();
			res.copy(this);
			set(0);
			return res;
		}
		//
		LongInteger res = new LongInteger();
		res.copy(this);
		res.signum(1);
		//
		LongInteger div = new LongInteger();
		div.copy(b);
		div.signum(1);
		div.shift(nbit);
		//
		num = new byte[_bits2bytes(nbit + 1)];
		for (; nbit >= 0; nbit--) {
			_shl(1);
			int cmp = res.compare(div);
			if (cmp >= 0) {
				res.sub(div);
				_increment(1);
			}
			if (nbit > 0)
				div.shift(-1);
		}
		//
		if (round) {
			LongInteger res2 = new LongInteger();
			res2.copy(res);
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
	public LongInteger div(byte v, boolean round) {
		if (v == 0)
			throw new Error(); // Деление на 0
		//
		if (signum() == 0) // 0 при делении даёт 0/0
			return new LongInteger();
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
		LongInteger r = new LongInteger(); // остаток
		r.set(x);
		return r;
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
			return;
		}
		LongInteger b = new LongInteger();
		b.copy(this);
		for (int i = 1; i < p; i++)
			mul(b);
	}

}
