package tk.clive.bc;

import java.io.File;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import tk.clive.Dynamic.DynamicInt2Long;
import tk.clive.Dynamic.DynamicLong;
import tk.clive.Dynamic.DynamicInt2;

public class BtcRegistry {
	//
	public static final int MAGIC_MAIN = 0xD9B4BEF9;
	public static final int MAGIC_TESTNET = 0xDAB5BFFA;
	public static final int MAGIC_TESTNET3 = 0x0709110B;
	public static final int MAGIC_NAMECOIN = 0xFEB4BEF9;

	public static final long BTC_FACTOR = 100 * 1000 * 1000;
	public static final long REWARD_INITIAL = 50 * BTC_FACTOR;
	public static final int REWARD_BLOCK_COUNT = 210 * 1000;

	/**
	 * Gets expected reward for block closing.
	 * 
	 * @param indx
	 *            - index of block.
	 * @return reward, internal representation.
	 */
	public static long get_block_reward(int indx) {
		int p = indx <= REWARD_BLOCK_COUNT ? 0 : (indx - 1) / REWARD_BLOCK_COUNT;
		return REWARD_INITIAL >> p;
	}

	public static double convert_value2btc(long value) {
		return value / (1.0 * BTC_FACTOR);
	}

	public static long convert_btc2value(double btc) {
		return Math.round(btc * BTC_FACTOR);
	}

	// =========================================================================
	public final String btcPath;
	public final String regPath;

	final String fnameRegBlk = "reg_blk.bin";
	final String fnameRegTra = "reg_tra.bin";
	final String fnameRegDec = "reg_dec.bin";

	// int1 == Index of File of blocks
	// int2 == Block position inside file
	public final DynamicInt2 regBlck = new DynamicInt2();

	// int1 == indxBlock Containing block index in "Blocks Registry"
	// int2 == offsBlock Offset from block base
	// long1 == posiFTID Position inside file of transaction INPS decisions (FTID)
	public final DynamicInt2Long regTran = new DynamicInt2Long();

	// long1... series of decisions, corresponding to INPS
	// >= 0 index of source transaction
	// = -1 COINBASE
	// <= -2 failed
	public final DynamicLong regDecs = new DynamicLong();

	// =========================================================================
	public BtcRegistry(String btcPath, String regPath) {
		this.btcPath = btcPath;
		this.regPath = regPath;
	}

	public String fname_BtcBlock(int indx) {
		return btcPath + File.separator + "blocks" + File.separator + String.format("blk%05d.dat", indx);
	}

	public String fname_reg(String fname) {
		return regPath + File.separator + fname;
	}

	public ByteBuffer open_bbuf_blk(int indx) {
		try {
			Path path = Paths.get(fname_BtcBlock(indx));
			return Utils.bc_wrap(Files.readAllBytes(path));
		} catch (IOException e) {
			return null;
		}
	}

	public boolean save_registry() {
		boolean v = true;
		v &= regBlck.save_file(fname_reg(fnameRegBlk));
		v &= regTran.save_file(fname_reg(fnameRegTra));
		v &= regDecs.save_file(fname_reg(fnameRegDec));
		return v;
	}

	public boolean load_registry() {
		boolean v = true;
		v &= regBlck.load_file(fname_reg(fnameRegBlk));
		v &= regTran.load_file(fname_reg(fnameRegTra));
		v &= regDecs.load_file(fname_reg(fnameRegDec));
		return v;
	}

	/**
	 * Load information from block files
	 * 
	 * @param nfob
	 *            Number of block files
	 */
	public void load_bitcoin(int nfob) {

		// regBlck
	}

}
