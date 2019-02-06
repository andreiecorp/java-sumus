package y1812_net_distr;

public class TimeEventNet extends TimeEvent {

	/** код обработчика события */
	public final int code;

	/** индекс узла выполнения события события */
	public final int xnode;

	/** индекс узла выполнения вызвавшего событие */
	public final int ynode;

	/**
	 * Построение события
	 * 
	 * @param time  актуальный момент выполнения
	 * @param code  код события
	 * @param xnode индекс узла выполнения события
	 * @param ynode индекс узла вызвавшего событие
	 */
	public TimeEventNet(long time, int code, int xnode, int ynode) {
		super(time);
		//
		this.code = code;
		this.xnode = xnode;
		this.ynode = ynode;
	}

}
