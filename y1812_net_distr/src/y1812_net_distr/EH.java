package y1812_net_distr;

import team.sumus.Sys;

/**
 * Прототип обработчика события. Можно иметь один обработчик для нескольких
 * однотипных событий
 */
public abstract class EH {

	/** Описание события (для логирования) */
	public abstract String iden();

	/** обработчик события */
	public abstract void exec(TimeEvent evt);

	public boolean do_log = false;

	void log(TimeEvent evt) {
		if (do_log)
			Sys.log("%d : node [%d] from [%d] '%s'\n", evt.time, evt.indxNode, evt.indxGene, evt.handler.iden());
	}
}
