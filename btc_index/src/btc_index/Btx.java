package btc_index;

import java.io.PrintStream;
import java.nio.ByteBuffer;

import org.apache.commons.codec.digest.DigestUtils;
import org.apache.commons.configuration2.Configuration;

import tk.clive.Sys;
import tk.clive.Dynamic.DynaLong;

public abstract class Btx {
	public final static long VALUE_QUOT = 100 * 1000 * 1000;
	public final static long REWARD_INITIAL = 50 * VALUE_QUOT;
	public final static int CHANGE_REWARD_BLOCK_COUNT = 210 * 1000;
	//
	public final static int BTC_MAG_MAIN = 0xD9B4BEF9;
	public final static int BTC_BLOCK_HEADER_BYTES = 80;

	public final static int HASH_BYTES = 32;

	public final static int MAG_VERSION = 0x18050000;
	public final static int MAG_TX_INDEX = MAG_VERSION + 1;
	public final static int MAG_TX_HASHING = MAG_VERSION + 2;
	public final static int MAG_TX_DECISION = MAG_VERSION + 3;

	final static String parname_btc_path = "btc_path";
	final static String parname_btx_path = "btx_path";

	public static byte[] make_sha256(byte[] b) {
		return DigestUtils.sha256(b);
	}

	public static byte[] make_sha256_d(byte[] b) {
		return make_sha256(make_sha256(b));
	}

	/**
	 * расчет хеш из потока
	 * 
	 * @param d
	 *            поток данных
	 * @param b
	 *            буфер для чтения
	 * @return хеш
	 */
	static byte[] calc_hash(ByteBuffer bb, byte[] b) {
		int pos = bb.position();
		bb.get(b);
		bb.position(pos);
		return make_sha256_d(b);
	}

	public static void calc_hash(ByteBuffer bb, byte[] hash, int beg, int lim) {
		int sav = bb.position();
		byte[] buf = new byte[lim - beg];
		bb.position(beg);
		bb.get(buf);
		byte[] hsh = make_sha256_d(buf);
		System.arraycopy(hsh, 0, hash, 0, hash.length);
		bb.position(sav);
	}

	public static long get_block_reward(int blockNumber) {
		int p = blockNumber <= CHANGE_REWARD_BLOCK_COUNT ? 0 : (blockNumber - 1) / CHANGE_REWARD_BLOCK_COUNT;
		return REWARD_INITIAL >> p;
	}

	static String fname(String... s) {
		String v = s[0];
		for (int i = 1; i < s.length; i++)
			v += "/" + s[i];
		return v;
	}

	// Объектная часть

	// конфигурационные величины
	static String pathBtc;
	static String pathBtx;

	public static void setup(Configuration config) {
		pathBtc = config.getString(parname_btc_path);
		pathBtx = config.getString(parname_btx_path);
	}

	public static String fname_btc(int fileIndex) {
		return fname(pathBtc, String.format("blk%05d.dat", fileIndex));
	}

	public static String fname_btx(String name) {
		return fname(pathBtx, name);
	}

	// =========================================================================
	final static String parname_fnameTxDecision = "file_tx_decision";
	final static String parname_fnamePhi = "file_phi";

	public static void collect_phi(Configuration config) throws Exception {
		Sys.log("COLLECTING PHI ===================\n");
		Sys.set_log(new PrintStream(fname_btx("collect_phi.log")));
		//
		BtxFile fileTxDecision = new BtxFile(fname_btx(config.getString(parname_fnameTxDecision)), "r");
		BtxFile filePhi = new BtxFile(fname_btx(config.getString(parname_fnamePhi)));
		TxDecisionItem itemTxDecision = new TxDecisionItem(fileTxDecision);
		//
		filePhi.setLength(0);
		//
		long statTxReward = 0;
		long statTxNotFound = 0;
		long statTxFailed = 0;
		long statTxAccepted = 0;

		long fileTxDecisionLength = fileTxDecision.length();
		Progress pro = new Progress(fileTxDecisionLength);
		try {
			loop: while (pro.pos(fileTxDecision.getFilePointer()) < fileTxDecisionLength) {
				itemTxDecision.load();
				long phi = 0;
				DynaLong dyn = itemTxDecision.inpValue;
				for (int i = 0; i < dyn.length; i++) {
					long v = dyn.v[i];
					if (v < 0) {
						if (v != -1)
							statTxReward++;
						else
							statTxNotFound++;
						continue loop;
					}
					phi += v;
				}
				dyn = itemTxDecision.outValue;
				for (int i = 0; i < dyn.length; i++) {
					long v = dyn.v[i];
					if (v < 0) {
						statTxFailed++;
						continue loop;
					}
					phi -= v;
				}
				if (phi < 0) {
					statTxFailed++;
					continue loop;
				}
				//
				statTxAccepted++;
				filePhi.writeLong(phi);
			}
			pro.finis();
			if (statTxReward > 0)
				Sys.log("tx is REWARD = %d\n", statTxReward);
			if (statTxNotFound > 0)
				Sys.log("tx source not found = %d\n", statTxNotFound);
			if (statTxFailed > 0)
				Sys.log("unknown fails = %d\n", statTxFailed);
			Sys.log("phi accepted = %d\n", statTxAccepted);
		} catch (Exception e) {
			Sys.log("?? unexpected end of file\n");
		}
		fileTxDecision.close();
		filePhi.close();
		//
		Sys.set_log(null);
	}

	// =========================================================================
	final static String parname_fnameHistogram = "file_histogram";
	final static String parname_histMin = "hist_minimum";
	final static String parname_histMax = "hist_maximum";
	final static String parname_histNumOfIntervals = "hist_number_of_intervals";
	final static String parname_histFirstPoint = "hist_first_point";
	final static String parname_histStepToNextSeq = "hist_step_to_next_sequence";
	final static String parname_histStepToNextPoint = "hist_step_to_next_point";

	public static void histogram(Configuration config) throws Exception {
		Sys.log("MAKING HISTOGRAM ===================\n");
		Sys.set_log(new PrintStream(fname_btx("histogram.log")));
		//
		BtxFile filePhi = null;
		PrintStream fileOut = null;
		try {
			filePhi = new BtxFile(fname_btx(config.getString(parname_fnamePhi)), "r");
			fileOut = new PrintStream(fname_btx(config.getString(parname_fnameHistogram)));

			long histMin = config.getLong(parname_histMin);
			long histMax = config.getLong(parname_histMax);
			int histNumOfIntervals = config.getInt(parname_histNumOfIntervals);
			long histFirstPoint = config.getLong(parname_histFirstPoint);
			int histStepToNextPoint = config.getInt(parname_histStepToNextPoint, 1);
			int histStepToNextSeq = config.getInt(parname_histStepToNextSeq);
			//
			long numbOfPoints = (filePhi.length() / Long.BYTES) - histFirstPoint;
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
			BtxHistogram[] hist = new BtxHistogram[numbOfSequ];
			for (int i = 0; i < numbOfSequ; i++)
				hist[i] = new BtxHistogram(histNumOfIntervals, histMin, histMax);
			//
			filePhi.seek(histFirstPoint * Long.BYTES);
			if (histStepToNextPoint == 1) {
				for (int inxSequ = 0; inxSequ < numbOfSequ; inxSequ++)
					for (int inxPoin = 0; inxPoin < sizeOfSequ; inxPoin++) {
						hist[inxSequ].set(filePhi.readLong());
						pro.pos(++k);
					}
			} else {
				for (int inxPoin = 0; inxPoin < sizeOfSequ; inxPoin++)
					for (int inxSequ = 0; inxSequ < numbOfSequ; inxSequ++) {
						hist[inxSequ].set(filePhi.readLong());
						pro.pos(++k);
					}
			}
			pro.finis();
			pro = null;
			//
			fileOut.printf("Number of points = %d\n", numbOfPoints);
			fileOut.printf("histogram minimum value = %d\n", histMin);
			fileOut.printf("histogram maximum value = %d\n", histMax);
			//
			for (int inxSequ = 0; inxSequ < numbOfSequ; inxSequ++) {
				BtxHistogram hh = hist[inxSequ];
				for (int col = 0; col < histNumOfIntervals; col++) {
					if (col > 0)
						fileOut.print(";");
					fileOut.printf("%d", hh.h[col]);
				}
				fileOut.println();
			}
			//
		} finally {
			filePhi.close();
			fileOut.close();
		}
		//
		Sys.set_log(null);
	}

}
