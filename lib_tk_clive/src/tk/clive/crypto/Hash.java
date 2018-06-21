package tk.clive.crypto;

import java.nio.ByteBuffer;

public class Hash {
	public static final byte[] ZERO = new byte[32];

	public static byte[] make_sha256(byte[] data) {
		return org.apache.commons.codec.digest.DigestUtils.sha256(data);
	}

	public static byte[] make_sha384(byte[] data) {
		return org.apache.commons.codec.digest.DigestUtils.sha384(data);
	}

	public static byte[] make_sha512(byte[] data) {
		return org.apache.commons.codec.digest.DigestUtils.sha512(data);
	}

	public static byte[] make_sha256_d(byte[] data) {
		data = make_sha256(data);
		data = make_sha256(data);
		return data;
	}

	// ---------------------------------
	static final int SIZE = 32;

	public final byte[] hash = new byte[SIZE];

	public static int size() {
		return SIZE;
	}

	public long offset;

	public void load_sha256(byte[] data) {
		data = make_sha256(data);
		System.arraycopy(data, 0, hash, 0, hash.length);
	}

	public void load_sha256_d(byte[] data) {
		data = make_sha256_d(data);
		System.arraycopy(data, 0, hash, 0, hash.length);
	}

	public void get(ByteBuffer bbuf) {
		bbuf.get(hash);
	}

	public void put(ByteBuffer bbuf) {
		bbuf.put(hash);
	}
}
