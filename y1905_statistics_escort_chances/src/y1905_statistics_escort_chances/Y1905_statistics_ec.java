package y1905_statistics_escort_chances;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Hashtable;
import java.util.List;
import java.util.Random;
import java.util.Set;
import org.apache.commons.math3.stat.StatUtils;

import team.sumus.Sys;
import team.sumus.config.Config_ini;

public class Y1905_statistics_ec {

	public static void main(String[] args) {
		new Y1905_statistics_ec(new Config_ini(args));
	}

	Config_ini cfg;

	Y1905_statistics_ec(Config_ini cfg) {
		this.cfg = cfg;
		Sys.log_name(cfg.log);
		try {
			Sys.log_time("[ %s ]\n", "Y1905_statistics_escort_chances");
			Sys.log_time(">> START >>\n");

			if (cfg.get_int("do_generate", 0) > 0)
				do_generate();

			if (cfg.get_int("do_collect", 0) > 0)
				do_collect();

			Sys.log_time("<< FINIS <<\n");
		} finally {
			Sys.log_set(null);
		}
	}

	void do_generate()  {
		Sys.log("action: generate\n");
		//
		int rounds = cfg.get_int("gen_rounds", 100);
		int nodes = cfg.get_int("gen_nodes", 5);
		
		
		
		try (PrintWriter prn = prnStream("gen_fout", "gen.txt")) {
			for (int cnt = 1; cnt <= rounds; cnt++) {
				
				int nodeNmbr = Sys.rand.nextInt(nodes);
				
				prn.printf("NOD_%d ", nodeNmbr);
				if (cnt % 10 == 0)
					prn.println();
			}
		}
	}

	void do_collect() {
		Log.message("action: collect\n");
		try (PrintWriter prn = prnStream("col_fout_1", "col_1.txt")) { // collect input values stream
			String fnameInp = config.getString("col_finp", "gen.txt");
			Inp inp = new Inp(fnameInp);

			Hashtable<String, Integer> tbl = new Hashtable<String, Integer>();

			while (true) {
				// get value from stream
				String itm = inp.get();
				if (itm.equals(""))
					break;
				// add value to table
				Integer v = tbl.get(itm);
				if (v == null)
					v = new Integer(1);
				else
					v++;
				tbl.put(itm, v);
			}

			// generation of frequency sequence
			Set<String> itms = tbl.keySet();
			int i = 0;
			for (String itm : itms) {
				int v = tbl.get(itm);
				prn.printf("%d\n", v);
				Log.message("[%s] = %d\n", itm, v);
				i++;
				if (i % 10 == 0)
					prn.println();
			}
		}

		try (PrintWriter prn = prnStream("col_fout_2", "col_2.txt")) { // collect input values stream
			List<Integer> list = new ArrayList<Integer>();

			String fnameInp = config.getString("col_fout_1", "col_1.txt");
			Inp inp = new Inp(fnameInp);

			while (true) {
				// get value from stream
				String itm = inp.get();
				if (itm.equals(""))
					break;
				// add value to list
				int v = Integer.parseInt(itm);
				list.add(v);
			}

			double[] v = new double[list.size()];
			int i = 0;
			for (Integer x : list)
				v[i++] = x;
			// Arrays.sort(v);
			double mean = StatUtils.mean(v);
			double vari = StatUtils.variance(v);
			double disp = Math.sqrt(vari);

			Log.message("mean       = %f\n", mean);
			Log.message("variance   = %f\n", vari);
			Log.message("dispersion = %f\n", disp);
		}

	}

	public PrintWriter prnStream(String param, String dflt) throws IOException {
		String fname = config.getString(param, dflt);
		return new PrintWriter(new BufferedWriter(new FileWriter(fname)));
	}

}
