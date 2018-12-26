package y1812_net_distr;

import java.util.ArrayList;

import team.sumus.Sys;

public class Timeline {
	public class Mark {
		public final long time;
		public final int indx;
		public final int code;

		public Mark(long time, int indx, int code) {
			this.time = time;
			this.indx = indx;
			this.code = code;
		}
	}

	ArrayList<Mark> line = new ArrayList<>();

	long now_time = 0;

	public void add_mark(long delay, int indx, int code) {
		Mark mark = new Mark(now_time + delay, indx, code);
		int i = 0;
		for (; i < line.size(); i++)
			if (line.get(i).time > mark.time)
				break;
		line.add(i, mark);
	}

	public Mark take_mark() {
		if (line.isEmpty())
			return null;
		Mark mark = line.get(0);
		line.remove(0);
		now_time = mark.time;
		return mark;
	}

	public void log() {
		Sys.log("\n--------------------------------\n");
		Sys.log("Timeline contents, marks number = %d, now time = %d\n", line.size(), now_time);
		Sys.log("[mark_index], time, node_index, node_action_code\n");
		for (int i = 0; i < line.size(); i++) {
			Mark mark = line.get(i);
			Sys.log("[%d],  %d,  %d,  %d\n", i, mark.time, mark.indx, mark.code);
		}
	}
}
