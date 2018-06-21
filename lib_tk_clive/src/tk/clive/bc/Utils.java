package tk.clive.bc;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.Arrays;

import tk.clive.crypto.Hash;
import tk.clive.sys.Log;

public abstract class Utils {
	//
	public static final int MAGIC_MAIN = 0xD9B4BEF9;
	public static final int MAGIC_TESTNET = 0xDAB5BFFA;
	public static final int MAGIC_TESTNET3 = 0x0709110B;
	public static final int MAGIC_NAMECOIN = 0xFEB4BEF9;
	//
	final static int numbBlkBeg = 400;
	final static int numbBlkEnd = 400;
	//

	public static ByteBuffer bc_wrap(byte[] data) {
		ByteBuffer bb = ByteBuffer.wrap(data);
		bb.order(ByteOrder.LITTLE_ENDIAN);
		return bb;
	}
	
	public static long load_VarInt(ByteBuffer bb) {
		int v = bb.get() & 0xFF;
		if (v <= 0xFC)
			return v;
		if (v <= 0xFD)
			return bb.getChar() & 0xFFFF;
		if (v <= 0xFE)
			return bb.getInt() & 0xFFFFFFFF;
		else
			return bb.getLong();
	}

	public static byte[] get_VarLenString(ByteBuffer bb) {
		long z = load_VarInt(bb);
		if (z > Integer.MAX_VALUE)
			z = -1;
		if (z < 0)
			return null;
		if (z == 0)
			return new byte[0];
		//
		int size = (int) z;
		byte[] a;
		bb.get(a = new byte[size]);
		return a;
	}


	public static byte[] concat(byte[] a, byte[] b) {
		byte[] c = new byte[a.length + b.length];
		System.arraycopy(a, 0, c, 0, a.length);
		System.arraycopy(b, 0, c, a.length, b.length);
		return c;
	}

	public static boolean check_FileOfBlocks(Log log, BcFileOfBlocks fob, byte[] hashPB) {
		boolean v = true;
		//
		if (fob.indxFOB == 0)
			Arrays.fill(hashPB, (byte) 0);
		//
		log.println_marg("-------------------------------------------------");
		log.println_marg(String.format("File index  : %d", fob.indxFOB));
		log.println_marg(String.format("Data size   : %d", fob.dataSize));
		log.println_marg(String.format("Blocks count: %d", fob.listBlocks.size()));
		//
		final int cntr = fob.listBlocks.size();
		final int numbBeg = numbBlkBeg;
		final int numbEnd = numbBlkEnd;
		int cntrBlkBeg = numbBeg;
		int cntrBlkEnd = numbEnd;
		if (cntrBlkBeg + cntrBlkEnd > cntr) {
			cntrBlkBeg = cntr;
			cntrBlkEnd = 0;
		}
		Log log2 = log.copy("  ");
		byte[] hpb;
		for (int i = 0; i < cntrBlkBeg; i++) {
			hpb = i == 0 ? hashPB : fob.listBlocks.get(i - 1).blockHeader.hash;
			v &= check_Block(log2, fob.listBlocks.get(i), i, hpb);
		}

		if (cntrBlkEnd > 0)
			log.println_marg("......");

		for (int i = cntr - cntrBlkEnd; i < cntr; i++) {
			hpb = i == 0 ? hashPB : fob.listBlocks.get(i - 1).blockHeader.hash;
			v &= check_Block(log2, fob.listBlocks.get(i), i, hpb);
		}
		//
		System.arraycopy(fob.listBlocks.get(cntr - 1).blockHeader.hash, 0, hashPB, 0, hashPB.length);
		//
		return v;
	}

	static String rv(boolean b) {
		return b ? "OK" : "** FAIL";
	}

	public static byte[] make_target(int bits) {
		byte[] bb = new byte[32];
		int expo = ((bits >> 24) & 0xFF) - 3;

		bb[0 + expo] = (byte) (bits & 0xFF);
		bb[1 + expo] = (byte) ((bits >> 8) & 0xFF);
		bb[2 + expo] = (byte) ((bits >> 16) & 0xFF);
		return bb;
	}

	public static boolean check_Block(Log log, BcBlock blk, int indx, byte[] hashPB) {
		boolean v = true;
		boolean b;
		log.println_marg(String.format("== block: %d", indx));
		log.println_marg(String.format("base   : %d", blk.fbase));
		//
		b = blk.magicNo == Utils.MAGIC_MAIN;
		v &= b;
		log.println_marg(String.format("magicNo: %s", b ? "correct" : "** failed"));
		log.println_marg(String.format("size   : %d", blk.blockSize));
		Log log2 = log.copy("  ");
		//
		log.println_marg("-- header");
		BcBlock.Header hdr = blk.blockHeader;
		log2.println_marg(String.format("version: %d", hdr.version));

		log2.println_marg("hash own block:");
		log2.copy("  ").println_marg_hex(hdr.hash, 32);
		log2.println_marg("target:");
		log2.copy("  ").println_marg_hex(make_target(hdr.bits), 32);

		v &= (b = Arrays.equals(hdr.hashPrevBlock, hashPB));
		log2.println_marg("hashPrevBlock:");
		log2.copy("  ").println_marg_hex(hdr.hashPrevBlock, 32);

		v &= (b = Arrays.equals(hdr.hashMerkleRoot, blk.hash_merkle_root()));
		log2.println_marg("hashTransactions:");
		log2.copy("  ").println_marg_hex(hdr.hashMerkleRoot, 32);

		log2.println_marg(String.format("time : 0x%08X", hdr.timestamp));
		//
		log2.println_marg(String.format("bits : 0x%08X", hdr.bits));
		//
		log2.println_marg(String.format("nonce: 0x%08X", hdr.nonce));
		//
		log.println_marg(String.format("transactions count: %d", blk.txs.length));
		v &= check_BlockTransactions(log2, blk.txs);
		log.println();
		return v;
	}

	public static boolean check_BlockTransactions(Log log, BcTransaction[] txs) {
		boolean v = true;
		//
		final int count = txs.length;
		// Merkle tree hash check
		int idx1Lim = count;
		int idx2Beg = count;
		boolean doDelim = true;
		for (int i = 0; i < count; i++) {
			if (i < idx1Lim || i >= idx2Beg) {
				v &= check_Transaction(log, txs[i], i);
			} else {
				if (doDelim) {
					log.println_marg("......");
					doDelim = false;
				}
			}
		}
		//
		return v;
	}

	public static boolean check_Transaction(Log log, BcTransaction tra, int indx) {
		boolean v = true;
		Log log2 = log.copy("  ");
		//
		log.println_marg(String.format("== transaction: %d", indx));

		log2.println_marg("own hash:");
		log2.copy("  ").println_marg_hex(tra.hash, 32);

		log2.println_marg(String.format("version : %d", tra.version));
		log2.println_marg(String.format("txInpCount: %d", tra.txInps.length));
		for (int i = 0; i < tra.txInps.length; i++) {
			log2.println_marg(String.format("-- input [%d]", i));
			byte[] hpo = tra.txInps[i].previousOutput.hash;

			log2.println_marg("  hash:");
			log2.copy("  ").println_marg_hex(hpo, 32);

			log2.println_marg(String.format("  out  %d", tra.txInps[i].previousOutput.index));
			if (Arrays.equals(hpo, Hash.ZERO)) {
				log2.println_marg(">> COINBASE");
				log2.copy("   ").println_marg_hex(tra.txInps[i].signatureScript, 32);
			}
		}
		log2.println_marg(String.format("txOutCount: %d", tra.txOuts.length));
		for (int i = 0; i < tra.txOuts.length; i++) {
			log2.println_marg(String.format("-- out[%d]", i));
			log2.println_marg(String.format("  value %1.8f BTC", BtcRegistry.convert_value2btc(tra.txOuts[i].value)));
		}
		// BitcoinTxWitness[]
		//
		log2.println_marg(String.format("lockTime: %d", tra.lockTime));
		//
		return v;
	}

}
