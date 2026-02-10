package tk.clive.Dynamic;

import java.nio.ByteBuffer;

public class DynamicInt2 extends Dynamic {
	public static class Record implements Item {
		public int int1;
		public int int2;

		@Override
		public void put(ByteBuffer bbuf) {
			bbuf.putInt(int1);
			bbuf.putInt(int2);
		}

		@Override
		public void get(ByteBuffer bbuf) {
			int1 = bbuf.getInt();
			int2 = bbuf.getInt();
		}
	}

	public DynamicInt2() {
		super(2 * Integer.BYTES);
	}

}
