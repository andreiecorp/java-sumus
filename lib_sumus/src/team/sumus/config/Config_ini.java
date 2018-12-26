package team.sumus.config;

import java.io.File;

import org.apache.commons.configuration2.Configuration;
import org.apache.commons.configuration2.builder.fluent.Configurations;

import team.sumus.Sys;

public class Config_ini {
	Configuration ccfg;

	public Config_ini(String fname) {
		if (fname == null || fname.length() == 0)
			fname = "config.ini";
		try {
			ccfg = (new Configurations()).properties(new File(fname));
		} catch (Exception e) {
			Sys.log_error(e, null);
		}
	}

	public Config_ini(String[] args) {
		this(args.length >= 1 ? args[0] : null);
	}

	public String get_string(String name, String def) {
		return ccfg.getString(name, def);
	}

	public int get_int(String name, int def) {
		return ccfg.getInt(name, def);
	}
}
