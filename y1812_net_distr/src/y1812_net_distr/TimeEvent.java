package y1812_net_distr;

public class TimeEvent {
	/** корневой объект */
	public final Net net;

	/** актуальный момент выполнения */
	public final long time;

	/** индекс узла выполнения события события */
	public final int indxNode;

	/** индекс узла, создавшего событие */
	public final int indxGene;

	/** обработчик события */
	public final EH handler;

	/**
	 * Построение события
	 * 
	 * @param handler объект - обработчик события
	 * @param time    актуальный момент выполнения
	 * @param indxNode    индекс узла выполнения события
	 * @param indxGene    индекс узла, создавшего событие
	 */
	public TimeEvent(Net net, EH handler, long time, int indxNode, int indxGene) {
		this.net = net;
		this.handler = handler;
		this.time = time;
		this.indxNode = indxNode;
		this.indxGene = indxGene;
	}
}
