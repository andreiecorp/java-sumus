package y1812_net_distr;

/** Обработчик события "блок получен" */
public class OH_Block extends OH_ {

	@Override
	public String iden() {
		return "BLK";
	}

	@Override
	public void exec(O_Event evt) {
		O_Net net = evt.net;
		int indxNode = evt.indxNode;
		O_Node node = net.nodes[indxNode];
		if (node.status == 2) // пропуск неэффективных событий
			return;
		node.status = 2;
		log(evt);
		// проверим, завершился ли процесс сети
		if (--net.status <= 0)
			return;
		// "очередь" раздачи блока свободна
		node.time2send = 0;
		// размещение "успешных" запросов к этому узлу
		O_Time timeline = net.timeline;
		for (int i = 0; i < node.length; i++) {
			int indxNext = node.links[i];
			O_Node nodeNext = evt.net.nodes[indxNext];
			if (nodeNext.status != 0)
				continue;
			timeline.add_event(net.eh_request, node.time2request(), indxNext, indxNode);
		}
	}

}
