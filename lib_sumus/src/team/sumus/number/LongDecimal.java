package team.sumus.number;

import java.math.BigDecimal;

public class LongDecimal extends LongInteger {
	// =========================================================================
	/** Количество десятичных цифр в дробной части. */
	public final int scale;
	/** Вспомогательная величина, скрытый делитель */
	LongInteger scaleQuotient;

	final LongInteger _ScaleQuotient(int sca) {
		LongInteger q = new LongInteger();
		q.set_integer(radix);
		q.power(sca);
		return q;
	}

	// =========================================================================
	public LongDecimal(int sca) {
		super();
		if (sca < 0)
			throw new Error();
		scale = sca;
		scaleQuotient = _ScaleQuotient(scale);
	}

	public LongDecimal(String txt) {
		super();
		//
		int pdot = txt.indexOf('.');
		if (pdot >= 0) {
			scale = txt.length() - (pdot + 1);
			txt = txt.substring(0, pdot) + txt.substring(pdot + 1, txt.length());
		} else
			scale = 0;
		scaleQuotient = _ScaleQuotient(scale);
		//
		set_integer(txt);
	}

	public static final LongDecimal create_decimal(String txt) {
		return new LongDecimal(txt);
	}

	/**
	 * Приведение числа к точности базового числа. Если число уже требуемой
	 * точности, то возвращается это же число без создания нового экземпляра. Если
	 * число целое, считаем точность 0 знаков после разделителя.
	 * 
	 * @param b
	 * @return Целое с заданной точностью для внутренних действий.
	 */
	final LongInteger _sameScale(LongInteger b) {
		// проверим scale
		int sca;
		if (b instanceof LongDecimal)
			sca = ((LongDecimal) b).scale;
		else
			sca = 0;
		if (scale == sca)
			return b;
		// при разном scale нужно сделать одинаковый
		LongInteger c = b.create_integer();
		int dsca = scale - sca;
		if (dsca < 0)
			c.div(_ScaleQuotient(-dsca), true);
		else
			c.mul(_ScaleQuotient(dsca));
		return c;
	}

	/**
	 * Изменение количества знаков дроби. Если количество знаков больше, чем у
	 * базового числа, происходит добавление нулей справа. Если количество знаков
	 * меньше, чем у базового числа, происходит округление.
	 * 
	 * @param sca Неотрицательное количество знаков дроби.
	 * @return Новое число с заданной точностью.
	 */
	public LongDecimal changeScale(int sca) {
		LongDecimal b = new LongDecimal(sca);
		b.set_integer(b._sameScale(this));
		return b;
	}

	// =========================================================================
	// Копирование

	/**
	 * Копирование содержимого
	 * 
	 * @param b источник содержимого
	 */
	final void _copy_decimal(LongDecimal b) {
		if (scale != b.scale)
			throw new Error();
		set_integer(b);
	}

	/**
	 * Создание копии
	 * 
	 * @return новый экземпляр копии
	 */
	public final LongDecimal copy_decimal() {
		LongDecimal b = new LongDecimal(scale);
		b._copy_decimal(this);
		return b;
	}

	// =========================================================================
	@Override
	public boolean equals(Object obj) {
		if (!super.equals(obj))
			return false;
		LongDecimal b = (LongDecimal) obj;
		if (scale != b.scale)
			return false;
		return true;
	}

	public final boolean equals_decimal(BigDecimal b) {
		if (b == null)
			return false;
		if (scale != b.scale())
			return false;
		return equals_integer(b.unscaledValue());
	}

	// =========================================================================
	// Задать / получить значение числа

	public void set_decimal(int v) {
		set_integer(v);
		_mul_integer(scaleQuotient);
	}

	@Override
	public StringBuilder toText(StringBuilder sb) {
		int sbs = sb.length();
		super.toText(sb);
		int sig = signum();
		if (sig < 0)
			sbs++;
		if (scale > 0) {
			int ndig = sb.length() - sbs;
			for (int i = ndig; i <= scale; i++) // По необходимости, дополнить нулями слева
				sb.insert(sbs, '0');
			// Вставка символа дроби
			sb.insert(sb.length() - scale, '.');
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
		b = _sameScale(b);
		_add_integer(b);
	}

	@Override
	public void sub(LongInteger b) {
		b = _sameScale(b);
		_sub_integer(b);
	}

	@Override
	public void mul(LongInteger b) {
		_mul_integer(b);
		if (b instanceof LongDecimal) {
			LongDecimal d = (LongDecimal) b;
			_div_integer(d.scaleQuotient, true);
		}
	}

	@Override
	public LongInteger div(LongInteger b, boolean round) {
		if (b instanceof LongDecimal) {
			LongDecimal d = (LongDecimal) b;
			_mul_integer(d.scaleQuotient);
		}
		return _div_integer(b, round);
	}

}
