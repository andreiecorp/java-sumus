package btc_index;

import java.util.Arrays;

import tk.clive.Sys;

public class MerkleTree {
	static final int SSIZE = BtxBase.HASH_BYTES;
	static final int DSIZE = 2 * SSIZE;
	final int count;
	final byte[] b;
	int p;

	public MerkleTree(int count) {
		this.count = count;
		b = new byte[count * SSIZE];
		p = 0;
	}

	public void add(byte[] h) {
		System.arraycopy(h, 0, b, p, SSIZE);
		p += SSIZE;
	}

	public byte[] make() {
		Sys.log_fail(null, "NOT DEFINED YET");
		byte[] d = new byte[DSIZE];
		int length = b.length;
		while (length > SSIZE) {
			int pd = 0;
			for (int ps = 0; ps < length; ps += DSIZE, pd += SSIZE) {
				if (ps <= (length - DSIZE)) {
					System.arraycopy(b, ps, d, 0, DSIZE);
				} else {
					Arrays.fill(d, (byte) 0);
					System.arraycopy(b, ps, d, 0, SSIZE);
				}

				byte[] r = BtxBase.make_sha256_d(d);
				System.arraycopy(r, 0, d, pd, SSIZE);
			}
			length = pd;
		}
		byte[] h = new byte[SSIZE];
		System.arraycopy(b, 0, h, 0, SSIZE);
		return h;
	}

}
