package y1812_net_distr;

import team.sumus.Sys;
import team.sumus.config.CfgLoop;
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
	int node_time2process;
	int node_time2request;
	int node_time2send_block;
	//
	int countdown;
	TimeEventNet evt;
	// =========================================================================

	public y1812_net_distr(Config_ini cfg) {
		Sys.root = cfg.get_string("root", ".");
		String action = cfg.get_string("action", "").toLowerCase();
		if (!action.equals("net_distribution")) {
			Sys.log("??? unknown action\n");
			return;
		}
		Sys.log_name(cfg.get_string("log", action + ".log"));
		Sys.log_time("\n>> START >> %s\n", action);
		// ---------------------------------------------------------------------
		node_time2process = cfg.get_int("node.time2process", 100);
		node_time2request = cfg.get_int("node.time2request", 100);
		node_time2send_block = cfg.get_int("node.time2send_block", 1000);
		//
		int lap_itteratons = cfg.get_int("lap.itteratons", 1);

		CfgLoop nnumb = new CfgLoop();
		CfgLoop nlink = new CfgLoop();
		nnumb.min = 10;
		nlink.min = 4;
		nnumb.load(cfg, "node.number");
		nlink.load(cfg, "node.links");
		//
		//
		Sys.log("\t\tnodes\tlinks\ttime\n");
		for (int nnod = nnumb.min; nnod <= nnumb.max; nnod = nnumb.next(nnod))
			for (int nlnk = nlink.min; nlnk <= nlink.max; nlnk = nlink.next(nlnk)) {
				net = new Net(nnod, nlnk);
				int itrcnt = 0;
				long itrtim = 0;
				for (int itr = 0; itr < lap_itteratons; itr++) {
					// построим "новую" сеть
					if (!net.build(0))
						continue;
					// подготовка
					itrcnt++;
					tim.events.clear();
					tim.now = 0;
					net.clear_status();
					countdown = nnod;
					// запустим распространение
					int x = 0; // индекс узла первоисточника
					// событие: сейчас, "принято", первоисточник, --
					tim.put(new TimeEventNet(tim.now(), 9, x, -1));
					net.nodes[x].status = 2; // состояние "приём"
					//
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
					itrtim += tim.now;
				}
				// подсчет среднего времени
				double lapTime = itrtim;
				lapTime = itrcnt > 0 ? lapTime / itrcnt : -1;
				Sys.log_time("\t%d\t%d\t%.1f\n", nnod, nlnk, lapTime);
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
		int y = evt.ynode;
		Node node2 = net.nodes[y];
		if (node2.status != 9)
			return;
		long time = Math.max(tim.now, node2.time2ready);
		time += node_time2send_block;
		node2.time2ready = time;
		//
		time += node_time2process;
		tim.put(new TimeEventNet(time, 9, x, y));
		node.status = 2;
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
			tim.put(new TimeEventNet(time, 1, y, x));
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
