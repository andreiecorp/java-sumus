package y1811_btc_collect_block_fee;

import java.io.File;
import java.io.PrintStream;
import java.nio.file.Paths;

import org.apache.commons.configuration2.Configuration;
import org.apache.commons.configuration2.builder.fluent.Configurations;

import team.sumus.FileExt;
import team.sumus.Sys;
import team.sumus.Progress;

public class Y1811_btc_collect_block_fee {

	// =========================================================================
	final static String fn_def_config = "config.ini";
	final static String fn_log = "y1811_btc_collect_block_fee.log";

	final static String pn_directory = "directory";
	final static String pn_directory_src = "directory_src";
	final static String pn_file_fee = "file_fee";
	final static String pn_file_txc = "file_txc";

	final static String pn_number_of_src_files = "number_of_src_files";

	public static void main(String[] args) {
		Sys.log_time(">> START >>\n");
		String fnameConfig = args.length >= 1 ? args[0] : fn_def_config;
		try {
			Configuration config = (new Configurations()).properties(new File(fnameConfig));
			collect(config);
		} catch (Exception e) {
			Sys.log_error(e, null);
		}
		Sys.log_time("<< FINIS <<\n");
	}

	// =========================================================================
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

	// =========================================================================
	// конфигурационные величины
	static String directory;
	static String directory_src;

	public static String full_name(String name) {
		return Paths.get(directory, name).toString();
	}

	public static String fname_btc(int fileIndex) {
		return Paths.get(directory_src, String.format("blk%05d.dat", fileIndex)).toString();
	}

	public static long get_block_reward(int blockNumber) {
		int p = blockNumber <= CHANGE_REWARD_BLOCK_COUNT ? 0 : (blockNumber - 1) / CHANGE_REWARD_BLOCK_COUNT;
		return REWARD_INITIAL >> p;
	}

	// =========================================================================
	public static void collect(Configuration config) throws Exception {
		Sys.log("BTC: COLLECT BLOCK FEE ===================\n");
		directory = config.getString(pn_directory);
		directory_src = config.getString(pn_directory_src);
		//
		Sys.log_set(new PrintStream(full_name(fn_log)));
		//
		long maxFee = 0;
		int maxTxc = 0;
		int cntrBtcBlocks = 0;

		FileExt file_src = null;
		FileExt file_fee = null;
		PrintStream file_txc = null;
		int[] cntrVers = new int[10];
		try {
			int countBtcFiles = 0;
			int number_of_src_files = config.getInt(pn_number_of_src_files);
			file_fee = new FileExt(full_name(config.getString(pn_file_fee)));
			file_txc = new PrintStream(full_name(config.getString(pn_file_txc)));
			//

			// LEVEL: FILE =========================================================
			for (; countBtcFiles < number_of_src_files; countBtcFiles++) {
				Sys.log("file [%d] ================================\n", countBtcFiles);
				BtcData btcData = (new BtcData(fname_btc(countBtcFiles)));

				int dataLength = btcData.bb.array().length;
				Progress pro = new Progress(dataLength);

				// LEVEL: BLOCK ====================================================
				int limtBlock;

				for (; btcData.bb.position() < dataLength; btcData.bb.position(limtBlock), cntrBtcBlocks++) {
					// mark [START .. STOP] block
					int magic;
					if ((magic = btcData.bb.getInt()) != BTC_MAG_MAIN)
						Sys.log_error(null, "\n**FAIL file=%d, blk=%d, MAGIC=%x\n ", countBtcFiles, cntrBtcBlocks, magic);

					int sizeBlock = btcData.bb.getInt();
					int positionBlock = btcData.bb.position();
					limtBlock = positionBlock + sizeBlock;

					pro.pos(positionBlock);
					long reward = get_block_reward(cntrBtcBlocks);

					btcData.skip(BTC_BLOCK_HEADER_BYTES);

					int txc = btcData.bb_getVarInt();
					file_txc.printf("%d, \n", txc);
					if (maxTxc < txc)
						maxTxc = txc;

					// LEVEL: TRANSACTION [0] ==========================================

					int tranVers = btcData.bb.getInt();
					if (tranVers >= 0 && tranVers < cntrVers.length)
						cntrVers[tranVers]++;
					else
						Sys.log_error(null, "\n**FAIL file=%d, blk=%d, VERS=%d\n ", countBtcFiles, cntrBtcBlocks, tranVers);

					// INP.COUNT / FLAG ========================================
					int inpCount = btcData.bb_getVarInt();
					if (inpCount == 0) {
						byte flag;
						if ((flag = btcData.bb.get()) != 1)
							Sys.log_error(null, "\n**FAIL file=%d, blk=%d, FLAG=%d\n ", countBtcFiles, cntrBtcBlocks, flag);
						inpCount = btcData.bb_getVarInt();
					} // -------------------------------------------------------

					// SECTION [INP] ===========================================
					for (int i = 0; i < inpCount; i++) {
						btcData.skip(HASH_BYTES);
						btcData.skip(Integer.BYTES);
						btcData.skip_script(); // script
						btcData.skip(Integer.BYTES);
					} // SECTION [INP] -----------------------------------------

					// SECTION [OUT] ===========================================
					int outCount = btcData.bb_getVarInt();

					long outValue = 0;
					for (int i = 0; i < outCount; i++) {
						outValue += btcData.bb.getLong();
						btcData.skip_script(); // script
					} // SECTION [OUT] -----------------------------------------

					long fee = outValue - reward;
					if (fee < 0)
						fee = -1;
					if (maxFee < fee)
						maxFee = fee;

					file_fee.writeLong(fee);

					// ...
					btcData.bb.position(limtBlock);
				}
				pro.finis();
			}
		} finally {
			if (file_src != null)
				file_src.close();
			if (file_fee != null)
				file_fee.close();
			if (file_txc != null)
				file_txc.close();
			Sys.log("\n");

			for (int i = 0; i < cntrVers.length; i++)
				if (cntrVers[i] > 0)
					Sys.log("Number of blocks version (%d) = %d\n", i, cntrVers[i]);

			Sys.log("Processed [%d] blocks\n", cntrBtcBlocks);
			Sys.log("Max Fee = %d\n", maxFee);
			Sys.log("Max transactions per block = %d\n", maxTxc);

		}
		//
		Sys.log_set(null);
	}

}
