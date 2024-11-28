package y1906_prob_basket;

import java.io.IOException;
import java.util.Arrays;

import team.sumus.Config_ini;
import team.sumus.Sys;

public class Y1906_prob_basket {

	public static void main(String[] args) {
		try {
			new Y1906_prob_basket(new Config_ini(args));
		} catch (IOException e) {
			e.printStackTrace();
		}
	}

	Config_ini cfg;

	Y1906_prob_basket(Config_ini cfg) throws IOException {
		this.cfg = cfg;

		cfg.set_section("appl");
		String appl = cfg.get_string("name", "appl");
		Sys.root = cfg.get_string("root", ".");
		Sys.log_name(cfg.get_string("log", appl + ".log"));

		try {
			Sys.log_time("[ %s ]\n", appl);
			Sys.log_time(">> START >>\n");

			String profile = cfg.get_string("profile", "");
			cfg.set_profile(profile);
			cfg.set_section(null);

			long seed = cfg.get_long("random_seed", 0);
			int baskets_count = cfg.get_int("baskets_count", 0x100);
			int basket_level = cfg.get_int("basket_level", 8);
			long noi = cfg.get_long("noi", 100);
			int histogram_steps = cfg.get_int("histogram_steps", 100);
			Sys.log("\nbasket_level: %d\nbaskets_count: %d\nnoi: %d\nhistogram_steps: %d\n\n", basket_level,
					baskets_count, noi, histogram_steps);

			Sys.rand.setSeed(seed);

			int[] baskets = new int[baskets_count];
			long[] accum_m0 = new long[basket_level];
			long[] accum_dx = new long[basket_level];
			long[][] histogram = new long[basket_level][histogram_steps];

			for (int lap = 0; lap < noi; lap++) { // раунд
				Arrays.fill(baskets, 0); // очистим корзинки
				int z = 1;
				for (int cast = 1;; cast++) {
					int x = Sys.rand.nextInt(baskets_count);
					int y = ++baskets[x];
					if (z < y) {
						int k = (z = y) - 2;
						// статистика
						accum_m0[k] += cast;
						accum_dx[k] += cast * cast;

						// гистограмма
						long[] hist = histogram[k];

						int lvl = k + 1; // объем корзины в момент переполнения
						int vlm = lvl * baskets_count; // объём таблицы
						double fln = 1.0 * cast / vlm; // заполненность на момент переполнения
						int idx = (int) Math.round(histogram_steps * fln - 0.5);
						if (idx < 0)
							idx = 0;
						if (idx >= hist.length)
							idx = hist.length - 1;
						hist[idx]++;

						//
						if (++k >= basket_level)
							break;
					}
				}
			}

			// вывод результатов
			Sys.log("level\tcntr\tM0[%%]\tSi[%%]\n");
			double R = noi;

			for (int k = 0; k < basket_level; k++) {
				double M0 = accum_m0[k] / R;
				double Dx = accum_dx[k] / R - M0 * M0;
				double Si = Math.sqrt(Dx);
				// объём = уровень корзины до переполнения * количество корзин
				// заполненность = количество до достижения / объём
				int lvl = k + 1;
				int vlm = lvl * baskets_count;
				double VF = 100.0 / vlm; // фактор 1% = 100 / объём
				double ML = VF * M0; // заполненность
				double SL = VF * Si; // СКО заполненности

//				Sys.log("%d\t%d\t%.2f\t%.2f", lvl, vlm, ML, SL);

				long[] hist = histogram[k];
				long accu = 0;
				for (int j = 0; j < hist.length; j++) {
					accu += hist[j];
					double fln = 1.0 * accu / noi;
					Sys.log("\t%.2f", fln);
				}

				Sys.log("\n");
			}

			Sys.log_time("<< FINIS <<\n");
		} finally {
			Sys.log_set(null);
		}
	}

}
