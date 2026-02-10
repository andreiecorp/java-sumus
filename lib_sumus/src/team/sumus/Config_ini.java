package team.sumus;

import java.io.File;

import org.apache.commons.configuration2.Configuration;
import org.apache.commons.configuration2.builder.fluent.Configurations;

public class Config_ini {
	// config file name
	public final static String DEF_CONFIG = "config.ini";

	// sections
	public final static String SECT_APPL = "appl";
	public final static String SECT_DATA = "data";

	// params APPL
//	public final static String PARAM_NAME = "name";
	public final static String PARAM_CONF = "conf";
	public final static String PARAM_ROOT = "root";
	public final static String PARAM_LOG = "log";

	// param suffix LOOP
	public final static String X_MIN = "min";
	public final static String X_MAX = "max";
	public final static String X_STEP = "step";
	public final static String X_QUOT = "quot";

	//
	Configuration ccfg;
	String prof = "";
	String sect = "";

	public Config_ini(String[] args) {
		this(args.length >= 1 ? args[0] : null);
	}

	public Config_ini(String fname) {
		if (fname == null || fname.length() == 0)
			fname = DEF_CONFIG;
		try {
			ccfg = (new Configurations()).properties(new File(fname));
		} catch (Exception e) {
			Sys.log_error(e, null);
		}
	}

	String sname(String s) {
		return (s == null || s == "") ? "" : s + ".";
	}

	public void set_profile(String s) {
		prof = s;
	}

	public void set_section(String s) {
		sect = s;
	}

	String pname(String par) {
		return sname(prof) + sname(sect) + par;
	}

	public String get_string(String par, String def) {
		return ccfg.getString(pname(par), def);
	}

	public int get_int(String par, int def) {
		return ccfg.getInt(pname(par), def);
	}

	public long get_long(String par, long def) {
		return ccfg.getLong(pname(par), def);
	}

	public float get_float(String par, float def) {
		return ccfg.getFloat(pname(par), def);
	}

	/**
	 * 
	 * @param par
	 * @param def
	 * @return
	 */
	public double get_double(String par, double def) {
		return ccfg.getDouble(pname(par), def);
	}

	static String name_extend(String name, String ext) {
		if ((name == null) || (name.length() == 0))
			return "";
		return name + ext;
	}

	// =========================================================================
	/** Section APPL load helper */
	public class Appl {
		public String conf;
		public String root;
		public String log;

		public Appl() {
			set_section(SECT_APPL);
			//
			conf = get_string(PARAM_CONF, "");
			root = get_string(PARAM_ROOT, ".");
			log = get_string(PARAM_LOG, conf + ".log");
		}
	}

	public Appl appl;

	public void load_appl() {
		appl = new Appl();
		//
		Sys.root = appl.root;
		Sys.log_name(appl.log);
	}

	// =========================================================================
	/** Section DATA load helper */
	public class Data {
		public String root;

		public Data() {
			set_section(SECT_DATA);
			//
			root = get_string(PARAM_ROOT, ".");
		}
	}

	public Data data;

	public void load_data() {
		data = new Data();
		//
	}

	// =========================================================================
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
			name = name_extend(name, ".");
			min = get_int(name + X_MIN, min);
			max = get_int(name + X_MAX, max);
			step = get_int(name + X_STEP, step);
			quot = get_int(name + X_QUOT, quot);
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
