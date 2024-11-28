package y2001_btc_statistics;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Hashtable;
import java.util.Set;

import com.google.gson.Gson;

import team.sumus.Sys;

public class Y2001_btc_statistics {

	public static void main(String[] args) {
		Sys.log_time(">> START >>\n");

		Config config;
		try {
			var gson = new Gson();
			var json = new String(Files.readAllBytes(Paths.get("config.json")));
			config = gson.fromJson(json, Config.class);
			//
			var address = new String(Files.readAllBytes(Paths.get(config.fname_address)));
			//
			String[] sa_address = address.split("\n");

			Hashtable<String, Integer> table = new Hashtable<String, Integer>();
			int n_max = 0;
			for (int i = config.index_first - 1; i < config.index_last; i++) {
				var key = sa_address[i];
				int n = table.getOrDefault(key, 0) + 1;
				table.put(key, n);
				if (n_max < n)
					n_max = n;
			}

			var stat = new int[n_max + 1];

			Set<String> keys = table.keySet();
			for (String key : keys) {
				int n = table.get(key);
				stat[n]++;
			}

			int i_max = stat.length - 1;
			int y_max = 0;
			int i_star = 0;

			int alpha = 1 + config.index_last - config.index_first;
			int alpha2 = alpha / 2;
			int i_med = 0;

			int sum_y_i = 0;
			int sum_y_i_i = 0;
			for (int i = 1; i <= i_max; i++) {
				int y_i = stat[i];

				if (y_max < y_i) {
					y_max = y_i;
					i_star = i;
				}
				if (sum_y_i_i < alpha2)
					i_med = i;

				if (y_i > 0) {
					sum_y_i += y_i;
					sum_y_i_i += y_i * i;
					Sys.log("[%d] %d\n", i, y_i);
				}
			}

			double K_y = 1.0 - 1.0 * alpha / (keys.size() * i_med);

			Sys.log("address %s\n", config.fname_address);
			Sys.log("range [%d ... %d]\n", config.index_first, config.index_last);
			Sys.log("unical addresses = %d\n", keys.size());
			Sys.log("i_max = %d\n", i_max);

			Sys.log("sum y(i)*i = %d\n", sum_y_i_i);
			Sys.log("sum y(i) = %d\n", sum_y_i);

			Sys.log("Alpha (number of blocks) = %d\n", alpha);
			Sys.log("K_y = %1.4f\n", K_y);

			Sys.log("i_med = %d\n", i_med);

// 			double i_Med = 1.0 * i_med / n; Sys.log("i_medium = %1.2f\n", i_Med);

		} catch (IOException e) {
			e.printStackTrace();
		}

		Sys.log_time("<< FINISH <<\n");
	}

}
