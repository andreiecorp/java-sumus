package team.sumus.Number;

public class LongInteger extends LongNatural {
	// =========================================================================
	boolean neg = false;

	// =========================================================================
	public LongInteger() {
		super();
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
	public void copy(Object o) {
		super.copy(o);
		if (o instanceof LongInteger) {
			LongInteger b = (LongInteger) o;
			neg = b.neg;
		}
	}

	@Override
	void _update() {
		super._update();
		if (signum() != 0)
			neg = false;
	}

	@Override
	public void add(LongNatural b) {
		int sgb = b.signum();
		if (sgb == 0) // второе слагаемое == 0
			return;
		int sga = signum();
		if (sga == 0) { // первое слагаемое == 0
			copy(b);
			return;
		}
		if (sga == sgb) { // знаки ненулевых слагаемых равны.
			super.add(b);
		} else { // Знаки ненулевых слагаемых разные. Фактически это вычитание.
			int sign = subNatural(b);
			if (sign < 0)
				sga = -sga;
		}
		signum(sga);
	}

	public void sub(LongNatural b) {
		negate();
		add(b);
		negate();
	}

	@Override
	public void mul(LongNatural b) {
		int sga = signum();
		int sgb = b.signum();
		super.mul(b);
		signum(sga * sgb);
	}

	@Override
	public String getString(int radix) {
		return (neg ? "-" : "") + super.getString(radix);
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
	@Override
	public LongNatural div(LongNatural b, boolean round) {
		int sga = signum();
		int sgb = b.signum();
		LongNatural res = super.div(b, round);
		signum(sga * sgb);
		return res;
	}

	// =========================================================================
	/**
	 * Получение знака числа.
	 * 
	 * @return -1, 0, 1 если значение этого числа отрицательное, ноль или
	 *         положительное.
	 */
	@Override
	public int signum() {
		return (super.signum() == 0) ? 0 : (neg ? -1 : 1);
	}

	@Override
	public void signum(int sign) {
		if (super.signum() == 0) {
			neg = false;
			return;
		}
		if (sign == 0) {
			super.signum(0);
			neg = false;
			return;
		}
		neg = sign < 0;
	}

	public void negate() {
		if (signum() != 0)
			neg = !neg;
	}

}
