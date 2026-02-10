package team.sumus.maths;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.Random;
import org.junit.Test;
import team.sumus.Sys;

public class Test_Poly {

	Random rand = new Random(42);

	public double rnd() {
		return rand.nextDouble() * 2 - 1;
	}

	@Test
	public void test_decide_OrdinaryLeastSquares() {
		Sys.log_time("OrdinaryLeastSquares Decide Test\n");
		Sys.log_time(">> START >>\n");

		Sys.log_time("[%s] ...", "OrdinaryLeastSquares, flat weights");
		for (int iter = 0; iter < 100; iter++) {
			// Создадим случайный полином, затем попытаемся аппроксимировать его
			int N = 3 + rand.nextInt(2); // степень полинома 1..5
			int T = N + rand.nextInt(100); // количество точек не меньше степени полинома
			double scaleArg = 1.0 / T;

			// заготовка исходных данных

			// заготовка весовой функции
			double[] w = Linear.vector(T);
			Arrays.fill(w, 1.0);
			// заготовка полинома
			double[] b = Linear.vector(N);
			for (int n = 0; n < N; n++)
				b[n] = rnd();
			// заготовка реализации
			double[] y = Linear.vector(T);
			for (int t = 0; t < T; t++)
				y[t] = Poly.poly(b, scaleArg * (t + 1)) + 0.01 * rnd();

			// аппроксимация
			double[] a = Linear.vector(N);
			Poly.decide_OrdinaryLeastSquares(a, w, y);

			// проверка результата

			// реализация аппроксимации
			double[] p = Linear.vector(T);
			for (int t = 0; t < T; t++)
				p[t] = Poly.poly(a, scaleArg * (t + 1));

			// сравнение
			double diff = Linear.vect_difference(y, p);
			assertTrue(diff < 0.02 + 1e-5);
		}
		Sys.log(" ok\n");

		Sys.log_time("<< FINIS <<\n");
	}

}
