package y1812_net_distr;

import java.util.Random;

import team.sumus.Sys;

public class Net {
	/** временная последовательность событий */
	public final Timeline tmln = new Timeline();

	/** узлы сети */
	public final Node[] nodes;

	public class Node {
		public int length = 0;
		public final int[] links;

		/** состояние узла */
		public int stat;

		public Node(int max_links) {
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
	}

	public Net(int node_number, int max_links) {
		nodes = new Node[node_number];
		for (int i = 0; i < nodes.length; i++)
			nodes[i] = new Node(max_links);
	}

	/** очистить топологию сети */
	public void clear_links() {
		for (Node node : nodes)
			node.length = 0;
	}

	/** очистить состояние узлов сети */
	public void clear_net_status() {
		for (Node node : nodes)
			node.stat = 0;
	}

	/**
	 * проверка "связности" результата
	 * @return признак "связности" результата
	 */
	public boolean check_connectivity() {
		clear_net_status();
		nodes[0].stat = 1;
		//
		boolean not_finished;
		do {
			not_finished = false;
			for (Node node : nodes) {
				if (node.stat == 1) {
					node.stat = 2;
					for (int i = 0; i < node.length; i++) {
						Node node_adjacent = nodes[node.links[i]];
						if (node_adjacent.stat == 0) {
							node_adjacent.stat = 1;
							not_finished = true;
						}
					}
				}
			}
		} while (not_finished);
		// проверить прохождение по всем узлам
		for (Node node : nodes) {
			if (node.stat == 0)
				return false;
		}
		return true;
	}

	/**
	 * особое перечисление "вверх", исключая указанное значение и ограниченное
	 * сверху
	 * 
	 * @param j       "предыдущее" значение
	 * @param exclude "новое" значение не д.б. равно
	 * @param limit   "новое" значение д.б. меньше
	 * @return "новое" значение
	 */
	int next(int j, int exclude, int limit) {
		while (true) {
			j++;
			if (j == exclude)
				continue;
			if (j < limit)
				return j;
			j = -1;
		}
	}

	Random rnd = new Random(42); // seed

	/**
	 * Построение графа по методу "хаос", с максимальным использованием связей.
	 * 
	 * @return признак "связности" результата
	 */
	public boolean build_mode0() {

		// 1. очистка
		for (Node node : nodes)
			node.length = 0;

		// 2. построение
		boolean was_action = true;
		while (was_action) {
			was_action = false;
			// проход по всем "вакантным" узлам
			for (int i = 0; i < nodes.length; i++) {
				if (nodes[i].vacant() == 0)
					continue;
				// найти "случайный" сопрягаемый узел
				boolean j_found = false;
				int j = rnd.nextInt(nodes.length);
				for (int k = nodes.length - 2; k >= 0; k--) {
					j = next(j, i, nodes.length); // гарантировать несовпадение и предел
					if (nodes[i].find_link(j) >= 0) // уже есть связь?
						continue;
					if (nodes[j].vacant() == 0) // сопрягаемый имеет "вакансии"?
						continue;
					j_found = true;
					break;
				}
				//
				if (!j_found)
					continue;
				// сопряжение
				was_action = true;
				nodes[i].add_link(j);
				nodes[j].add_link(i);
			}
		}

		// 4. проверка связности
		boolean ok = check_connectivity();

		// 5. декоративная сортировка
		for (Node node : nodes)
			Sys.sort(node.links, node.length);

		return ok;
	}

	public void log() {
		Sys.log("\n--------------------------------\n");
		Sys.log("Net contents, nodes number = %d\n", nodes.length);
		Sys.log("[node_index], links/vacant : link0, link1, ... \n", nodes.length);
		for (int i = 0; i < nodes.length; i++) {
			Node node = nodes[i];
			Sys.log("[%d], %d/%d : ", i, node.length, node.vacant());
			for (int k = 0; k < node.length; k++) {
				if (k > 0)
					Sys.log(", ");
				Sys.log("%d", node.links[k]);
			}
			Sys.log("\n");
		}
	}

}
