package tk.clive.bc;

import java.nio.ByteBuffer;

import tk.clive.crypto.Hash;

public class BtcBlock {
	// CONTENT [BEGIN] //
	public int magic;
	public int size;
	// CONTENT.HEADER //
	public int version;
	public Hash hashPrevBlock = new Hash();
	public Hash hashMerkleRoot = new Hash();
	public int timestamp;
	public int bits;
	public int nonce;
	// CONTENT.TRANSACTIONS //
	public BtcTransaction[] trans;

	// CONTENT [END] //

	public static class Info {
		public int base;
		public Hash hash = new Hash();

		//
		public void make_hash(ByteBuffer bb) {
			byte[] data = new byte[80];
			int save = bb.position();
			bb.position(base);
			for (int i = 0; i < data.length; i++)
				data[i] = bb.get();
			bb.position(save);
			//
			hash.load_sha256_d(data);
		}
	}

	public boolean load(ByteBuffer bb, Info info) {
		// CONTENT [BEGIN] //
		magic = bb.getInt();
		size = bb.getInt();
		// CONTENT.HEADER //
		info.base = bb.position();
		info.make_hash(bb);
		//
		version = bb.getInt();
		hashPrevBlock.get(bb);
		hashMerkleRoot.get(bb);
		timestamp = bb.getInt();
		bits = bb.getInt();
		nonce = bb.getInt();
		// CONTENT.TRANSACTIONS //
		int transLength = (int) Utils.load_VarInt(bb);
		trans = new BtcTransaction[transLength];
		for (int indx = 0; indx < transLength; indx++) {
			trans[indx] = new BtcTransaction();
			// TODO
			// trans[indx] .load(bb);
		}
		// TODO
		return false;
	}

}
