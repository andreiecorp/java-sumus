package btc_index;

public class DynamicLongs {
	public long[] a;
	public int length = 0;

	public DynamicLongs(int capacity) {
		a = new long[capacity];
	}

	public void set_capacity_nocopy(int capacity) {
		if (a.length >= capacity)
			return;
		a = new long[capacity];
	}

	public void set_capacity(int capacity) {
		if (a.length >= capacity)
			return;
		long[] b = new long[capacity];
		System.arraycopy(a, 0, b, 0, length);
		a = b;
	}

	public void add(int v) {
		if (a.length <= length)
			set_capacity(length * 2);
		a[length++] = v;
	}

}
