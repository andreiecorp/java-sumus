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

			cfg.set_section("action");
			long seed = cfg.get_long("seed", 0);
			int max_level = cfg.get_int("max_level", 8);
			int baskets = cfg.get_int("baskets", 0x100);
			long count = cfg.get_long("count", 100);
			Sys.log("max level: %d\nbaskets: %d\ncount: %d\n", max_level, baskets, count);

			Sys.rand.setSeed(seed);
			int max = max_level + 1;

			long[] s1 = new long[max];
			long[] s2 = new long[max];

			int[] a = new int[baskets];
			for (int i = 0; i < count; i++) {
				// раунд
				Arrays.fill(a, 0);
				int n = 0; // количество элементов для достижения порога
				int level = 0;
				while (level < max_level) {
					n++;
					int x = Sys.rand.nextInt(baskets);
					int y = ++a[x];
					if (level < y) {
						level = y;
						s1[level] += n;
						s2[level] += n * n;
					}
				}
			}

			// вывод результатов
			Sys.log("level\tM0\tSi\n");
			double R = count;
			double[] M0 = new double[max];
			double[] Dx = new double[max];
			double[] Si = new double[max];
			for (int k = 1; k < max; k++) {
				M0[k] = s1[k] / R;
				Dx[k] = s2[k] / R - M0[k] * M0[k];
				Si[k] = Math.sqrt(Dx[k]);
				Sys.log("%d\t%.6e\t%.6e\n", k, M0[k], Dx[k]);
			}

			Sys.log_time("<< FINIS <<\n");
		} finally {
			Sys.log_set(null);
		}
	}

}
