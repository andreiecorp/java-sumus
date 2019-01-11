package y1811_histogram;

public class Histogram {
	public final int[] h;
	public final long min;
	public final long max;
	final double norm;

	/**
	 * Создание накопителя гистограммы
	 * @param nmbrIntv количество значений 
	 * @param min граница 0-го и 1-го значения
	 * @param max граница предпоследнего и последнего значения
	 */
	public Histogram(int nmbrIntv, long min, long max) {
		this.h = new int[nmbrIntv];
		this.min = min;
		this.max = max;
		this.norm = (double) (nmbrIntv - 2) / (max - min);
	}

	/**
	 * Накопление одиночного значения
	 * @param v значение
	 */
	public void set(long v) {
		int p;
		if (v < min)
			p = 0;
		else if (v >= max)
			p = h.length - 1;
		else {
			p = (int) Math.round((v - min) * norm + 0.5);
		}
		h[p]++;
	}

	public long get_lim_(int pos) {
		return Math.round(pos * (max - min) / (h.length - 1.0)) + min;
	}

}
