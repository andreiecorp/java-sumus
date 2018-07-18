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
			scale = new LongNatural();
			scale.set(1);
			return;
		}
		scale = new LongNatural();
		scale.set(10);
		scale.power(fraction);
	}

	LongDecimal _sameScale(LongNatural b) {
		LongDecimal c;
		if (b instanceof LongDecimal) {
			c = (LongDecimal) b;
			if (fraction == c.fraction)
				return c;
		}
		c = new LongDecimal();
		c.copy(b);
		c.setFraction(fraction);
		return c;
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
	public void copy(Object o) {
		super.copy(o);
		if (o instanceof LongDecimal) {
			LongDecimal b = (LongDecimal) o;
			_fraction(b.fraction);
		}
	}

	public void setFraction(int fraction) {
		int difFraction = fraction - this.fraction;
		if (difFraction == 0)
			return;
		//
		_fraction(fraction);
		LongNatural mult = new LongNatural();
		mult.set(10);
		if (difFraction > 0) { // увеличить точность
			mult.power(difFraction);
			mul(mult);
		} else { // уменьшить точность с округлением
			mult.power(-difFraction);
			div(mult, true);
		}
	}

	@Override
	public void add(LongNatural b) {
		super.add(_sameScale(b));
	}

	@Override
	public void sub(LongNatural b) {
		super.sub(_sameScale(b));
	}

	@Override
	public void mul(LongNatural b) {
		super.mul(b);
		if (b instanceof LongDecimal)
			super.div(((LongDecimal) b).scale, true);
	}

	@Override
	public LongNatural div(LongNatural b, boolean round) {
		if (b instanceof LongDecimal)
			super.mul(((LongDecimal) b).scale);
		return super.div(b, round);
	}

}
