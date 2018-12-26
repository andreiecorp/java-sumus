package y1812_net_distr;

public class Node {
	public int length = 0;
	public final int[] links;

	public Node(int max_links) {
		links = new int[max_links];
	}

	public void clear() {
		length = 0;
	}

	public void add_link(int link) {
		links[length++] = link;
	}
}
