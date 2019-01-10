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
		Net net = new Net(node_number, node_link);

		boolean ok = net.build_mode0();
		Sys.log("construction = %s\n", ok ? "ok" : "failed");

		net.eh_request.do_log = cfg.get_int("log.req", 1) != 0;
		net.eh_block.do_log = cfg.get_int("log.rcv", 1) != 0;
		//
		int time2process = cfg.get_int("node.time2process", 100);
		int time2request = cfg.get_int("node.time2request", 100);
		int time2send_block = cfg.get_int("node.time2send_block", 1000);
		for (Node node : net.nodes) {
			node.time2send = 0;
			node.time2process = time2process;
			node.time2request = time2request;
			node.time2send_block = time2send_block;
		}

		//
		net.timeline.add_event(net.eh_block, 1, 0, -1);
		net.timeline.exec();
	}
}
