package y1812_net_distr;

import team.sumus.Sys;
import team.sumus.config.Config_ini;

public class y1812_net_distr {

	public static void main(String[] args) {
		Config_ini cfg = new Config_ini(args);
		new y1812_net_distr(cfg);
	}

	// =========================================================================

	TimeLine<TimeEventNet> tim = new TimeLine<TimeEventNet>();
	Net net;
	//
	int node_number;
	int node_link;
	boolean log_req;
	boolean log_rcv;
	int node_time2process;
	int node_time2request;
	int node_time2send_block;
	//
	int countdown;
	//
	TimeEventNet evt;

	// =========================================================================

	final static String par_log = "log";
	final static String par_root = "root";
	final static String par_action = "action";
	final static String val_action_net = "net_distribution";

	public y1812_net_distr(Config_ini cfg) {
		Sys.root = cfg.get_string(par_root, ".");
		String action = cfg.get_string(par_action, val_action_net).toLowerCase();
		if (!action.equals(val_action_net)) {
			Sys.log("??? unknown action\n");
			return;
		}
		Sys.log_name(cfg.get_string(par_log, action + ".log"));
		Sys.log_time("\n>> START >> %s\n", action);
		// ---------------------------------------------------------------------
		node_number = cfg.get_int("node.number", 16);
		node_link = cfg.get_int("node.link", 12);
		log_req = cfg.get_int("log.req", 1) != 0;
		log_rcv = cfg.get_int("log.rcv", 1) != 0;
		node_time2process = cfg.get_int("node.time2process", 100);
		node_time2request = cfg.get_int("node.time2request", 100);
		node_time2send_block = cfg.get_int("node.time2send_block", 1000);
		//
		Sys.log("node.number_of = %d\n", node_number);
		//
		net = new Net(node_number, node_link);
		//
		for (int r = 0; r < 10; r++) {
			boolean ok = net.build(0);
			Sys.log("\nconstruction = %s\n", ok ? "ok" : "failed");
			if (!ok)
				continue;
			log_net(net);
			//
			net.clear_status();
			countdown = node_number;
			int x = 0; // индекс узла первоисточника
			// событие: сейчас, "принято", первоисточник, --
			tim.put(new TimeEventNet(tim.now(), 9, x, -1));
			net.nodes[x].status = 2; // состояние "приём"
			while (countdown != 0) {
				if ((evt = tim.get()) == null)
					break;
				switch (evt.code) { // выбор обработчика
				case 1:
					evt_req();
					break;
				case 9:
					evt_rdy();
					break;
				default:
				}
			}
		}
		// ---------------------------------------------------------------------
		Sys.log_time("\n<< FINIS <<\n");
		Sys.log_set(null);

	}

	/** событие "запрос соседей" */
	public void evt_req() {
		int x = evt.xnode;
		Node node = net.nodes[x];
		if (node.status != 1)
			return;
		//
		for (int i = 0; i < node.linksNumb; i++) {
			int y = node.links[i];
			Node node2 = net.nodes[y];
			if (node2.status != 9)
				continue;
			// найден соседний с блоком
			long time = Math.max(tim.now, node2.time2ready);
			time += node_time2send_block;
			node2.time2ready = time;
			time += node_time2process;
			tim.put(new TimeEventNet(time, 9, x, y));
			node.status = 2;
			return;
		}
		// не найдено - перевыпустить запрос
		tim.put(new TimeEventNet(tim.now + node_time2request, 1, x, x));
	}

	/** событие "завершение приёма" */
	public void evt_rdy() {
		int x = evt.xnode;
		Node node = net.nodes[x];
		if (node.status != 2)
			return;
		// переход в состояние "блок принят"
		node.status = 9;
		if (--countdown == 0)
			return;
		long time = tim.now;
		node.time2ready = time;
		// активация соседей для запросов
		for (int i = 0; i < node.linksNumb; i++) {
			int y = node.links[i];
			Node node2 = net.nodes[y];
			if (node2.status != 0)
				continue;
			//
			time += Sys.rand.nextInt(node_time2request) + 1;
			tim.put(new TimeEventNet(time, 1, y, y));
			node2.status = 1;
		}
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
