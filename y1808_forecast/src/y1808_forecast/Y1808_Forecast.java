package y1808_forecast;

import java.io.File;
import java.io.PrintStream;
import java.util.Random;

import org.apache.commons.configuration2.Configuration;
import org.apache.commons.configuration2.builder.fluent.Configurations;

import team.sumus.Log;
import team.sumus.linear_algebra.Linear;

public class Y1808_Forecast {

	final static String pnam_application = "[APPLICATION]";
	final static String pval_application = "Y1808_Forecast";

	enum Style {
		stepped_line, polygonal_line
	};

	static Random rand;
	static double roundScale;

	public static int rand(int min, int max) {
		return rand.nextInt(max + 1 - min) + min;
	}

	public static double rand(double min, double max) {
		return rand.nextDouble() * (max - min) + min;
	}

	public static double round(double x) {
		return Math.round(x * roundScale) / roundScale;
	}

	public static void main(String[] args) {
		Log.message_time(">> START: %s >>\n", pval_application);
		String fnameConfig = args.length >= 1 ? args[0] : "config.ini";
		do
			try {
				Configuration config = (new Configurations()).properties(new File(fnameConfig));
				if (!config.getString(pnam_application, "").equalsIgnoreCase(pval_application)) {
					Log.message("**** Illegal %s value, expected = %s\n", pnam_application, pval_application);
					break;
				}

				////////////////////////////////////////////////////////////////
				// Параметры ГЕНЕРАЦИИ

				// Количество точек прогноза
				int points = config.getInt("points", 100);

				// точность значений (знаков десятичной дроби)
				int accuracy = config.getInt("accuracy", 2);

				// задание старта псевдослучайной последовательности
				int seed = config.getInt("seed", 42);
				rand = new Random(seed);

				// имя выходного файла
				String fout = config.getString("fout", "fout.txt");

				// длина интервала: параметры последовательности неизменны
				int interval_min = config.getInt("interval_min", 1);
				int interval_max = config.getInt("interval_max", points);

				// начальное значение
				double value_0 = config.getDouble("value_0", 0.0);

				// коэффициент приращения: (коэффициент приращения)*(длина интервала) ==
				// (приращение к концу интервала)
				double quot_min = config.getDouble("quot_min", -1.0);
				double quot_max = config.getDouble("quot_max", 1.0);

				// амплитуда аддитивного шума
				double noise = config.getDouble("noise", 1.0);

				// вид последовательности: // - ступенчатая // -
				// ломаная style = polygonal line
				String style = config.getString("style", "");
				Style sty = null;
				for (Style s : Style.values())
					if (s.name().equalsIgnoreCase(style))
						sty = s;
				if (sty == null) {
					Log.message("**** Illegal assign %s = %s\n", "style", style);
					break;
				}

				////////////////////////////////////////////////////////////////
				// Параметры ПРОГНОЗА

				// длина КИХ-фильтра прогноза
				int forecast_iir_length = config.getInt("forecast_iir_length", 5);
				int dim = forecast_iir_length;

				////////////////////////////////////////////////////////////////

				roundScale = Math.pow(10.0, accuracy);

				double[] seqClean = new double[points];
				double[] seqNoise = new double[points];

				double[] seqForecast = new double[points];
				double[] seqForecastDiff = new double[points];

				double[][] quo = Linear.matrix(forecast_iir_length, points);

				////////////////////////////////////////////////////////////////
				// генерация
				{
					int cntInterval = 0;
					double x = value_0;
					double step = 0.0;
					double ripp = 0.0;
					for (int i = 0; i < points; i++) {
						// проверка завершения интервала
						if (--cntInterval <= 0) {
							x += ripp;
							//
							cntInterval = rand(interval_min, interval_max);
							step = rand(quot_min, quot_max);
							if (sty == Style.stepped_line) {
								ripp = step * cntInterval;
								step = 0;
							}
						}
						// вывод x
						seqClean[i] = round(x);
						seqNoise[i] = round(x + rand(-noise, noise));
						// следущая точка
						x += step;
					}

				}
				////////////////////////////////////////////////////////////////
				// прогноз
				{
					double[] x = seqNoise;
					double[] a;
					double[] b = Linear.vector(dim);
					double[][] m = Linear.matrix(dim, dim);
					//
					for (int i = 0; i < points; i++) { // раунд точки [i]
						if (i <= dim + 1) { // dim + 1
							seqForecast[i] = round(x[i]);
							seqForecastDiff[i] = round(0.0);
							continue;
						}

						// if (i == 9) Log.message("i=%d\n", i);

						// заполним исходные данные
						int p = (i - 0) - 1;
						for (int col = 0; col < dim; col++, p--)
							b[col] = p < 0 ? 0.0 : x[p];
						for (int row = 0; row < dim; row++) {
							p = (i - row) - 2;
							for (int col = 0; col < dim; col++, p--)
								m[row][col] = p < 0 ? 0.0 : x[p];
						}
						// рассчитаем решение
						Linear.decide_GaussianElimination(m, a = Linear.copy(b));
						for (int j = 0; j < dim; j++)
							quo[j][i] = (a[j] = round(a[j]));

						seqForecast[i] = round(Linear.multiply(a, b));
						seqForecastDiff[i] = round(seqForecast[i] - x[i]);
						//
					}
				}
				////////////////////////////////////////////////////////////////
				{
					String fmtDouble = "%." + Integer.toString(accuracy) + "f\t";

					PrintStream psOut = new PrintStream(fout);

					psOut.printf("SEQ_CLEAN\t\t", "");
					for (int i = 0; i < points; i++)
						psOut.printf(fmtDouble, seqClean[i]);
					psOut.println();

					psOut.printf("SEQ_NOISE\t\t", "");
					for (int i = 0; i < points; i++)
						psOut.printf(fmtDouble, seqNoise[i]);
					psOut.println();

					psOut.printf("SEQ_FORECAST\t\t", "");
					for (int i = 0; i < points; i++)
						psOut.printf(fmtDouble, seqForecast[i]);
					psOut.println();

					psOut.printf("SEQ_FORECAST_DIFF\t\t", "");
					for (int i = 0; i < points; i++)
						psOut.printf(fmtDouble, seqForecastDiff[i]);
					psOut.println();

					for (int j = 0; j < dim; j++) {
						psOut.printf("Q[%d]\t\t", j);
						for (int i = 0; i < points; i++)
							psOut.printf(fmtDouble, quo[j][i]);
						psOut.println();
					}

					psOut.close();
				}
			} catch (Exception e) {
				Log.error(e, null);
			}
		while (false);

		// TODO Auto-generated method stub

		Log.message_time("<< FINIS <<\n");
	}

}
