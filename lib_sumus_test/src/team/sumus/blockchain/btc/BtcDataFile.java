package team.sumus.blockchain.btc;

import java.io.RandomAccessFile;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.file.Paths;

import team.sumus.FileExt;
import team.sumus.Sys;

public class BtcDataFile {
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
	public static String fname_btc(String path_data, int fileIndex) {
		return Paths.get(path_data, String.format("blk%05d.dat", fileIndex)).toString();
	}

	public static long get_block_reward(int blockNumber) {
		int p = blockNumber <= CHANGE_REWARD_BLOCK_COUNT ? 0 : (blockNumber - 1) / CHANGE_REWARD_BLOCK_COUNT;
		return REWARD_INITIAL >> p;
	}

	// =========================================================================
	public final ByteBuffer bb;

	public BtcDataFile(String path_data, int fileIndex) {
		String fname = fname_btc(path_data, fileIndex);
		FileExt data = null;
		int len = 0;
		try {
			data = new FileExt(fname, "r");
			len = (int) data.length();
		} catch (Exception e) {
			Sys.log_error(e, null);
		}
		bb = ByteBuffer.wrap(new byte[len]).order(ByteOrder.LITTLE_ENDIAN);
		try {
			data.read(bb.array());
			data.close();
		} catch (Exception e) {
			Sys.log_error(e, null);
		}
	}

	public void skip(int skip) {
		bb.position(bb.position() + skip);
	}
	
	public int bb_getInt8() {
		return bb.get() & 0xFF;
	}

	public int bb_getInt16() {
		return bb.getShort() & 0xFFFF;
	}

	public long bb_getVarLong() {
		int v = bb_getInt8();
		if (v < 0xFD)
			return v;
		if (v == 0xFD)
			return bb.getShort() & 0xFFFF;
		if (v == 0xFE)
			return bb.getInt() & 0xFFFFFFFF;
		long vv = bb.getLong();
		if (vv < 0)
			Sys.log_error(null, "VarInt format");
		return vv;
	}

	public int bb_getVarInt() {
		return (int) bb_getVarLong();
	}

	/**
	 * Load VarLenString, such as <b>script</b>
	 * @return byte array, containing data
	 */
	public byte[] bb_getVarLenString() {
		byte[] b = new byte[bb_getVarInt()];
		bb.get(b);
		return b;
	}
	
	public void skip_script() {
		skip(bb_getVarInt());
	}

	public boolean skip_magic() {
		return bb.getInt() == BTC_MAG_MAIN;
	}

	//

	public static long readLong(String fname, long pos) throws Exception {
		RandomAccessFile data = new RandomAccessFile(fname, "r");
		data.seek(pos);
		ByteBuffer bb = ByteBuffer.wrap(new byte[Long.BYTES]).order(ByteOrder.LITTLE_ENDIAN);
		long v = bb.getLong();
		data.close();
		return v;
	}

	// =========================================================================
	static boolean isBetween(int x, int lower, int upper) {
		  return lower <= x && x <= upper;
		}
	
	public String translate_script() {
		String o = "";
		int cntr = bb_getVarInt();
		int limt = bb.position() + cntr;
		
		while(bb.position()<limt) {
			int opcode = bb_getInt8();
			switch (opcode) {
			case 0x00: // OP_0
				o += "PUSH 00";
				break;

		default:
			if (isBetween(opcode, 0x01, 0x4B)) {
				// The next opcode bytes is data to be pushed onto the stack
				o += String.format("PUSH [%02x]", opcode);
				nob=opcode;
				break;
			}

			o += "****";
			pos = script.length;
		}
		for(; nob>0;nob--)
			o+=String.format(" %02x", script[pos++]);

		o += "\n";
		}
		return o;
		
		
		
		
				int nob=0;
				byte[] d;
				
				
		for (int pos = 0; pos < script.length;) {
			
			switch (opcode) {

			case 0x00: // OP_0
				o += "PUSH 00";
				break;

			// 01...4B
				
			case 0x4C: // OP_PUSHDATA1
				
				
				
				nob = (script[pos++]+0x100)&0xFF;
				o += String.format("PUSHDATA1 (%02x)", nob);
				break;

			case 0x4D: // OP_PUSHDATA2
				nob = (script[pos++]+0x10000)&0xFFFF;
				o += String.format("PUSHDATA1 (%04x)", nob);
				break;

			case 0x4E: // OP_PUSHDATA4
				nob = (script[pos++]+0x10000)&0xFFFF;
				o += String.format("PUSHDATA1 (%04x)", nob);
				break;

		}
		return o;
	}	
	
/*
OP_PUSHDATA2	77	0x4d	(special)	data	The next two bytes contain the number of bytes to be pushed onto the stack in little endian order.
OP_PUSHDATA4	78	0x4e	(special)	data	The next four bytes contain the number of bytes to be pushed onto the stack in little endian order.
OP_1NEGATE	79	0x4f	Nothing.	-1	The number -1 is pushed onto the stack.
OP_1, OP_TRUE	81	0x51	Nothing.	1	The number 1 is pushed onto the stack.
OP_2-OP_16	82-96	0x52-0x60	Nothing.	2-16	The number in the word name (2-16) is pushed onto the stack. */
}
