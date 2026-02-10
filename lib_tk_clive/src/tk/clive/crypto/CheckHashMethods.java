package tk.clive.crypto;

import org.apache.commons.codec.binary.Hex;

import tk.clive.sys.Log;

public class CheckHashMethods {
	public boolean check(Log log) {
		log.println_marg("========================================");
		log.println_marg("Chechking crypto methods\n");
		//
		boolean v = true;
		byte[] m;
		byte[] h;
		// ---------------------------------------------------------------------
		final String TEST_TEXT = "The quick brown fox jumps over the lazy dog";
		//
		final String TEST_SHA256 = "D7A8FBB307D7809469CA9ABCB0082E4F8D5651E46D3CDB762D02D0BF37C9E592";
		final String TEST_SHA384 = "CA737F1014A48F4C0B6DD43CB177B0AFD9E5169367544C494011E3317DBF9A50"
				/*            */ + "9CB1E5DC1E85A941BBEE3D7F2AFBC9B1";
		final String TEST_SHA512 = "07E547D9586F6A73F73FBAC0435ED76951218FB7D0C8D788A309D785436BBB64"
				/*            */ + "2E93A252A954F23912547D1E8A3B5ED6E1BFD7097821233FA0538F3DB854FEE6";
		m = TEST_TEXT.getBytes();
		//
		h = Hash.make_sha256(m);
		v &= compStrings(log, TEST_SHA256, Hex.encodeHexString(h, false), "SHA256");

		h = Hash.make_sha384(m);
		v &= compStrings(log, TEST_SHA384, Hex.encodeHexString(h, false), "SHA384");

		h = Hash.make_sha512(m);
		v &= compStrings(log, TEST_SHA512, Hex.encodeHexString(h, false), "SHA512");
		// ---------------------------------------------------------------------
		final String TEST_DHASH = "hello";
		final String TEST_DSHA256_1 = "2CF24DBA5FB0A30E26E83B2AC5B9E29E1B161E5C1FA7425E73043362938B9824";
		final String TEST_DSHA256_2 = "9595C9DF90075148EB06860365DF33584B75BFF782A510C6CD4883A419833D50";

		m = TEST_DHASH.getBytes();

		h = Hash.make_sha256(m);
		v &= compStrings(log, TEST_DSHA256_1, Hex.encodeHexString(h, false), "DSHA256_1");
		h = Hash.make_sha256(h);
		v &= compStrings(log, TEST_DSHA256_2, Hex.encodeHexString(h, false), "DSHA256_2");
		// ---------------------------------------------------------------------
		log.println_marg("");
		log.println_marg(String.format("test %s", v ? "passed" : ": ** failed"));
		log.println_marg("========================================\n");
		return v;
	}

	public boolean compStrings(Log log, String s1, String s2, String iden) {
		boolean v = s1.equals(s2);
		log.println_marg(String.format("%s: %s", iden, v ? "ok" : ": ** failed"));
		return v;
	}

}
