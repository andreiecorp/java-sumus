package btc_index;

import java.nio.ByteBuffer;

public class DynamicByteBuffer {
	public byte[] b;
	public ByteBuffer bb;

	public DynamicByteBuffer(int capacity) {
		bb = ByteBuffer.wrap(b = new byte[capacity]);
	}

	public void set_capacity(int capacity) {
		if (capacity <= b.length)
			return;
		bb = ByteBuffer.wrap(b = new byte[capacity]);
	}
}
