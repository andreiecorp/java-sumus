package y1812_net_distr;

public class Node {

	/** состояние узла */
	public int status;

	public long time2ready;

	/** сопряжённые узлы */
	public final int[] links;
	public int linksNumb;

	public Node(int maxLinks) {
		links = new int[maxLinks];
		status = 0;
		time2ready = 0;
		linksNumb = 0;
	}

	public void add(int j) {
		links[linksNumb++] = j;
	}

}
