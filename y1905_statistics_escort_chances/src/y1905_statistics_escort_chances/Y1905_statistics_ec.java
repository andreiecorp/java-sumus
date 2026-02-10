package y1905_statistics_escort_chances;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.apache.commons.math3.stat.StatUtils;

import team.sumus.Config_ini;
import team.sumus.Sys;

public class Y1905_statistics_ec {

	public static void main(String[] args) {
		try {
			new Y1905_statistics_ec(new Config_ini(args));
		} catch (IOException e) {
			e.printStackTrace();
		}
	}

	Config_ini cfg;

	Y1905_statistics_ec(Config_ini cfg) throws IOException {
		this.cfg = cfg;

		cfg.set_section("appl");
		String appl = cfg.get_string("name", "appl");
		Sys.root = cfg.get_string("root", ".");
		Sys.log_name(cfg.get_string("log", appl + ".log"));

		try {
			Sys.log_time("[ %s ]\n", appl);
			Sys.log_time(">> START >>\n");

			int phase = 0;
			String action = cfg.get_string("action", "");
			if (action.equalsIgnoreCase("statistics"))
				phase = 1;
			if (action.equalsIgnoreCase("generate"))
				phase = 2;

			String profile = cfg.get_string("profile", "");
			cfg.set_profile(profile);
			if (phase >= 2)
				do_generate();
			if (phase >= 1)
				do_statistics();
			Sys.log_time("<< FINIS <<\n");
		} finally {
			Sys.log_set(null);
		}
	}

	void do_generate() throws IOException {
		String action = "generate";
		Sys.log("\naction: %s\n", action);

		cfg.set_section(action);
		
		long seed = cfg.get_long("seed", 0);
		if (seed > 0)
			Sys.rand.setSeed(seed);
		
		String fout = cfg.get_string("fout", "freq.txt");
		long rounds = cfg.get_long("rounds", 1000);
		int nodes = cfg.get_int("nodes", 10);
		double W = 1.0 / rounds;

		Sys.log("rounds = %.0e\n", 1.0 * rounds);
		Sys.log("nodes  = %d\n", nodes);

		long[] a = new long[nodes];
		while (rounds-- > 0)
			a[Sys.rand.nextInt(nodes)]++;
		Arrays.sort(a);

		try (PrintWriter prn = new PrintWriter(new BufferedWriter(new FileWriter(fout)))) {
			for (int n = 0; n < a.length; n++)
				prn.printf("%e\t", W * a[n]);
		}
	}

	void do_statistics() throws IOException {
		String action = "statistics";
		Sys.log("\naction: %s\n", action);

		cfg.set_section(action);
		String finp = cfg.get_string("finp", "freq.txt");
		String fout = cfg.get_string("fout", "stat.txt");

		try (PrintWriter prn = new PrintWriter(new BufferedWriter(new FileWriter(fout)))) {
			Inp inp = new Inp(finp);

			List<Double> list = new ArrayList<Double>();
			while (true) {
				// get value from stream
				String itm = inp.get();
				if (itm.equals(""))
					break;
				double v = Double.parseDouble(itm.replace(',', '.'));
				list.add(v);
			}

			double[] w = new double[list.size()];
			for (int i = 0; i < w.length; i++)
				w[i] = list.get(i);

			double M0 = StatUtils.mean(w);
			double vari = StatUtils.variance(w);
			double sigma = Math.sqrt(vari);

			double delta = 0;
			for (int i = 0; i < w.length; i++)
				delta += Math.abs(M0 - w[i]);

			prn.printf("M0    = %.3f\n", M0);
			prn.printf("Dx    = %.3e\n", vari);
			prn.printf("sigma = %.3e\n", sigma);
			prn.printf("delta = %.3e\n", delta);

			Sys.log("M0    = %.3f\n", M0);
			Sys.log("Dx    = %.3e\n", vari);
			Sys.log("sigma = %.3e\n", sigma);
			Sys.log("delta = %.3e\n", delta);

		}

	}

}
