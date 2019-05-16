package team.sumus.config;

import java.io.File;

import org.apache.commons.configuration2.Configuration;
import org.apache.commons.configuration2.builder.fluent.Configurations;

import team.sumus.Sys;

public class Config_ini {
	Configuration ccfg;
	public String action;
	public String log;

	public Config_ini(String[] args) {
		this(args.length >= 1 ? args[0] : null);
	}

	public Config_ini(String fname) {
		if (fname == null || fname.length() == 0)
			fname = "config.ini";
		try {
			ccfg = (new Configurations()).properties(new File(fname));
		} catch (Exception e) {
			Sys.log_error(e, null);
		}
		
		Sys.root = get_string("root", ".");
		
		action = get_string("action", "").toLowerCase();
		log = get_string("log", "");
	}

	public String get_string(String name, String def) {
		return ccfg.getString(name, def);
	}

	public int get_int(String name, int def) {
		return ccfg.getInt(name, def);
	}

	// =========================================================================

	static String name_extend(String name, String ext) {
		if ((name == null) || (name.length() == 0))
			return "";
		return name + ext;
	}

	public class Appl {
		/** папка расположения файлов приложения */
		public String folder; //
		/** назначение приложения */
		public String action; //
		/** вариант назначения приложения */
		public String option; //
		/** лог-файл приложения */
		public String log; //

		public Appl load() {
			final String name = "appl.";
			folder = get_string(name + "folder", ".");
			action = get_string(name + "action", "");
			option = get_string(name + "option", "");
			log = get_string(name + "log", action + ".log");
			return this;
		}
	}

	/** Помощь конфигурирования цикла */
	public class Loop {
		/** начальное, минимальное значение */
		public int min;
		/** максимальное значение */
		public int max;
		/** шаг изменения */
		public int step;
		/** коэффициент изменения */
		public int quot = 1;

		public Loop load(String name) {
			name = name_extend(name,".");
			min = get_int(name + "min", min);
			max = get_int(name + "max", max);
			step = get_int(name + "step", step);
			quot = get_int(name + "quot", quot);
			//
			if (max < min)
				max = min;
			if (step < 0)
				step = 0;
			if (quot < 1)
				quot = 1;
			if (next(min) == min)
				step = 1;
			//
			return this;
		}

		public int next(int i) {
			return i * quot + step;
		}

	}

}
