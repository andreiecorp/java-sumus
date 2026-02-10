package tk.clive.Dynamic;

public class DynaBytes {
	public byte[] b = new byte[0x100];

	public void capacity(int length) {
		if (b.length < length)
			b = new byte[length];
	}
}
