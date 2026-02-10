package btc_index;

import java.io.PrintStream;
import java.io.RandomAccessFile;
import java.util.Arrays;

import org.apache.commons.configuration2.Configuration;

import tk.clive.Sys;

public class BtxBase extends Btx {
	public final static String FNAME_BUILD_STATUS = "build_status.dat";
	public final static String FNAME_TX_ACCEL = "tx_accel.dat";
	public final static String FNAME_TX_INDEX = "tx_index.dat";
	public final static String FNAME_TX_DECISION = "tx_decision.dat";

	final static String parname_btc_files = "btc_files";
	final static String parname_tx_accel_bits = "tx_accel_bits";
	//
	final int numBtcFiles; // требуемое количество обработанных файлов входных данных
	public final int numTxAccBits; // количество бит ускорения доступа к транзакциям

	// сохраняемый прогресс
	public int countBtcFiles; // текущее количество обработанных файлов входных данных
	public int countBtcBlocks; // текущее количество обработанных блоков входных данных
	public int countTx; // текущее количество обработанных транзакций
	public long limTxDecision; // текущее позиция файла решений транзакций

	final BtxFile txIndex;
	final BtxFile txDecision;
	final TxAccelerator txAccel;

	public static void build(Configuration config) throws Exception {
		BtxBase btx = new BtxBase(config);
		Sys.set_log(new PrintStream(fname_btx("build.log")));
		//
		btx.open();
		btx.close();
		//
		Sys.set_log(null);
	}

	public BtxBase(Configuration config) throws Exception {
		numBtcFiles = config.getInt(parname_btc_files, 1200);
		numTxAccBits = config.getInt(parname_tx_accel_bits, 16);
		//
		txIndex = new BtxFile(fname_btx(FNAME_TX_INDEX));
		txDecision = new BtxFile(fname_btx(FNAME_TX_DECISION));
		txAccel = new TxAccelerator(this, fname_btx(FNAME_TX_ACCEL), numTxAccBits);
	}

	public boolean load_status() {
		boolean ok = true;
		try {
			RandomAccessFile file = new RandomAccessFile(fname_btx(FNAME_BUILD_STATUS), "r");
			file.seek(0);
			//
			ok &= MAG_TX_INDEX == file.readLong();
			ok &= numTxAccBits == file.readInt();
			countBtcFiles = file.readInt();
			countBtcBlocks = file.readInt();
			countTx = file.readInt();
			limTxDecision = file.readLong();
			//
			file.close();
		} catch (Exception e) {
			ok = false;
		}
		return ok;
	}

	/**
	 * Обновить сохраняемый прогресс обработки
	 */
	public void save_status() {
		try {
			RandomAccessFile file = new RandomAccessFile(fname_btx(FNAME_BUILD_STATUS), "rw");
			file.setLength(0);
			//
			file.writeLong(MAG_TX_INDEX);
			file.writeInt(numTxAccBits);
			file.writeInt(countBtcFiles);
			file.writeInt(countBtcBlocks);
			file.writeInt(countTx);
			file.writeLong(limTxDecision = txDecision.get_pointer());
			//
			file.close();
		} catch (Exception e) {
			Sys.log_fail(e, "** failed to save status file\n");
		}
	}

	public void clear() {
		txIndex.clear();
		txDecision.clear();
		txAccel.clear();
		//
		countBtcFiles = 0;
		countBtcBlocks = 0;
		countTx = 0;
		limTxDecision = 0;
		save_status();
	}

	public void close() throws Exception {
		txIndex.close();
		txDecision.close();
	}

	public void open() {
		// open/load stage
		boolean ok = false;
		do {
			if (!load_status())
				break;

			txIndex.append(TxIndexItem.get_position(countTx));
			txDecision.append(limTxDecision);

			if (!txAccel.load())
				break;

			if (TxIndexItem.get_count(txIndex) != txAccel.get_count())
				break;

			ok = true;
		} while (false);

		if (!ok)
			clear();

		if (countBtcFiles >= numBtcFiles)
			return;

		// update stage
		TxIndexItem txinxItem = new TxIndexItem(txIndex);
		TxIndexItem txinxItem2 = new TxIndexItem(txIndex);
		TxDecisionItem txdcsItem = new TxDecisionItem(txDecision);
		//
		byte[] headBlck = new byte[BTC_BLOCK_HEADER_BYTES];

		byte[] hashHeadSave = new byte[HASH_BYTES];
		byte[] hashPrev = new byte[HASH_BYTES];
		byte[] hashMerk = new byte[HASH_BYTES];
		byte[] hashTran = new byte[HASH_BYTES];

		// failure statistics
		int parsingFail = 0;
		int blckPrevCountFail = 0;
		int tranSrcCountFail = 0;

		// LEVEL: FILE =========================================================
		for (; countBtcFiles < numBtcFiles;) {
			Sys.msg("file [%d] ================================\n", countBtcFiles);
			txinxItem.inxBtcFile = countBtcFiles;
			BtcFile btcFile = (new BtcFile(fname_btc(countBtcFiles)));
			int dataLength = btcFile.bb.array().length;
			Progress pro = new Progress(dataLength);
			// LEVEL: BLOCK ====================================================
			int limtBlock;
			loopBlock: for (; btcFile.bb.position() < dataLength; countBtcBlocks++, btcFile.bb.position(limtBlock)) {

				txinxItem.inxBlock = countBtcBlocks;
				//
				if (btcFile.bb.getInt() != BtxBase.BTC_MAG_MAIN)
					Sys.log_fail(null, "**BLK** [%s] file=%d, blk=%d, pos=%d\n", "MAGIC value failed", countBtcFiles,
							countBtcBlocks, btcFile.bb.position() - 4);
				int sizeBlock = btcFile.bb.getInt();
				int positionBlock = btcFile.bb.position();
				limtBlock = positionBlock + sizeBlock;

				pro.pos(positionBlock);

				byte[] hashBlckHead = calc_hash(btcFile.bb, headBlck);

				// data.skip(BtcBase.BTC_BLOCK_HEADER_BYTES); // skip header
				btcFile.bb.getInt(); // int version
				btcFile.bb.get(hashPrev); // byte[] hashPrevBlock
				btcFile.bb.get(hashMerk); // byte[] hashMerkleRoot
				btcFile.bb.getInt(); // int timestamp;
				btcFile.bb.getInt(); // int bits
				// int nonceBlock =
				btcFile.bb.getInt(); // int nonce

				if (!Arrays.equals(hashHeadSave, hashPrev))
					blckPrevCountFail++;

				hashHeadSave = hashBlckHead;

				int txCount = btcFile.bb_getVarInt();
				//
				// LEVEL: TRANSACTION ==========================================
				for (int j = 0; j < txCount; j++) {
					txinxItem.posBtcFile = btcFile.bb.position();
					txinxItem.posTxDecision = txDecision.get_pointer();
					//
					int tranVers = btcFile.bb.getInt();
					if (tranVers < 0 || tranVers > 2) {
						parsingFail++;
						continue loopBlock;
					}

					// INP.COUNT / FLAG ========================================
					byte flag = 0;
					int inpCount = btcFile.bb_getVarInt();
					if (inpCount == 0) {
						if ((flag = btcFile.bb.get()) != 1) {
							parsingFail++;
							continue loopBlock;
						}
						inpCount = btcFile.bb_getVarInt();
					} // -------------------------------------------------------

					// SECTION [INP] ===========================================
					txdcsItem.inpValue.set_length(inpCount);
					for (int i = 0; i < inpCount; i++) {
						// index
						btcFile.bb.get(hashTran); // hash
						int outIndex = btcFile.bb.getInt(); //
						btcFile.skip_script(); // script
						btcFile.bb.getInt(); // sequence

						// decision
						long outValue;
						int r = txAccel.find_item(txinxItem2, hashTran);
						if (r == -1) {
							outValue = -get_block_reward(countBtcBlocks); // пометить REWARD-транзакцию
						} else if (r >= 0) {
							outValue = txinxItem2.get_outValue(txDecision, outIndex);
						} else {
							outValue = -1;
							tranSrcCountFail++;
						}

						txdcsItem.inpValue.v[i] = outValue;
					} // SECTION [INP] -----------------------------------------

					// SECTION [OUT] ===========================================
					int outCount = btcFile.bb_getVarInt();
					txdcsItem.outValue.set_length(outCount);
					for (int i = 0; i < outCount; i++) {
						long value = btcFile.bb.getLong(); // value
						btcFile.skip_script(); // script
						//
						txdcsItem.outValue.v[i] = value;
					} // SECTION [OUT] -----------------------------------------

					// SECTION [WITNESS] =======================================
					if (flag != 0) {
						int witCount = btcFile.bb_getVarInt();
						for (int i = 0; i < witCount; i++)
							btcFile.skip_script(); // script
					} // SECTION [WITNESS] -------------------------------------

					// LOCK TIME ///////////////////////////////////////////////
					btcFile.bb.getInt(); // lock_time

					// TX HASH /////////////////////////////////////////////////

					////////////////////////////////////////////////////////////
					// fix transaction result
					calc_hash(btcFile.bb, txinxItem.hash, txinxItem.posBtcFile, btcFile.bb.position());
					txinxItem.save(countTx);
					//
					txAccel.add(txinxItem.hash, countTx);
					//
					txdcsItem.save_noexc();
					//
					++countTx;
				} // LEVEL: TRANSACTION ----------------------------------------
				if (limtBlock != btcFile.bb.position()) {
					parsingFail++;
					continue loopBlock;
				}

			} // LEVEL: BLOCK --------------------------------------------------
			pro.finis();
			//
			Sys.log_time("file statistics:\n");
			//
			if (parsingFail > 0)
				Sys.log("BLOCK: Parsing fails= %d\n", parsingFail);
			//
			if (blckPrevCountFail > 0)
				Sys.log("BLOCK: HashPrev fails= %d\n", blckPrevCountFail);
			//
			if (tranSrcCountFail > 0)
				Sys.log("TRANSACTION: search fails= %d\n", tranSrcCountFail);
			//
			parsingFail = 0;
			blckPrevCountFail = 0;
			tranSrcCountFail = 0;
			// -----------------------------------------------------------------
			countBtcFiles++;
			txAccel.save();
			save_status();
		} // LEVEL: FILE -------------------------------------------------------
	}

}
