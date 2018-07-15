package team.sumus.Number;

public class LongDecimal extends LongInteger {
	// =========================================================================
	/** Количество десятичных цифр в дробной части. */
	int fraction;
	/** Вспомогательная величина, скрытый делитель */
	LongNatural scale;

	void _fraction(int fraction) {
		if (fraction < 0)
			throw new Error();
		this.fraction = fraction;
		if (fraction == 0) {
			scale = new LongNatural(1);
			return;
		}
		scale = new LongNatural(10);
		scale.powNatural(fraction);
	}

	LongDecimal _sameScale(LongDecimal b) {
		if (fraction != b.fraction)
			b = (new LongDecimal()).copyDecimal(b).setFraction(fraction);
		return b;
	}

	// =========================================================================
	public LongDecimal() {
		super();
		_fraction(0);
	}

	public LongDecimal(int fraction) {
		super();
		_fraction(fraction);
	}

	public LongDecimal setFraction(int fraction) {
		int difFraction = fraction - this.fraction;
		if (difFraction == 0)
			return this;
		//
		_fraction(fraction);
		LongNatural mult = new LongNatural(10);
		if (difFraction > 0) { // увеличить точность
			mult.powNatural(difFraction);
			mulNatural(mult);
		} else { // уменьшить точность с округлением
			mult.powNatural(-difFraction);
			divNatural(mult, true);
		}
		return this;
	}

	public LongDecimal addDecimal(LongDecimal b) {
		addInteger(_sameScale(b));
		return this;
	}

	public LongDecimal subDecimal(LongDecimal b) {
		subInteger(_sameScale(b));
		return this;
	}

	/**
	 * Умножение. Сначала производится умножение, затем округление до точности
	 * первого числа.
	 * 
	 * @param b сомножитель.
	 */
	public LongDecimal mulDecimal(LongDecimal b) {
		mulInteger(b);
		if (!isZero() && b.fraction > 0)
			divNatural(b.scale, true);
		return this;
	}

	public LongDecimal divDecimal(LongDecimal b) {
		// TODO
		return null;
	}

	@Override
	public boolean equals(Object obj) {
		if (!super.equals(obj))
			return false;
		LongDecimal n = (LongDecimal) obj;
		if (fraction != n.fraction)
			return false;
		return true;
	}

	@Override
	public LongNatural copyNatural(LongNatural b) {
		super.copyNatural(b);
		_fraction(0);
		return this;
	}

	@Override
	public LongInteger copyInteger(LongInteger b) {
		super.copyInteger(b);
		_fraction(0);
		return this;

	}

	public LongDecimal copyDecimal(LongDecimal b) {
		super.copyInteger(b);
		_fraction(b.fraction);
		return this;
	}

}
