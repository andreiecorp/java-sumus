package team.sumus.maths;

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
	public static double vect_difference(double[] a, double[] b) {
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
	 * Добавление к каждому элементу вектора скаляра
	 * 
	 * @param a вектор-источник
	 * @param b добавляемый скаляр
	 * @param c вектор-получатель, может совпадать с источником
	 */
	public static void vect_add_scalar(double[] a, double b, double[] c) {
		int N = a.length;
		for (int n = 0; n < N; n++)
			c[n] = a[n] + b;
	}

	/**
	 * Сложение векторов
	 * 
	 * @param a вектор-источник
	 * @param b добавляемый вектор
	 * @param c вектор-получатель, может совпадать с источником
	 */
	public static void vect_add(double[] a, double[] b, double[] c) {
		int N = a.length;
		for (int n = 0; n < N; n++)
			c[n] = a[n] + b[n];
	}

	/**
	 * Умножение каждого элемента вектора на скаляр
	 * 
	 * @param a вектор-источник
	 * @param b скаляр-множитель
	 * @param c вектор-получатель, может совпадать с источником
	 */
	public static void vect_mult_scalar(double[] a, double b, double[] c) {
		int N = a.length;
		for (int n = 0; n < N; n++)
			c[n] = a[n] * b;
	}

	/**
	 * Сумма элементов вектора
	 * 
	 * @param a вектор-источник
	 * @return Сумма
	 */
	public static double vect_summa(double[] a) {
		double r = 0;
		for (double d : a)
			r += d;
		return r;
	}

	/**
	 * Нормализация вектора: домножение на коэффициент, чтобы сумма элементов стала
	 * 1.
	 * 
	 * @param a вектор-источник
	 * @param b вектор-получатель, может совпадать с источником
	 */
	public static void vect_normalize(double[] a, double[] b) {
		vect_mult_scalar(a, 1 / vect_summa(a), b);
	}

	/**
	 * Произведение Адамара (для векторов)
	 * 
	 * @param a вектор
	 * @param b вектор
	 * @param b результат, может быть одним из аргументов
	 */
	public static void vect_hadamard_product(double[] a, double[] b, double[] c) {
		int cols = a.length;
		for (int col = 0; col < cols; col++)
			c[col] = a[col] * b[col];
	}

	/**
	 * Скалярное произведение (для векторов)
	 * 
	 * @param a вектор
	 * @param b вектор
	 * @return сумма произведений элементов векторов.
	 */
	public static double vect_dot_product(double[] a, double[] b) {
		int cols = a.length;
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

	// ? Cross Product

	/**
	 * Построчное скалярное произведение матрицы на вектор
	 * 
	 * @param m
	 * @param a входной вектор-строка
	 * @param b результирующий вектор-столбец.
	 */
	public static void multiply(double[][] m, double[] a, double[] b) {
		int rows = m.length;
		for (int row = 0; row < rows; row++)
			b[row] = vect_dot_product(m[row], a);
	}

	// =========================================================================
	// РЕШЕНИЯ

	/**
	 * Решение системы линейных уравнений медодом "Гаусса". <b>Значения параметров
	 * будут изменены!</b> Исключение переменных происходит последовательно от
	 * последней строки к первой.
	 * 
	 * @param m матрица коэффициентов неизвестных
	 * @param c вектор свободных членов/вектор решения
	 */
	public static void decide_GaussianElimination(double[][] m, double[] c) {
		int dim = c.length;
		// Преобразование входных данных
		for (int stg = dim - 1; stg > 0; stg--) {
			// "вычитание" строки из остатка матрицы
			double[] ms = m[stg]; // вычитаемый вектор
			double mss = ms[stg]; // вычитаемый коэффициент
			double cs = c[stg]; // вычитаемый "свободный" элемент
			for (int i = 0; i < stg; i++) {
				double[] mi = m[i]; // оперативная строка
				double mis = mi[stg]; // оперативный коэффициент
				//
				for (int j = 0; j < stg; j++)
					mi[j] = mi[j] * mss - ms[j] * mis;
				mi[stg] = 0;
				c[i] = c[i] * mss - cs * mis;
			}
		}
		// Вычисление результата
		for (int i = 0; i < dim; i++) {
			double[] mi = m[i];
			double ci = c[i];
			for (int j = 0; j < i; j++)
				ci -= c[j] * mi[j];
			c[i] = ci / mi[i];
		}
	}

}
