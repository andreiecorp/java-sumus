package y1812_net_distr;

import team.sumus.Sys;
import team.sumus.config.Config_ini;

public class y1812_net_distr {

	// =========================================================================
	final static String def_config = "config.ini";

	final static String par_log = "log";
	final static String par_root = "root";
	final static String par_action = "action";
	final static String val_action_net = "net_distribution";

	public static void main(String[] args) {
		//
		Config_ini cfg = new Config_ini(args);
		Sys.root = cfg.get_string(par_root, ".");
		String action = cfg.get_string(par_action, val_action_net).toLowerCase();
		//
		Sys.log_name(cfg.get_string(par_log, action + ".log"));
		//
		Sys.log("\n");
		Sys.log_time(">> START >> %s\n", action.toUpperCase());
		switch (action) {
		case val_action_net:
			net_distribution(cfg);
			break;
		default:
			Sys.log("??? unknown action\n");
		}
		Sys.log("\n");
		Sys.log_time("<< FINIS <<\n");
		Sys.log_set(null);
	}

	public static void net_distribution(Config_ini cfg) {
		int node_number = cfg.get_int("node.number", 16);
		int node_link = cfg.get_int("node.link", 12);
		//
		Sys.log("node.number_of = %d\n", node_number);
		//
		Net_SMS04 net = new Net_SMS04(node_number, node_link);
		boolean ok = net.build_mode0();
		Sys.log("construction = %s\n", ok ? "ok" : "failed");
//		net.log();
		// timeline test
		Timeline tmln = net.tmln;
		//
		tmln.add_mark(100, 1, 42);
		tmln.add_mark(110, 2, 42);
		tmln.add_mark(90, 3, 42);
		tmln.add_mark(80, 4, 42);
		tmln.log();
		tmln.take_mark();
		tmln.log();
		tmln.add_mark(100, 5, 42);
		tmln.log();
	}
}
