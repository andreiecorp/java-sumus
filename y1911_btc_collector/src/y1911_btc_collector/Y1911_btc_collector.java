package y1911_btc_collector;

import java.io.IOException;

import team.sumus.Config_ini;
import team.sumus.Progress;
import team.sumus.Sys;
import team.sumus.blockchain.btc.BtcDataFile;

public class Y1911_btc_collector {

	// =========================================================================
	public static void main(String[] args) {
		try {
			new Y1911_btc_collector(new Config_ini(args));
		} catch (IOException e) {
			e.printStackTrace();
		}
	}

	// =========================================================================
	Config_ini cfg;

	final static String DAT_FILES_2SKIP = "dat_files_2skip";
	final static String DAT_FILES = "dat_files";

	Y1911_btc_collector(Config_ini cfg) throws IOException {
		cfg.load_appl();
		//
		long maxFee = 0;
		int maxTxc = 0;
		int cntrBtcBlocks = 0;
		int[] cntrVers = new int[10];
		//
		int dbg = 3;
		try {
			Sys.log_time("[ %s ] conf: '%s'\n", "BTC Collector", cfg.appl.conf);
			Sys.log_time(">> START >>\n");
			//
			cfg.load_data();

			String path_data = cfg.data.root + "/btc_blockchain/blocks";
			int indxDatFile = cfg.get_int(DAT_FILES_2SKIP, 0);
			int cntrDatFile = cfg.get_int(DAT_FILES, 1);

			// LEVEL: FILE =========================================================
			for (; cntrDatFile > 0; cntrDatFile--, indxDatFile++) {
				Sys.log("file [%d] ================================\n", indxDatFile);
				BtcDataFile btcData = new BtcDataFile(path_data, indxDatFile);

				int dataLength = btcData.bb.array().length;
				Sys.log("%d \n", dataLength);
				Progress pro = new Progress(dataLength);

				// LEVEL: BLOCK ====================================================
				int limtBlock;

				for (; btcData.bb.position() < dataLength; btcData.bb.position(limtBlock), cntrBtcBlocks++) {
					// mark [START .. STOP] block
					if (!btcData.skip_magic())
						Sys.log_error(null, "\n**FAIL file=%d, blk=%d\n ", indxDatFile, cntrBtcBlocks);

					int sizeBlock = btcData.bb.getInt();
					int positionBlock = btcData.bb.position();
					limtBlock = positionBlock + sizeBlock;

					pro.pos(positionBlock);
					long reward = BtcDataFile.get_block_reward(cntrBtcBlocks);

					btcData.skip(BtcDataFile.BTC_BLOCK_HEADER_BYTES);

					int txc = btcData.bb_getVarInt();
					if (maxTxc < txc)
						maxTxc = txc;

					// LEVEL: TRANSACTION [0] ==========================================

					int tranVers = btcData.bb.getInt();
					if (tranVers >= 0 && tranVers < cntrVers.length)
						cntrVers[tranVers]++;
					else
						Sys.log_error(null, "\n**FAIL file=%d, blk=%d, VERS=%d\n ", indxDatFile, cntrBtcBlocks,
								tranVers);

					// INP.COUNT / FLAG ========================================
					int inpCount = btcData.bb_getVarInt();

					if (inpCount == 0) {
						byte flag;
						if ((flag = btcData.bb.get()) != 1)
							Sys.log_error(null, "\n**FAIL file=%d, blk=%d, FLAG=%d\n ", indxDatFile, cntrBtcBlocks,
									flag);
						inpCount = btcData.bb_getVarInt();
					} // -------------------------------------------------------

					// SECTION [INP] ===========================================
					for (int i = 0; i < inpCount; i++) {
						btcData.skip(BtcDataFile.HASH_BYTES);
						btcData.skip(Integer.BYTES);
						btcData.skip_script(); // script
						btcData.skip(Integer.BYTES);
					} // SECTION [INP] -----------------------------------------

					// SECTION [OUT] ===========================================
					int outCount = btcData.bb_getVarInt();

					long outValue = 0;
					for (int i = 0; i < outCount; i++) {
						outValue += btcData.bb.getLong();
						byte[] scr = btcData.bb_getVarLenString();
						if (dbg-- > 0) 
							Sys.log("[\n%s]\n\n", btcData.translate_script());
						else btcData.skip_script();

					} // SECTION [OUT] -----------------------------------------

					long fee = outValue - reward;
					if (fee < 0)
						fee = -1;
					if (maxFee < fee)
						maxFee = fee;

					// ... skip other transactions
					btcData.bb.position(limtBlock);
				}
				pro.finis();

			}
			//
			Sys.log_time("<< FINIS <<\n");
		} finally {
//			if (file_src != null)				file_src.close();
			Sys.log("\n");

		}

		Sys.log_set(null);

	}

}
