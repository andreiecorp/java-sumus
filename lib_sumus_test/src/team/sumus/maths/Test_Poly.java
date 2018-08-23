package team.sumus.maths;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.Random;
import org.junit.Test;
import team.sumus.Log;

public class Test_Poly {

	Random rand = new Random(42);

	public double rnd() {
		return rand.nextDouble() * 2 - 1;
	}

	@Test
	public void test_decide_OrdinaryLeastSquares() {
		Log.message_time("OrdinaryLeastSquares Decide Test\n");
		Log.message_time(">> START >>\n");

		Log.message_time("[%s] ...", "OrdinaryLeastSquares, flat weights");
		for (int iter = 0; iter < 1000; iter++) {
			// Создадим случайный полином, затем попытаемся аппроксимировать его
			int grad = 2 + rand.nextInt(4); // степень полинома 1..5
			int points = grad + rand.nextInt(10); // количество точек не меньше степени полинома
			double scaleArg = 1.0 / points;

			// заготовка исходных данных

			// заготовка весовой функции
			double[] funcW = Linear.vector(points);
			Arrays.fill(funcW, 1.0);
			// заготовка полинома
			double[] polyY = Linear.vector(grad);
			for (int i = 0; i < grad; i++)
				polyY[i] = rnd();
			// заготовка реализации
			double[] funcY = Linear.vector(points);
			for (int t = 0; t < points; t++)
				funcY[t] = Poly.poly(polyY, scaleArg * (points - t));
			
			// аппроксимация
			double[] polyX = Linear.vector(grad);
			Poly.decide_OrdinaryLeastSquares(polyX, points-1, funcW, funcY);
			
			// проверка результата
			
			// реализация аппроксимации
			double[] funcX = Linear.vector(points);
			for (int t = 0; t < points; t++)
				funcX[t] = Poly.poly(polyX, scaleArg * (points - t));
			
			// сравнение
			double diff = Linear.vect_difference(funcY, funcX);
			assertTrue(diff < 1e-5);
		}
		Log.message(" ok\n");

		Log.message_time("<< FINIS <<\n");
	}

}
