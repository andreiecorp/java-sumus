package y1812_net_distr;

import team.sumus.Sys;

/**
 * Прототип обработчика события. Можно иметь один обработчик для нескольких
 * однотипных событий
 */
public abstract class OH_ {

	/** Описание события (для логирования) */
	public abstract String iden();

	/** обработчик события */
	public abstract void exec(O_Event evt);

	public boolean do_log = false;

	void log(O_Event evt) {
		if (do_log)
			Sys.log("%d : node [%d] from [%d] '%s'\n", evt.time, evt.indxNode, evt.indxGene, evt.handler.iden());
	}
}
