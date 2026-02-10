package team.sumus.maths;

import java.util.Arrays;

import team.sumus.Sys;

public final class Poly {

	/**
	 * Вычисление значения полинома
	 * 
	 * @param p полином
	 * @param x аргумент
	 * @return значение полинома
	 */
	public static double poly(double[] p, double x) {
		double v = p[0];
		double xn = 1;
		for (int i = 1; i < p.length; i++)
			v += p[i] * (xn *= x);
		return v;
	}

	// =========================================================================
	// РЕШЕНИЯ

	/**
	 * Решение: аппроксимация последовательности полиномом, приближение методом
	 * наименьших квадратов с использованием весовой функции. Количество точек
	 * анализа определяется размером вектора весовой функции.
	 * 
	 * @param a Результирующий полином.
	 * @param w Вектор весовой функции. Обратная последовательность: значение с
	 *          меньшим индексом накладывается на значение с большим индексом.
	 * @param y Вектор аппроксимируемой последовательности.
	 * @return Масштаб аргумента <b>x</b>.
	 */
	public static double decide_OrdinaryLeastSquares(double[] a, double[] w, double[] y) {
		Arrays.fill(a, 0);
		int N = a.length;
		int T = w.length;
		double scaleT = 1.0 / T;

		// создадим вектор аргумента
		double[] x = Linear.vector(T);
		for (int t = 0; t < T; t++)
			x[t] = scaleT * (t + 1);

		double[] wyx = Linear.vector(N);
		double[] wx2 = Linear.vector(N);
		double[][] wxx = Linear.matrix(N, N);
		for (int k = 0; k < N; k++) {
			for (int t = 0; t < T; t++) {
				double xt_k = Math.pow(x[t], k);
				wyx[k] += w[t] * y[t] * xt_k;
				wx2[k] += w[t] * xt_k * xt_k;
			}
			for (int n = 0; n < N; n++) {
				for (int t = 0; t < T; t++)
					wxx[k][n] += w[t] * Math.pow(x[t], k) * Math.pow(x[t], n);
			}
		}

		for (int iter = 0; iter < 1000; iter++) {
			double max_da = 0;
			for (int k = 0; k < N; k++) {
				double sum0 = wyx[k];
				for (int n = 0; n < N; n++)
					if (n != k)
						sum0 -= wxx[k][n] * a[n];
				double ak = sum0 / wx2[k];
				max_da = Math.max(max_da, Math.abs(a[k] - ak));
				a[k] = ak;
			}
			if (max_da < 1e-10) {
				Sys.log(">> %d\n", iter);
				return scaleT;
			}
		}
		Sys.log("*** %d\n");

		return scaleT;
	}

}
