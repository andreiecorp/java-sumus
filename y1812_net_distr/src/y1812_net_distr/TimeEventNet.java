package y1812_net_distr;

public class TimeEventNet extends TimeEvent {

	/** код обработчика события */
	public int code;

	/** индекс узла выполнения события события */
	public int xnode;

	/** индекс узла, создавшего событие */
	public int xgene;

	/**
	 * Построение события
	 * 
	 * @param time  актуальный момент выполнения
	 * @param code  код события
	 * @param xnode индекс узла выполнения события
	 * @param xgene индекс узла, создавшего событие
	 */
	public TimeEventNet(long time, int code, int xnode, int xgene) {
		this.time = time;
		//
		this.code = code;
		this.xnode = xnode;
		this.xgene = xgene;
	}

	public long time() {
		return time;
	}

}
