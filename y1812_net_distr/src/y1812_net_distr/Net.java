package y1812_net_distr;

import java.util.Arrays;

import team.sumus.Sys;

/**
 * Граф "сеть": массив узлов со связями.
 */
public class Net {
	/** узлы сети */
	public final Node[] nodes;

	/**
	 * Создание "пустой" сети
	 * 
	 * @param numNodes количество узлов
	 * @param maxLinks макс.количество связей на узел
	 */
	public Net(int numNodes, int maxLinks) {
		nodes = new Node[numNodes];
		for (int i = 0; i < nodes.length; i++)
			nodes[i] = new Node(maxLinks);
	}

	/** Очистка сети. */
	public void clear_status() {
		for (Node node : nodes)
			node.status = 0;
	}

	/**
	 * проверка "связности" результата
	 * 
	 * @return признак "связности" результата
	 */
	public boolean connectivity() {
		clear_status();
		//
		nodes[0].status = 1;
		int count_nodes = nodes.length - 1;
		//
		boolean was_action = true;
		while (was_action) {
			was_action = false;
			// провести сканирование всех узлов
			for (Node node : nodes) {
				if (node.status != 1)
					continue;
				// узел в состоянии
				node.status = 2;
				for (int i = 0; i < node.linksNumb; i++) {
					int y = node.links[i];
					Node node2 = nodes[y];
					if (node2.status != 0)
						continue;
					// проверить количество пройденных узлов
					if (--count_nodes <= 0)
						return true;
					// указать, что узел пройден
					node2.status = 1;
					was_action = true;
				}
			}
		}
		return false;
	}

	/**
	 * Построение графа по методу "хаос", с максимальным использованием связей.
	 * 
	 * @param mode режим построения. <b>0</b> "хаос", с максимальным использованием
	 *             связей. Других режимов нет.
	 * @return признак "связности" мети.
	 */
	public boolean build(int mode) {
		if (mode != 0)
			Sys.log_error(null, "%d = unknown net.model\n", mode);

		clear_status();
		int nodes_size = nodes.length;

		// 2. построение
		boolean was_action = true;
		while (was_action) {
			was_action = false;
			// проход по всем "вакантным" узлам
			for (int i = 0; i < nodes_size; i++) {
				Node node = nodes[i];
				if (node.linksNumb >= node.links.length)
					continue;

				// найти "случайный" сопрягаемый узел
				int j = team.sumus.Sys.rand.nextInt(nodes_size);
				//
				for (int k = nodes_size - 2; k >= 0; k--) {
					// "следующий" номер, кроме i
					while (true) {
						j++;
						if (j == i)
							continue;
						if (j < nodes_size)
							break;
						j = -1;
					}

					// уже есть связь?
					boolean already_linked = false;
					for (Integer m : node.links)
						if (j == m) {
							already_linked = true;
							break;
						}
					if (already_linked)
						continue;

					// сопрягаемый имеет "вакансии"?
					Node nodej = nodes[j];
					if (nodej.linksNumb >= nodej.links.length)
						continue;

					// сопряжение
					was_action = true;
					node.add(j);
					nodej.add(i);
					break;
				}
			}
		}

		// 5. декоративная сортировка (нужно устранить лишние ячейки из сортировки)
		for (Node node : nodes) {
			// заполнение остатка массива
			for (int i = node.linksNumb; i < node.links.length; i++)
				node.links[i] = nodes.length;
			// сортировка
			Arrays.sort(node.links);
		}

		return connectivity();
	}

}
