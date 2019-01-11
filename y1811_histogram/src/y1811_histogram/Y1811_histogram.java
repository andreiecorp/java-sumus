package y1811_histogram;

import java.io.File;
import java.io.PrintStream;
import java.nio.file.Paths;

import org.apache.commons.configuration2.Configuration;
import org.apache.commons.configuration2.builder.fluent.Configurations;

import team.sumus.Sys;
import team.sumus.FileExt;
import team.sumus.Progress;

public class Y1811_histogram {

	// =========================================================================
	final static String fn_config = "config.ini";
	final static String fn_log = "histogram.log";

	final static String pn_action = "action";
	final static String pv_action_scan = "scan";
	final static String pv_action_histogram = "histogram";

	final static String pn_directory = "directory";
	final static String pn_file_src = "file_src";
	final static String pn_file_dst = "file_dst";
	final static String pn_src_format = "src_format";
	final static String pv_BIN_LONG = "BIN_LONG";

	final static String pn_min = "min";
	final static String pn_max = "max";
	final static String pn_number_of_intervals = "number_of_intervals";
	final static String pn_first_point = "first_point";
	final static String pn_step_next_sequence = "step_next_sequence";
	final static String pn_step_next_point = "step_next_point";

	// =========================================================================
	public static void main(String[] args) {
		Sys.log_time(">> START >>\n");
		String fnameConfig = args.length >= 1 ? args[0] : fn_config;
		try {
			Configuration config = (new Configurations()).properties(new File(fnameConfig));
			String action = config.getString(pn_action, pv_action_histogram);
			switch (action) {
			case pv_action_histogram:
				histogram(config);
				break;
			default:
				Sys.log("??? unknown action\n");
			}
		} catch (Exception e) {
			Sys.log_error(e, null);
		}
		Sys.log_time("<< FINIS <<\n");
	}

	// =========================================================================
	// конфигурационные величины
	static String directory;

	public static String full_name(String name) {
		return Paths.get(directory, name).toString();
	}

	// =========================================================================
	public static void histogram(Configuration config) throws Exception {
		Sys.log("HISTOGRAM ===================\n");
		directory = config.getString(pn_directory);
		//
		Sys.log_name(fn_log);
		//
		FileExt file_src = null;
		PrintStream file_dst = null;
		try {
			file_src = new FileExt(full_name(config.getString(pn_file_src)), "r");

			String src_format = config.getString(pn_src_format);
			switch (src_format.toUpperCase()) {
			case pv_BIN_LONG:
				break;
			default:
				Sys.log_error(null, "UNSUPPORTED SRC FILE FORMAT\n");
			}

			long min = config.getLong(pn_min);
			long max = config.getLong(pn_max);
			int histNumOfIntervals = config.getInt(pn_number_of_intervals);
			long histFirstPoint = config.getLong(pn_first_point);
			int histStepToNextPoint = config.getInt(pn_step_next_point, 1);
			int histStepToNextSeq = config.getInt(pn_step_next_sequence);
			long numbOfPoints = (file_src.length() / Long.BYTES) - histFirstPoint;
			//

			int numbOfSequ;
			int sizeOfSequ;
			if (histStepToNextPoint == 1) {
				sizeOfSequ = histStepToNextSeq;
				numbOfSequ = (int) (numbOfPoints / sizeOfSequ);
			} else {
				numbOfSequ = histStepToNextPoint;
				sizeOfSequ = (int) (numbOfPoints / numbOfSequ);
			}
			numbOfPoints = numbOfSequ * sizeOfSequ;
			Progress pro = new Progress(numbOfPoints);
			long k = 0;
			//
			Histogram[] hist = new Histogram[numbOfSequ];
			for (int i = 0; i < numbOfSequ; i++)
				hist[i] = new Histogram(histNumOfIntervals, min, max);
			//
			file_src.seek(histFirstPoint * Long.BYTES);
			if (histStepToNextPoint == 1) {
				for (int inxSequ = 0; inxSequ < numbOfSequ; inxSequ++)
					for (int inxPoin = 0; inxPoin < sizeOfSequ; inxPoin++) {
						hist[inxSequ].set(file_src.readLong());
						pro.pos(++k);
					}
			} else {
				for (int inxPoin = 0; inxPoin < sizeOfSequ; inxPoin++)
					for (int inxSequ = 0; inxSequ < numbOfSequ; inxSequ++) {
						hist[inxSequ].set(file_src.readLong());
						pro.pos(++k);
					}
			}
			pro.finis();
			pro = null;
			//
			String file_dst_name = config.getString(pn_file_dst, "");
			if (file_dst_name.length() == 0)
				file_dst_name = String.format("histogram_snp%d_sns%d_mn%d_mx%d.csv", histStepToNextPoint,
						histStepToNextSeq, min, max);
			//
			file_dst = new PrintStream(full_name(file_dst_name));
			file_dst.printf("Number of points = %d\n", numbOfPoints);
			file_dst.printf("Histogram minimum value = %d\n", min);
			file_dst.printf("Histogram maximum value = %d\n", max);
			//
			for (int inxSequ = 0; inxSequ < numbOfSequ; inxSequ++) {
				Histogram hh = hist[inxSequ];
				for (int col = 0; col < histNumOfIntervals; col++) {
					if (col > 0)
						file_dst.print(";");
					file_dst.printf("%d", hh.h[col]);
				}
				file_dst.println();
			}
			//
		} finally {
			file_src.close();
			file_dst.close();
		}
		//
		Sys.log_set(null);
	}

}
