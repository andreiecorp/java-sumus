package team.sumus;

import java.io.IOException;
import java.io.RandomAccessFile;

public class FileExt extends RandomAccessFile {
	public FileExt(String fname, String mode) throws Exception {
		super(fname, mode);
	}

	public FileExt(String fname) throws Exception {
		super(fname, "rw");
	}

	public void append(long pos) {
		try {
			setLength(pos);
			seek(pos);
		} catch (Exception e) {
			Sys.log_error(e, null);
		}
	}

	public long get_pointer() {
		try {
			return getFilePointer();
		} catch (IOException e) {
			Sys.log_error(e, null);
			return -1;
		}
	}

	void clear() {
		try {
			setLength(0);
			seek(0);
		} catch (Exception e) {
			Sys.log_error(e, null);
		}
	}

}
