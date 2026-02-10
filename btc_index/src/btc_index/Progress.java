package btc_index;

import tk.clive.Sys;

public class Progress {
	final long max;

	final int gra;
	int cur = 0;

	public Progress(long max) {
		this.gra = 100;
		this.max = max;
	}

	public Progress(int gra, long max) {
		this.gra = gra;
		this.max = max;
	}

	public long pos(long pos) {
		int cur = (int) (gra * pos / max);
		for (; this.cur < cur; this.cur++)
			Sys.msg(".");
		return pos;
	}

	public void finis() {
		pos(max);
		Sys.msg("\n");
	}
}
