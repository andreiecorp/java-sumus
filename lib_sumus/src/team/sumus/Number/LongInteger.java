package team.sumus.Number;

public class LongInteger extends LongNatural {
	// =========================================================================
	boolean neg;

	// =========================================================================
	public LongInteger() {
		super();
	}

	public LongInteger(long v) {
		super();
		set(v);
	}

	public LongInteger(int signum, byte[] num) {
		super(num);
		if (isZero())
			return;
		if (signum == 0)
			setZero();
		else
			neg = signum < 0;
	}

	@Override
	public void set(long v) {
		if (neg = v < 0)
			v = -v;
		super.set(v);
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
	void _update() {
		super._update();
		if (isZero())
			neg = false;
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
		return isZero() ? 0 : (neg ? -1 : 1);
	}

	public void negate() {
		if (!isZero())
			neg = !neg;
	}

	/**
	 * Сложение.
	 * 
	 * @param b Второе слагаемое.
	 */
	public void addInteger(LongInteger b) {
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
			addNatural(b);
		} else { // Знаки ненулевых слагаемых разные. Фактически это вычитание.
			int lena = Math.max(num.length, b.num.length) + 1;
			_capacity(lena);
			numComplement(num);
			numAdd(num, b.num);
			// проверим результат
			if ((num[0] & 0x80) != 0) {
				// результат остался "отрицательным" - не было переполнения, знак сохраняется
				numComplement(num);
				_update();
			} else {
				// результат стал "положительным" - было переполнение, знак изменяется
				_update();
				negate();
			}
		}
	}

	/**
	 * Вычитание.
	 * 
	 * @param b Второе число.
	 */
	public void subInteger(LongInteger b) {
		negate();
		addInteger(b);
		negate();
	}

}
