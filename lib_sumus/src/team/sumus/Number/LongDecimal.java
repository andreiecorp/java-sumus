package team.sumus.Number;

public class LongDecimal extends LongInteger {
	// =========================================================================
	/** Количество десятичных цифр в дробной части. */
	int fraction;
	/** Вспомогательная величина, скрытый делитель */
	LongInteger scale;

	/**
	 * Задание дробной части. Не является преобразованием формата.
	 * 
	 * @param fraction неотрицательное количество дробных символов.
	 */
	void _fraction(int fraction) {
		if (fraction < 0)
			throw new Error();
		this.fraction = fraction;
		if (fraction == 0) {
			scale = new LongInteger();
			scale.set(1);
			return;
		}
		scale = new LongInteger();
		scale.set(radix);
		scale.power(fraction);
	}

	LongDecimal _sameScale(LongInteger b) {
		LongDecimal c = new LongDecimal();
		c.copy(b);
		c.fraction(fraction);
		return c;
	}

	// =========================================================================
	public LongDecimal() {
		super(10);
		_fraction(0);
	}

	// =========================================================================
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
	public void copy(Object obj) {
		super.copy(obj);
		if (!(obj instanceof LongDecimal))
			return;
		LongDecimal b = (LongDecimal) obj;
		_fraction(b.fraction);
	}

	/**
	 * Получение количества знаков дроби.
	 * 
	 * @return количество знаков дроби.
	 */
	public int fraction() {
		return fraction;
	}

	/**
	 * Задание количества знаков дроби. Если этот параметр не подходит для числа, то
	 * действие игнорируется.
	 * 
	 * @param fraction Неотрицательное количество знаков дроби.
	 */
	public void fraction(int fraction) {
		int difFraction = fraction - this.fraction;
		if (difFraction == 0)
			return;
		//
		_fraction(fraction);
		LongInteger mult = new LongInteger();
		mult.set(10);
		if (difFraction > 0) { // увеличить точность
			mult.power(difFraction);
			mul(mult);
		} else { // уменьшить точность с округлением
			mult.power(-difFraction);
			div(mult, true);
		}
	}

	// =========================================================================
	// Задать / получить значение числа

	@Override
	public void set(int v) {
		super.set(v);
		_fraction(0);
	}

	@Override
	public void set(byte[] num) {
		super.set(num);
		_fraction(0);
	}

	@Override
	public void set(String txt) {
		_fraction(0);
		int pdot = txt.indexOf('.');
		int frac;
		if (pdot >= 0) {
			frac = txt.length() - (pdot + 1);
			txt = txt.substring(0, pdot) + txt.substring(pdot + 1, txt.length());
		} else
			frac = 0;
		super.set(txt);
		_fraction(frac);
	}

	@Override
	public StringBuilder toText(StringBuilder sb) {
		int sbs = sb.length();
		super.toText(sb);
		int sig = signum();
//		if (sig == 0)	return sb;
		if (sig < 0)
			sbs++;
		int frac = fraction();
		if (frac > 0) {
			int ndig = sb.length() - sbs;
			for (int i = ndig; i <= frac; i++) // По необходимости, дополнить нулями слева
				sb.insert(sbs, '0');
			// Вставка символа дроби
			sb.insert(sb.length() - frac, '.');
		}
		return sb;
	}

	public String toString_no_trailing_zeroes() {
		StringBuilder sb = toText(new StringBuilder());
		int ppos = sb.indexOf(".");
		if (ppos > 0) {
			for (int i = sb.length() - 1; i >= 0; i--) {
				char ch = sb.charAt(i);
				if (ch == '0') {
					sb.deleteCharAt(i);
					continue;
				}
				if (ch == '.')
					sb.deleteCharAt(i);
				break;
			}
		}
		return sb.toString();
	}

	// =========================================================================
	@Override
	public void add(LongInteger b) {
		super.add(_sameScale(b));
	}

	@Override
	public void sub(LongInteger b) {
		super.sub(_sameScale(b));
	}

	@Override
	public void mul(LongInteger b) {
		super.mul(b);
		if (b instanceof LongDecimal)
			super.div(((LongDecimal) b).scale, true);
	}

	@Override
	public LongInteger div(LongInteger b, boolean round) {
		if (b instanceof LongDecimal)
			super.mul(((LongDecimal) b).scale);
		return super.div(b, round);
	}

}
