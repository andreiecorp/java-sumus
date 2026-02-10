package btc_index;

import java.io.RandomAccessFile;
import java.util.Arrays;

import tk.clive.Sys;

public class TxAccelerator {
	final static byte[] HASH_ZERO = new byte[BtxBase.HASH_BYTES];

	final BtxBase base;
	final String fname;
	final int numTxAccBits;
	long count;
	//
	final int indexSize;
	final int indexMask;
	final DynamicInts[] hashing;

	public TxAccelerator(BtxBase base, String fname, int numTxAccBits) throws Exception {
		this.base = base;
		this.fname = fname;
		this.numTxAccBits = numTxAccBits;
		//
		indexSize = 1 << numTxAccBits;
		indexMask = indexSize - 1;
		//
		hashing = new DynamicInts[indexSize];
	}

	public long get_count() {
		return count;
	}

	public void clear() {
		count = 0;
		Arrays.fill(hashing, null);
	}

	public boolean load() {
		RandomAccessFile file = null;
		DynamicByteBuffer dbb = new DynamicByteBuffer(0x1000);
		count = 0;
		try {
			file = new RandomAccessFile(fname, "r");
			file.seek(0);
			for (int i = 0; i < indexSize; i++) {
				int len = file.readInt();
				count += len;
				if (len == 0)
					hashing[i] = null;
				else {
					int size = len * Integer.BYTES;
					dbb.set_capacity(size);
					file.read(dbb.b, 0, size);
					DynamicInts dia = hashing[i] = new DynamicInts(len);
					dbb.bb.position(0);
					for (int j = 0; j < len; j++)
						dia.add(dbb.bb.getInt());
				}
			}
			file.close();
		} catch (Exception e) {
			return false;
		}
		return true;
	}

	public void save() {
		long count2check = 0;
		DynamicByteBuffer dbb = new DynamicByteBuffer(0x1000);
		try {
			RandomAccessFile file = new RandomAccessFile(fname, "rw");
			file.setLength(0);
			for (int i = 0; i < indexSize; i++) {
				DynamicInts dia = hashing[i];
				int len = dia == null ? 0 : dia.length;
				count2check += len;
				int size = (1+ len) * Integer.BYTES;
				dbb.set_capacity(size);
				dbb.bb.position(0);
				dbb.bb.putInt(len);
				for (int j = 0; j < len; j++)
					dbb.bb.putInt(dia.a[j]);
				file.write(dbb.b, 0, size);
			}
			file.close();
		} catch (Exception e) {
			Sys.log_fail(e, "** failed to save hashed index\n");
		}
		if (count2check != count)
			Sys.log_fail(null, "** internal error\n");
	}

	int hash2index(byte[] hash) {
		return indexMask & ((hash[0] & 0xFF) | ((hash[1] & 0xFF) << 8) | ((hash[2] & 0xFF) << (8 * 2))
				| ((hash[3] & 0xFF) << (8 * 3)));
	}

	public void add(byte[] hash, int index) {
		int i = hash2index(hash);
		DynamicInts dia = hashing[i];
		if (dia == null)
			dia = hashing[i] = new DynamicInts(4);
		dia.add(index);
		count++;
	}

	public int find_item(TxIndexItem item, byte[] hash) {
		if (Arrays.equals(hash, HASH_ZERO))
			return -1;
		try {
			int i = hash2index(hash);
			DynamicInts dia = hashing[i];
			if (dia == null)
				return -2;
			for (int j = dia.length - 1; j >= 0; j--) {
				item.load(dia.a[j]);
				if (item.equals_hash(hash))
					return 1;
			}
		} catch (Exception e) {
			Sys.log_fail(e, null);
		}
		return -2;
	}

}
