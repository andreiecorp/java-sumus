package btc_index;

import java.io.IOException;
import java.io.RandomAccessFile;

import tk.clive.Sys;

public class BtxFile extends RandomAccessFile {
	public BtxFile(String fname, String mode) throws Exception {
		super(fname, mode);
	}

	public BtxFile(String fname) throws Exception {
		super(fname, "rw");
	}

	public void append(long pos) {
		try {
			setLength(pos);
			seek(pos);
		} catch (Exception e) {
			Sys.log_fail(e, null);
		}
	}

	public long get_pointer() {
		try {
			return getFilePointer();
		} catch (IOException e) {
			Sys.log_fail(e, null);
			return -1;
		}
	}

	void clear() {
		try {
			setLength(0);
			seek(0);
		} catch (Exception e) {
			Sys.log_fail(e, null);
		}
	}

}
