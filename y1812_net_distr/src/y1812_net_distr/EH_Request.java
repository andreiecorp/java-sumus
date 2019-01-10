package y1812_net_distr;

public class EH_Request extends EH {

	@Override
	public String iden() {
		return "REQ";
	}

	@Override
	public void exec(TimeEvent evt) {
		Net net = evt.net;
		int indxNode = evt.indxNode;
		Node node = net.nodes[indxNode];
		if (node.status != 0) // пропуск неэффективных событий
			return;
		node.status = 1;
		log(evt);
		// формируем "передачу-от-инициатора"
		int indxGene = evt.indxGene;
		Node nodeGene = net.nodes[indxGene];
		net.timeline.add_event(net.eh_block, nodeGene.time2send(), indxNode, indxGene);
	}

}
