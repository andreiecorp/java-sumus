package btc_index;

public class DynamicInts {
	public int[] a;
	public int length = 0;

	public DynamicInts(int capacity) {
		a = new int[capacity];
	}

	public void set_capacity(int capacity) {
		if (a.length >= capacity)
			return;
		int[] b = new int[capacity];
		System.arraycopy(a, 0, b, 0, length);
		a = b;
	}

	public void add(int v) {
		if (a.length <= length)
			set_capacity(length * 2);
		a[length++] = v;
	}

}
