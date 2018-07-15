package team.sumus.Number;

public class LongInteger extends LongNatural {
	// =========================================================================
	boolean neg = false;

	// =========================================================================
	public LongInteger() {
		super();
	}

	public LongInteger(int v) {
		super();
		set(v);
	}

	public LongInteger(int signum, byte[] num) {
		super(num);
		if (isZero())
			return;
		if (signum == 0)
			set(0);
		else
			neg = signum < 0;
	}

	@Override
	public void set(int v) {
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
	public LongNatural copyNatural(LongNatural b) {
		super.copyNatural(b);
		neg = false;
		return this;
	}

	public LongInteger copyInteger(LongInteger b) {
		copyNatural(b);
		neg = ((LongInteger) b).neg;
		return this;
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
			copyInteger(b);
			return;
		}
		if (siga == sigb) { // знаки ненулевых слагаемых равны.
			addNatural(b);
		} else { // Знаки ненулевых слагаемых разные. Фактически это вычитание.
			int sign = subNatural(b);
			if (sign < 0)
				negate();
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

	/**
	 * Умножение.
	 * 
	 * @param b сомножитель.
	 */
	public void mulInteger(LongInteger b) {
		mulNatural(b);
		if (isZero())
			neg = false;
		else
			neg = neg ^ b.neg;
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
	public LongNatural divInteger(LongInteger b, boolean round) {
		LongNatural res = divNatural(b, round);
		if (isZero())
			neg = false;
		else
			neg = neg ^ b.neg;
		return res;
	}

}
