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
		Config_ini cfg = new Config_ini(args);
		new y1812_net_distr(cfg);
	}

	public y1812_net_distr(Config_ini cfg) {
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

	public void net_distribution(Config_ini cfg) {
		int node_number = cfg.get_int("node.number", 16);
		int node_link = cfg.get_int("node.link", 12);
		//
		Sys.log("node.number_of = %d\n", node_number);
		//
		boolean net_eh_request_do_log = cfg.get_int("log.req", 1) != 0;
		boolean net_eh_block_do_log = cfg.get_int("log.rcv", 1) != 0;
		int time2process = cfg.get_int("node.time2process", 100);
		int time2request = cfg.get_int("node.time2request", 100);
		int time2send_block = cfg.get_int("node.time2send_block", 1000);
		//
		Net net = new Net(node_number, node_link);
		TimeLine<TimeEventNet> tim = new TimeLine<TimeEventNet> ();

		for (int r = 0; r < 10; r++) {
			boolean ok = net.build(0);
			Sys.log("\nconstruction = %s\n", ok ? "ok" : "failed");
			log_net(net);

			tim.put(new TimeEventNet(tim.now(), 1, 0, 0));
			TimeEventNet evt;
			while ((evt = tim.get()) != null) {
				// обработка события
				int code = evt.code;
				Node node = net.nodes[evt.xnode];
				Node gene = net.nodes[evt.xgene];
				
			}
		}

		/*
		 * O_Net net = new O_Net(node_number, node_link);
		 * 
		 * boolean ok = net.build_mode0(); Sys.log("construction = %s\n", ok ? "ok" :
		 * "failed");
		 * 
		 * net.eh_request.do_log = cfg.get_int("log.req", 1) != 0; 
		 * net.eh_block.do_log = cfg.get_int("log.rcv", 1) != 0; 
		   int time2process = cfg.get_int("node.time2process", 100); 
		   int time2request =		 * cfg.get_int("node.time2request", 100); 
		 * int time2send_block =		 * cfg.get_int("node.time2send_block", 1000); 
		 * 
		 * for (O_Node node : net.nodes) {
		 * node.time2send = 0; node.time2process = time2process; node.time2request =
		 * time2request; node.time2send_block = time2send_block; }
		 * 
		 * // net.timeline.add_event(net.eh_block, 1, 0, -1); net.timeline.exec();
		 */
	}

	public void log_net(Net net) {
		Sys.log("--------------------------------\n");
		Sys.log("Net contents, nodes number = %d\n", net.nodes.length);
		Sys.log("[node_index], links/vacant : link0, link1, ... \n");
		for (int i = 0; i < net.nodes.length; i++) {
			Node node = net.nodes[i];
			Sys.log("[%d], %d : ", i, node.linksNumb);
			for (int k = 0; k < node.linksNumb; k++) {
				if (k > 0)
					Sys.log(", ");
				Sys.log("%d", node.links[k]);
			}
			Sys.log("\n");
		}
	}

}
