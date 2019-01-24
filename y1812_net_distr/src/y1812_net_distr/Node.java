package y1812_net_distr;

public class Node {

	/** состояние узла */
	public int status;

	/** сопряжённые узлы */
	public final int[] links;
	public int linksNumb;

	public Node(int maxLinks) {
		links = new int[maxLinks];
		clear();
	}

	/**
	 * Очистка узла.
	 */
	public void clear() {
		status = 0;
		linksNumb = 0;
	}

	public void add(int j) {
		links[linksNumb++] = j;
	}

}
