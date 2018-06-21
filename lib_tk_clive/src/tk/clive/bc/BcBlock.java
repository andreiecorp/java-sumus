package tk.clive.bc;

import java.nio.ByteBuffer;
import java.util.Arrays;

import tk.clive.crypto.Hash;

public class BcBlock {
	// -------------------------------------------------
	public static class Header extends Hash {
		// hash
		//
		public final int version;
		public final byte[] hashPrevBlock;
		public final byte[] hashMerkleRoot;
		public final int timestamp;
		public final int bits;
		public final int nonce;

		//
		public Header(ByteBuffer bb) {
			final int beg = bb.position();
			version = bb.getInt();
			bb.get(hashPrevBlock = new byte[32]);
			bb.get(hashMerkleRoot = new byte[32]);
			timestamp = bb.getInt();
			bits = bb.getInt();
			nonce = bb.getInt();
			final int end = bb.position();
			//
			byte[] data = new byte[end - beg];
			bb.position(beg);
			bb.get(data);
			load_sha256_d(data);
		}
	}

	// -------------------------------------------------
	
	// app.info
	public final int fbase;
	// bitcoin info
	public final int magicNo;
	public final int blockSize;
	public final Header blockHeader;
	// transactionCounter = arrTx.length;
	public final BcTransaction[] txs;

	public BcBlock(ByteBuffer bb) {
		fbase = bb.position();
		//
		magicNo = bb.getInt();
		blockSize = bb.getInt();
		// flimit = bbuf.position() + blockSize;
		blockHeader = new Header(bb);
		int txLength = (int) Utils.load_VarInt(bb);
		txs = new BcTransaction[txLength];
		for (int i = 0; i < txLength; i++)
			txs[i] = new BcTransaction(bb);
	}

	public byte[] hash_merkle_root() {
		final int hsize = Hash.size();
		//
		byte[] hx;
		if (txs.length == 0) {
			hx = new byte[hsize];
			Arrays.fill(hx, (byte) 0);
			return hx;
		}
		if (txs.length == 1) {
			return Arrays.copyOf(txs[0].hash, hsize);
		}
		//
		int cnt1 = txs.length;
		int cnt0 = (cnt1 + 1) / 2;
		int size = cnt0 * hsize;
		byte[] hash = new byte[size];
		// fill hash array
		int kx, k0, k1;
		for (kx = 0; kx < cnt0; kx++) {
			k0 = kx * 2;
			k1 = k0 + 1;
			if (k1 >= cnt1)
				k1 = k0;
			int px = kx * hsize;
			hx = Hash.make_sha256_d(Utils.concat(txs[k0].hash, txs[k1].hash));
			System.arraycopy(hx, 0, hash, px, hsize);
		}
		// repeat while all tree calculate
		byte[] hd = new byte[2 * hsize];
		while (cnt0 > 1) {
			cnt1 = cnt0;
			cnt0 = (cnt1 + 1) / 2;
			for (kx = 0; kx < cnt0; kx++) {
				k0 = kx * 2;
				k1 = k0 + 1;
				int px = kx * hsize;
				int p0 = k0 * hsize;
				if (k1 < cnt1) {
					System.arraycopy(hash, p0, hd, 0, 2 * hsize);
				} else {
					System.arraycopy(hash, p0, hd, 0, hsize);
					System.arraycopy(hash, p0, hd, hsize, hsize);
				}
				hx = Hash.make_sha256_d(hd);
				System.arraycopy(hx, 0, hash, px, hsize);
			}
		}
		//
		return Arrays.copyOf(hash, hsize);
	}

}
