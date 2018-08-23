package team.sumus.maths;

import java.util.Arrays;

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
	 * @param p Результирующий полином.
	 * @param t Индекс последней точка анализа.
	 * @param w Вектор весовой функции. Обратная последовательность: значение с
	 *          меньшим индексом накладывается на значение с большим индексом.
	 * @param y Вектор аппроксимируемой последовательности. Если индекс
	 *          запрашиваемого значения меньше 0, то значение принимается = 0.
	 * @return Масштаб аргумента <b>x</b>.
	 */
	public static double decide_OrdinaryLeastSquares(double[] p, int t, double[] w, double[] y) {
		Arrays.fill(p, 0);
		int numbP = p.length;
		int numbT = w.length;
		double scaleT = 1.0 / numbT;

		// создадим вектор аргумента
		double[] vectX = Linear.vector(numbT);
		for (int col = 0; col < numbT; col++)
			vectX[col] = scaleT * (numbT - col);

		double[] vectY = Linear.vector(numbT);
		for (int iter = 0; iter < 5; iter++) {

			for (int indxP = 0; indxP < numbP; indxP++) {
				// заполним вектор аппроксимируемой функции
				for (int i = 0, j = t; i < numbT; i++, j--)
					vectY[i] = (j < 0 ? 0 : y[j]) - poly(p, vectX[i]);				
				double sum1 = 0;
				double sum2 = 0;
				for (int i = 0; i < numbT; i++) {
					double xn = Math.pow(vectX[i], i);
					double wxn = w[i] * xn;
					sum1 += wxn * vectY[i];
					sum2 += wxn * xn;
				}
				p[indxP] += sum1 / sum2;
			}
		}

		return scaleT;
	}
}
