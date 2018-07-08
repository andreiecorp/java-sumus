package team.sumus.Number;

import java.util.Arrays;

public class LongInteger extends LongNatural {
	boolean neg;

	// =========================================================================
	public LongInteger() {
		super();
	}

	public LongInteger(int signum, byte[] num) {
		super(num);
		if(zero())
			return;
		if (signum == 0)
			set(0);
		else
			neg = signum < 0;
	}

	// =========================================================================
	@Override
	public boolean equals(Object obj) {
		if (!super.equals(obj))
			return false;
		LongInteger n = (LongInteger) obj;
		if (neg != n.neg)
			return false;
		return true;
	}

	@Override
	public void copy(LongNatural b) {
		super.copy(b);
		if (!(b instanceof LongInteger))
			return;
		//
		neg = ((LongInteger) b).neg;
	}

	@Override
	public void update() {
		super.update();
		if (zero())
			neg = false;
	}

	@Override
	public void set(long v) {
		if (neg = v < 0)
			v = -v;
		super.set(v);
	}

	@Override
	public String toString(int radix) {
		return (neg ? "-" : "") + super.toString(radix);
	}

	// =========================================================================
	/**
	 * Получение знака числа.
	 * 
	 * @return -1, 0, 1 если значение этого числа отрицательное, ноль или
	 *         положительное.
	 */
	public int signum() {
		return zero() ? 0 : (neg ? -1 : 1);
	}

	public void negate() {
		if (!zero())
			neg = !neg;
	}

	/**
	 * Сложение.
	 * 
	 * @param b Второе слагаемое.
	 */
	public void add_integer(LongInteger b) {
		int sigb = b.signum();
		if (sigb == 0) { // второе слагаемое == 0
			return;
		}
		int siga = signum();
		if (siga == 0) { // первое слагаемое == 0
			copy(b);
			return;
		}
		if (siga == sigb) { // знаки ненулевых слагаемых равны.
			add_natural(b);
		} else { // Знаки ненулевых слагаемых разные. Фактически это вычитание.
			int lena = Math.max(num.length, b.num.length) + 1;
			num = Arrays.copyOf(num, lena);
			_complement(num);
			_add(num, b.num);
			// проверим результат
			if ((num[lena - 1] & 0x80) != 0) {
				// результат остался "отрицательным" - не было переполнения, знак сохраняется
				_complement(num);
				update();
			} else {
				// результат стал "положительным" - было переполнение, знак изменяется
				update();
				negate();
			}
		}
	}

	/**
	 * Вычитание.
	 * 
	 * @param b Второе число.
	 */
	public void sub_integer(LongInteger b) {
		negate();
		add_integer(b);
		negate();
	}

}
