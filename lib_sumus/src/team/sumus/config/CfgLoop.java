package team.sumus.config;

public class CfgLoop {
	public int min;
	public int max;
	public int step;
	public int quot = 1;
	//
	public void load(Config_ini cfg, String name) {
		min = cfg.get_int(name + ".min", min);
		max = cfg.get_int(name + ".max", max);
		step = cfg.get_int(name + ".step", step);
		quot = cfg.get_int(name + ".quot", quot);
		//
		if (max < min)
			max = min;
		if (step < 0)
			step = 0;
		if (quot < 1)
			quot = 1;
		if (next(min) == min)
			step = 1;
	}

	public int next(int i) {
		return i * quot + step;
	}

}
