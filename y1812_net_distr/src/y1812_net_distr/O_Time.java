package y1812_net_distr;

import java.util.ArrayList;

import team.sumus.Sys;

public class O_Time {
	// ---------------------------------------------------------
	long now_time = 0;

	public final O_Net net;
	final ArrayList<O_Event> line;

	// ---------------------------------------------------------
	public O_Time(O_Net net) {
		this.net = net;
		line = new ArrayList<>();
	}

	public void clear() {
		now_time = 0;
		line.clear();
	}

	/**
	 * Построение события и добавление его в Timeline
	 * 
	 * @param handler объект - обработчик события
	 * @param delay   задержка выполнения события
	 * @param node    индекс узла выполнения события
	 * @param acti    индекс узла, создавшего событие
	 */
	public void add_event(OH_ handler, long delay, int node, int acti) {
		O_Event event = new O_Event(net, handler, now_time + delay, node, acti);
		int i = 0;
		for (; i < line.size(); i++)
			if (line.get(i).time > event.time)
				break;
		line.add(i, event);
	}

	public void exec() {
		net.clear_net_status();
		net.status = net.nodes.length;
		//
		while (!line.isEmpty() && (net.status > 0)) {
			O_Event evt = line.get(0);
			line.remove(0);
			now_time = evt.time;
			evt.handler.exec(evt);
		}
		Sys.log("\n");
		Sys.log("                    |--|--|--|--|--|--|--|\n");
		Sys.log("distribution time = %d\n", now_time);
	}

}
