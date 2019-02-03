package y1812_net_distr;

import team.sumus.Sys;

public class O_Node {
	public int length = 0;
	public final int[] links;

	/** состояние узла */
	public int status;

	// ---------------------------------------------------------
	public O_Node(int max_links) {
		links = new int[max_links];
	}

	public void add_link(int link) {
		links[length++] = link;
	}

	public int vacant() {
		return links.length - length;
	}

	public int find_link(int link) {
		for (int i = 0; i < length; i++)
			if (links[i] == link)
				return i;
		return -1;
	}

	// ---------------------------------------------------------
	public int time2send;

	/** @return время до завершения передачи запрошенных блоков */
	public int time2send() {
		time2send += time2send_block(); 
		return time2send;
	}
	
	//
	public int time2process;

	/** @return время до завершения обработки полученного блока */
	public int time2process() {
		return time2process;
	}

	//
	public int time2request;
	
	/** @return время до выдачи запроса блока (поллинг) */
	public int time2request() {
		return Sys.rand.nextInt(time2request);
	}
	
	//
	public int time2send_block;
	
	public int time2send_block() {
		return time2send_block;
	}
	
}
