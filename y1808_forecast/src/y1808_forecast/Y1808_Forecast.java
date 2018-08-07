package y1808_forecast;

import java.io.File;

import org.apache.commons.configuration2.Configuration;
import org.apache.commons.configuration2.builder.fluent.Configurations;

import team.sumus.Log;

public class Y1808_Forecast {

	final static String pnam_application = "[APPLICATION]";
	final static String pval_application = "Y1808_Forecast";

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

				// точность вывода значений (знаков десятичной дроби)
				int accuracy = config.getInt("accuracy", 2);

				// задание старта псевдослучайной последовательности
				int seed = config.getInt("seed", 0);

				// имя файла с аддитивным шумом
				String seq_noise = config.getString("seq_noise", "seq_noise.txt");

				// имя файла без аддитивного шума (демо)
				String seq_clean = config.getString("seq_clean", "seq_clean.txt");

				// длина интервала: параметры последовательности неизменны
				int interval_min = config.getInt("interval_min", 1);
				int interval_max = config.getInt("interval_max", points);

				// коэффициент приращения: (коэффициент приращения)*(длина интервала) ==
				// (приращение к концу интервала)
				double quot_min = config.getDouble("quot_min", -1.0);
				double quot_max = config.getDouble("quot_max", 1.0);

				// амплитуда аддитивного шума
				double noise = config.getDouble("noise", 1.0);

				// вид последовательности: // stepped line - ступенчатая // polygonal line -
				// ломаная style = polygonal line

				////////////////////////////////////////////////////////////////
				// Параметры ПРОГНОЗА

				// имя файла прогноза
				String seq_forecast = config.getString("seq_forecast", "seq_forecast.txt");

				// имя файла разности прогноза и последовательности
				String seq_forecast_diff = config.getString("seq_forecast_diff", "seq_forecast_diff.txt");

				// длина КИХ-фильтра прогноза
				int forecast_iir_length = config.getInt("forecast_iir_length", 5);

				// String = config.getString("", "");
				// int = config.getInt("", );
				// double = config.getDouble ("", );

				//
			} catch (Exception e) {
				Log.error(e, null);
			}
		while (false);

		// TODO Auto-generated method stub

		Log.message_time("<< FINIS <<\n");
	}

}
