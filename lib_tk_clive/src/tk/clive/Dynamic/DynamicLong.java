package tk.clive.Dynamic;

import java.nio.ByteBuffer;

public class DynamicLong extends Dynamic {
	public static class Record implements Item {
		public long long1;

		@Override
		public void put(ByteBuffer bbuf) {
			bbuf.putLong(long1);
		}

		@Override
		public void get(ByteBuffer bbuf) {
			long1 = bbuf.getLong();
		}
	}

	public DynamicLong() {
		super(Long.BYTES);
	}

}
