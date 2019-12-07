package btc_index;

import java.io.File;

import org.apache.commons.configuration2.Configuration;
import org.apache.commons.configuration2.builder.fluent.Configurations;

import tk.clive.Sys;

public class A_Btx {

	static final String parname_action = "action";
	static final String action_build = "build";
	static final String action_collect_phi = "collect_phi";
	static final String action_histogram = "histogram";

	public static void main(String[] args) {
		Sys.log_time(">> START >>\n");
		String fname_config = args.length >= 1 ? args[0] : "config.ini";
		try {
			Configuration config = (new Configurations()).properties(new File(fname_config));
			String action = config.getString(parname_action, "");
			//
			Btx.setup(config);
			//
			switch (action.toLowerCase()) {
			case action_build:
				BtxBase.build(config);
				break;

			case action_collect_phi:
				Btx.collect_phi(config);
				break;

			case action_histogram:
				Btx.histogram(config);
				break;

			default:
				Sys.log("no action selected. available actions:\n  action = %s\n  action = %s\n  action = %s\n",
						action_build, action_collect_phi, action_histogram);
			}

		} catch (Exception e) {
			Sys.log_fail(e, null);
		}
		Sys.log_time("<< FINIS <<\n");
	}

}
