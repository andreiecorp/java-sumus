package y1812_net_distr;

import team.sumus.Sys;
import team.sumus.config.Config_ini;

public class y1812_net_distr {

	public static void main(String[] args) {
		Config_ini cfg = new Config_ini(args);
		new y1812_net_distr(cfg);
	}

	// =========================================================================

	TimeLine<TimeEventNet> tim = new TimeLine<>();
	Net net;
	int distribution_model;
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
		String action = cfg.get_string("action", "?").toLowerCase();
		if (!action.equals("net_distribution")) {
			Sys.log("??? unknown action\n");
			return;
		}
		//
		int net_model = cfg.get_int("net.model", 0);
		String desc_net_model = "";
		switch (net_model) {
		case 0:
			desc_net_model = "CHAOS";
			break;
		default:
			Sys.log_error(null, "unknown net.model = %d\n", net_model);
		}
		//
		distribution_model = cfg.get_int("distribution.model", 0);
		String desc_distribution_model = "";
		switch (distribution_model) {
		case 0:
			desc_distribution_model = "First node lock";
			break;
		case 1:
			desc_distribution_model = "First block lock";
			break;
		default:
			Sys.log_error(null, "unknown .model = %d\n", distribution_model);
		}
		//
		Sys.log_name(cfg.get_string("log", action + ".log"));
		Sys.log_time("\n>> START >> %s\n", action);
		// ---------------------------------------------------------------------
		node_time2process = cfg.get_int("node.time2process", 100);
		node_time2request = cfg.get_int("node.time2request", 100);
		node_time2send_block = cfg.get_int("node.time2send_block", 1000);
		//
		int lap_itteratons = cfg.get_int("lap.iteratons", 1);

		Config_ini.Loop nnumb = cfg.new Loop();
		Config_ini.Loop nlink = cfg.new Loop();
		nnumb.min = 10;
		nlink.min = 4;
		nnumb.load("node.number");
		nlink.load("node.links");
		//
		Sys.log("net.model = %d '%s', distribution.model = %d '%s'\n", net_model, desc_net_model, distribution_model,
				desc_distribution_model);
		//
		Sys.log("\t\tnodes\tlinks\ttime\n");
		for (int nnod = nnumb.min; nnod <= nnumb.max; nnod = nnumb.next(nnod))
			for (int nlnk = nlink.min; nlnk <= nlink.max; nlnk = nlink.next(nlnk)) {
				net = new Net(nnod, nlnk);
				int itrcnt = 0;
				long itrtim = 0;
				for (int itr = 0; itr < lap_itteratons; itr++) {
					// построим "новую" сеть
					if (!net.build(net_model))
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

	/** событие "запрос соседей наличие блока" */
	public void evt_req() {
		int x = evt.xnode;
		Node node = net.nodes[x];
		if (node.status != 1)
			return;
		//
		switch (distribution_model) {
		case 0: {
			int y = evt.ynode;
			Node node2 = net.nodes[y];
			// найден, запросим выполнение
			long time = Math.max(tim.now, node2.time2ready);
			time += node_time2send_block;
			node2.time2ready = time;
			// выставим завершение
			time += node_time2process;
			tim.put(new TimeEventNet(time, 9, x, y));
			node.status = 2;
			return;
		}

		case 1: {
			int y = evt.ynode;
			Node node2 = net.nodes[y];
			// найден, проверим готовность
			if (tim.now < node2.time2ready) {
				// не готов, перевыпуск запроса
				tim.put(new TimeEventNet(tim.now + node_time2request, 1, x, y));
				return;
			}
			// готов, запросим выполнение
			long time = tim.now + node_time2send_block;
			node2.time2ready = time;
			// выставим завершение
			time += node_time2process;
			tim.put(new TimeEventNet(time, 9, x, y));
			node.status = 2;
			return;
		}

		default:
			Sys.log_error(null, "unknown distribution.model = %d\n", distribution_model);
		}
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
