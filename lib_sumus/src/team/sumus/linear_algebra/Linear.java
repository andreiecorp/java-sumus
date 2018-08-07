package team.sumus.linear_algebra;

import java.util.Arrays;

public final class Linear {

	// =========================================================================
	// VECTOR

	public static double[] vector(int cols) {
		return new double[cols];
	}

	/**
	 * Создание "глубокой" копии.
	 * 
	 * @return "Глубокая" копия данного объекта.
	 */
	public static double[] copy(double[] a) {
		return Arrays.copyOf(a, a.length);
	}

	/**
	 * Сравнение двух векторов
	 * 
	 * @param a вектор
	 * @param b вектор
	 * @return максимальный модуль разности
	 */
	public static double difference(double[] a, double[] b) {
		int cols = a.length;
		// if (cols != b.length) throw new Error();
		//
		double dff = 0;
		double tmp;
		for (int col = 0; col < cols; col++)
			if (dff < (tmp = Math.abs(a[col] - b[col])))
				dff = tmp;
		return dff;
	}

	/**
	 * Умножение на вектор
	 * 
	 * @param a вектор
	 * @param b вектор
	 * @return сумма произведений элементов векторов.
	 */
	public static double multiply(double[] a, double[] b) {
		int cols = a.length;
		// if (cols != b.length) throw new Error();
		//
		double acc = 0;
		for (int col = 0; col < cols; col++)
			acc += a[col] * b[col];
		return acc;
	}

	// =========================================================================
	// MATRIX

	public static double[][] matrix(int rows, int cols) {
		double[][] n = new double[rows][];
		for (int row = 0; row < rows; row++)
			n[row] = vector(cols);
		return n;
	}

	/**
	 * Создание "глубокой" копии.
	 * 
	 * @param m
	 * @return "Глубокая" копия данного объекта.
	 */
	public static double[][] copy(double[][] m) {
		int rows = m.length;
		double[][] n = new double[rows][];
		for (int row = 0; row < rows; row++)
			n[row] = copy(m[row]);
		return n;
	}

	/**
	 * Умножение на вектор
	 * 
	 * @param m
	 * @param a входной вектор-строка
	 * @param b результирующий вектор-столбец.
	 */

	public static void multiply(double[][] m, double[] a, double[] b) {
		int rows = m.length;
		for (int row = 0; row < rows; row++)
			b[row] = multiply(m[row], a);
	}

	// =========================================================================
	// РЕШЕНИЯ

	public static void decide_GaussianElimination(double[][] m, double[] c) {
		double[] ms, mi;
		double cs, ci, mss, mis;
		int dim = c.length;
		// Преобразование входных данных
		for (int stg = dim - 1; stg > 0; stg--) {
			// поиск строки, подходящей для "исключения"
			int row = 0; // номер найденной строки
			double max = 0; // значение в найденной строке
			for (int i = 0; i <= stg; i++) {
				mis = Math.abs(m[i][stg]);
				if (max >= mis)
					continue;
				row = i;
				max = mis;
			}
			// "перемещение" строки в конец этапа.
			if (row != stg) {
				ms = m[stg];
				m[stg] = m[row];
				m[row] = ms;
				//
				cs = c[stg];
				c[stg] = c[row];
				c[row] = cs;
			}
			// "вычитание" строки из остатка матрицы
			ms = m[stg]; // вычитаемый вектор
			mss = ms[stg]; // вычитаемый коэффициент
			cs = c[stg]; // вычитаемый "свободный" элемент
			for (int i = 0; i < stg; i++) {
				mi = m[i]; // оперативная строка
				mis = mi[stg]; // оперативный коэффициент
				//
				for (int j = 0; j < stg; j++)
					mi[j] = mi[j] * mss - ms[j] * mis;
				mi[stg] = 0;
				c[i] = c[i] * mss - cs * mis;
			}
		}
		// Вычисление результата
		for (int i = 0; i < dim; i++) {
			mi = m[i];
			ci = c[i];
			for (int j = 0; j < i; j++)
				ci -= c[j] * mi[j];
			c[i] = ci / mi[i];
		}
	}

}
