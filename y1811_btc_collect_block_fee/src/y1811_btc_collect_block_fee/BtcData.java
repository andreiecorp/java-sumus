package y1811_btc_collect_block_fee;

import java.io.RandomAccessFile;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;

import team.sumus.FileExt;
import team.sumus.Sys;

public class BtcData {
	public final ByteBuffer bb;

	public BtcData(String fname) {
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

	public long bb_getVarLong() {
		int v = bb.get() & 0xFF;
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

	public byte[] bb_getVarLenString() {
		byte[] b = new byte[bb_getVarInt()];
		bb.get(b);
		return b;
	}

	public void skip_script() {
		skip(bb_getVarInt());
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

}
