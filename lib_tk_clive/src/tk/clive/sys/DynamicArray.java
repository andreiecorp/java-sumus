package tk.clive.sys;

import java.nio.ByteBuffer;

public abstract class DynamicArray {
	static int INIT_CAPACITY = 1;// 1024;
	static int GROW_FACTOR10 = 15;
	//
	protected final int itemSize;
	protected int capacity;
	protected int limit = 0;
	//
	protected byte[] arr;
	protected ByteBuffer bbuf;

	public DynamicArray(int itemSize) {
		this.itemSize = itemSize;
		setup_array(INIT_CAPACITY);
	}

	void setup_array(int capa) {
		capacity = capa;
		arr = new byte[capacity * itemSize];
		bbuf = ByteBuffer.wrap(arr);
		System.out.printf("limit= %d, capacity= %d, size= %d\n", limit, capacity, arr.length);
	}

	public void access_index(int indx) {
		// is index inside limit?
		if (indx < limit)
			return;
		// save current limit, set new limit
		int climit = limit;
		limit = indx + 1;
		// is new limit inside capacity?
		if (limit <= capacity)
			return;
		// increase capacity value
		int ncapa = capacity;
		while (ncapa < limit) {
			int zcapa = ncapa * GROW_FACTOR10 / 10;
			ncapa = ncapa < zcapa ? zcapa : ncapa + 1;
		}
		// set new capacity and copy current data
		byte[] carr = arr; // save current array
		setup_array(ncapa);
		System.arraycopy(carr, 0, arr, 0, climit * itemSize);
		// set bbuf position to required index
		bbuf.position(indx * itemSize);
	}

}
