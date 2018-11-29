package y1811_histogram;

public class Histogram {
	public final int[] h;
	public final long mini;
	public final long maxi;
	final double norm;

	public Histogram(int nmbrIntv, long mini, long maxi) {
		this.h = new int[nmbrIntv];
		this.mini = mini;
		this.maxi = maxi;
		this.norm = (nmbrIntv - 2.0) / (maxi - mini);
	}

	public long get_lim(int pos) {
		return Math.round(pos * (maxi - mini) / (h.length - 1.0)) + mini;
	}

	public void set(long v) {
		int p = (int) Math.round((v - mini) * norm + 0.5);
		if (p < 0)
			p = 0;
		else if (p > h.length - 1)
			p = h.length - 1;
		h[p]++;
	}
	
}
