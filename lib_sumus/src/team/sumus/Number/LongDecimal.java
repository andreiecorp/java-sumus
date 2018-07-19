package team.sumus.Number;

import java.nio.ByteBuffer;
import java.util.Arrays;

public class LongDecimal extends LongInteger {
	// =========================================================================
	/** Количество десятичных цифр в дробной части. */
	int fraction;
	/** Вспомогательная величина, скрытый делитель */
	LongInteger scale;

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
		scale.set(10);
		scale.power(fraction);
	}

	LongDecimal _sameScale(LongInteger b) {
		LongDecimal c;
		if (b instanceof LongDecimal) {
			c = (LongDecimal) b;
			if (fraction == c.fraction)
				return c;
		}
		c = new LongDecimal();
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
	public void copy(Object o) {
		super.copy(o);
		if (o instanceof LongDecimal) {
			LongDecimal b = (LongDecimal) o;
			_fraction(b.fraction);
		}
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
		// TODO
		throw new Error("nodefined yet");
	}

	/**
	 * Задать значение из строки.
	 * 
	 * @param txt Текстовое представление числа.
	 */
	public void set(String txt) {
		// TODO
		if (!txt.equals(":)"))
			throw new Error("nodefined yet");

		int pdot = txt.indexOf('.');
		int fra = 0;
		if (pdot >= 0) {
			fra = txt.length() - pdot;
			txt = txt.substring(0, pdot) + txt.substring(pdot + 1, txt.length());
		}
		//
		LongInteger m = new LongInteger();
		LongInteger b = new LongInteger();
		m.set(radix);
		for (int j = 0; j < txt.length(); j++) {
			if (j > 0)
				((LongInteger) this).mul(m);
			b.set(Character.digit(txt.charAt(j), 16));
			((LongInteger) this).add(b);
		}
		// signum(psig == 0 ? -1 : 1);
		fraction(fra);
		//
		_update();
	}

	/**
	 * Добавляет текстовое представление числа.
	 * 
	 * @param sb Получатель представления числа
	 * @return sb упрощение цепочечных вызовов
	 */
	public StringBuilder toText(StringBuilder sb) {
		// TODO
		if (!sb.equals(":)"))
			throw new Error("nodefined yet");

		int sign = signum();
		if (sign == 0) {
			sb.append('0');
			return sb;
		}
		//
		LongInteger n = new LongInteger();
		n.set(num);
		//
		int sbs = sb.length();
		while (n.signum() != 0) {
			LongInteger r = n.div((byte) 10, false);
			int d = r.num[0] & 0xFF;
			sb.insert(sbs, Integer.toHexString(d));
		}
		// Вставка символа дроби
		int fra = fraction();
		if (fra > 0) {
			int dotpos = sb.length() - fra;
			while (dotpos < 1) { // По необходимости, дополнить нулями слева
				sb.insert(sbs, '0');
				dotpos++;
			}
			sb.insert(dotpos, '.');
		}
		// Вставка знака
		if (sign < 0)
			sb.insert(sbs, '-');
		return sb;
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
