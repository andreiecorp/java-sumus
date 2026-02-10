package tk.clive.Dynamic;

import java.nio.ByteBuffer;

public class DynamicInt2Long extends Dynamic {
	public static class Record implements Item {
		public int int1;
		public int int2;
		public long long1;

		@Override
		public void put(ByteBuffer bbuf) {
			bbuf.putInt(int1);
			bbuf.putInt(int2);
			bbuf.putLong(long1);
		}

		@Override
		public void get(ByteBuffer bbuf) {
			int1 = bbuf.getInt();
			int2 = bbuf.getInt();
			long1 = bbuf.getLong();
		}
	}

	public DynamicInt2Long() {
		super(2 * Integer.BYTES + Long.BYTES);
	}

}
