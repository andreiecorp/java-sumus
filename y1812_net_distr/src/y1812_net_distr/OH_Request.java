package y1812_net_distr;

public class OH_Request extends OH_ {

	@Override
	public String iden() {
		return "REQ";
	}

	@Override
	public void exec(O_Event evt) {
		O_Net net = evt.net;
		int indxNode = evt.indxNode;
		O_Node node = net.nodes[indxNode];
		if (node.status != 0) // пропуск неэффективных событий
			return;
		node.status = 1;
		log(evt);
		// формируем "передачу-от-инициатора"
		int indxGene = evt.indxGene;
		O_Node nodeGene = net.nodes[indxGene];
		net.timeline.add_event(net.eh_block, nodeGene.time2send(), indxNode, indxGene);
	}

}
