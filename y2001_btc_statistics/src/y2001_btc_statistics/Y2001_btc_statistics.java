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
			Sys.log("address %s\n", config.fname_address);
//			Sys.log("value   %s\n", config.fname_value);
			Sys.log("range [%d ... %d]\n", config.index_first, config.index_last);
			//
			var address = new String(Files.readAllBytes(Paths.get(config.fname_address)));
//			var value = new String(Files.readAllBytes(Paths.get(config.fname_value)));
			//
			String[] sa_address = address.split("\n");
//			String[] sa_value = value.split("\n");

//			Sys.log("addresses = %d\n", sa_address.length);
//			Sys.log("values = %d\n", sa_value.length);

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
			Sys.log("unical addresses = %d\n", keys.size());
			for (String key : keys) {
				int n = table.get(key);
				stat[n]++;
			}

			for (int i = 0; i < stat.length; i++)
				if (stat[i] > 0) {
					Sys.log("[%d] %d\n", i, stat[i]);
				}

		} catch (IOException e) {
			e.printStackTrace();
		}

		Sys.log_time("<< FINISH <<\n");
	}

}
