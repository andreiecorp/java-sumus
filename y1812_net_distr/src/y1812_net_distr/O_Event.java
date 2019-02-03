package y1812_net_distr;

public class O_Event {
	/** корневой объект */
	public final O_Net net;

	/** актуальный момент выполнения */
	public final long time;

	/** индекс узла выполнения события события */
	public final int indxNode;

	/** индекс узла, создавшего событие */
	public final int indxGene;

	/** обработчик события */
	public final OH_ handler;

	/**
	 * Построение события
	 * 
	 * @param handler объект - обработчик события
	 * @param time    актуальный момент выполнения
	 * @param indxNode    индекс узла выполнения события
	 * @param indxGene    индекс узла, создавшего событие
	 */
	public O_Event(O_Net net, OH_ handler, long time, int indxNode, int indxGene) {
		this.net = net;
		this.handler = handler;
		this.time = time;
		this.indxNode = indxNode;
		this.indxGene = indxGene;
	}
}
