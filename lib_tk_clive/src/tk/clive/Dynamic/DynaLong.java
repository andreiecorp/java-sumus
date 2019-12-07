package tk.clive.Dynamic;

public class DynaLong {
	public long[] v;
	public int length;

	public DynaLong(int length) {
		v = new long[this.length = length];
	}

	public void set_length(int length) {
		if (v.length < length)
			v = new long[length];
		this.length = length;
	}

}
