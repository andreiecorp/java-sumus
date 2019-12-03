package y1911_btc_collector;

import java.io.IOException;

import team.sumus.Config_ini;
import team.sumus.Sys;

public class Y1911_btc_collector {

	// =========================================================================
	public static void main(String[] args) {
		try {
			new Y1911_btc_collector(new Config_ini(args));
		} catch (IOException e) {
			e.printStackTrace();
		}
	}

	// =========================================================================
	Config_ini cfg;

	Y1911_btc_collector(Config_ini cfg) throws IOException {

		try {
			Sys.log_time("[ %s ]\n", "BTC Collector");
			Sys.log_time(">> START >>\n");


			Sys.log_time("<< FINIS <<\n");
		} finally {
			Sys.log_set(null);
		}
	}

}
