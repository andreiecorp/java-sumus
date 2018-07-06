package team.sumus;

import java.util.Formatter;

public abstract class Convert {

	public static String bytes_to_string16(byte[] aa, boolean leadingZeroes) {
		if (aa.length == 0)
			return "0";
		//
		Formatter formatter = new Formatter();
		for (int i = aa.length - 1; i >= 0; i--)
			formatter.format("%02x", aa[i]);
		String s = formatter.toString();
		formatter.close();
		//
		if (leadingZeroes)
			return s;
		//
		for (int p = 0; p < s.length(); p++) {
			if (s.charAt(p) != '0')
				return s.substring(p);
		}
		return "0";
	}

}
