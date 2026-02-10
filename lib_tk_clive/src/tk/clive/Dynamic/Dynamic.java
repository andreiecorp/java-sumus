package tk.clive.Dynamic;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class Dynamic {
	public interface Item {
		public void put(ByteBuffer bbuf);

		public void get(ByteBuffer bbuf);

	}

	//
	static int INIT_CAPACITY = 1024;
	static int GROW_FACTOR10 = 15;
	//
	protected final int itemSize;
	protected int capacity;
	public int limit = 0;
	//
	public ByteBuffer bbuf;

	//
	public Dynamic(int itemSize) {
		this.itemSize = itemSize;
		setup_array(INIT_CAPACITY);
	}

	void setup_array(int capa) {
		capacity = capa;
		bbuf = ByteBuffer.wrap(new byte[capacity * itemSize]);
	}

	void setup_array(byte[] data) {
		limit = capacity = data.length / itemSize;
		bbuf = ByteBuffer.wrap(data);
	}

	public void access_index(int indx) {
		try {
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
			byte[] carr = bbuf.array(); // save current array
			setup_array(ncapa);
			byte[] narr = bbuf.array(); // get new array
			System.arraycopy(carr, 0, narr, 0, climit * itemSize);
		} finally {
			// set bbuf position to required index
			bbuf.position(indx * itemSize);
		}
	}

	public void get_item(Item item, int indx) {
		access_index(indx);
		item.get(bbuf);
	}

	public void put_item(Item item, int indx) {
		access_index(indx);
		item.put(bbuf);
	}

	public int add_item(Item item) {
		int indx = limit;
		access_index(indx);
		item.put(bbuf);
		return indx;
	}

	public boolean load_file(String fname) {
		try {
			Path path = Paths.get(fname);
			setup_array(Files.readAllBytes(path));
		} catch (IOException e1) {
			return false;
		}
		return true;
	}

	public boolean save_file(String fname) {
		int size = limit * itemSize;
		byte[] data = new byte[size];
		System.arraycopy(bbuf.array(), 0, data, 0, size);
		//
		try {
		Path path = Paths.get(fname);
			Files.write(path, data, java.nio.file.StandardOpenOption.CREATE);
		} catch (IOException e) {
			return false;
		}
		return true;
	}

}
