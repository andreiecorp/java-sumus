package y1812_net_distr;

import java.util.ArrayList;

public class TimeLine<T extends TimeEvent> {
	long now = 0;
	final ArrayList<T> events = new ArrayList<>();

	public long now() {
		return now;
	}

	/**
	 * Добавление события
	 * 
	 * @param event <b>событие</b>
	 */
	public void put(T event) {
		int i = 0;
		for (; i < events.size(); i++)
			if (event.time < events.get(i).time)
				break;
		events.add(i, event);
	}

	/**
	 * Получение очередного события. После получения, событие удаляется из очереди
	 * событий.
	 * 
	 * @return <b>событие</b>, если очередь не пуста. <b>null</b>, если очередь
	 *         пуста.
	 */
	public T get() {
		if (events.isEmpty())
			return null;
		T event = events.get(0);
		events.remove(0);
		now = event.time;
		return event;
	}

}
