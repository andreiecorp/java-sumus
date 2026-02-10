package y1905_statistics_escort_chances;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

public class Inp {
	StringBuilder sb;
	int pos = 0;

	public Inp(String fileName) throws IOException {
		try (BufferedReader br = new BufferedReader(new FileReader(fileName));) {
			sb = new StringBuilder();
			String line = br.readLine();

			while (line != null) {
				sb.append(line);
				sb.append(" ");
				line = br.readLine();
			}
		}
	}

	int skip_space(boolean yes) {
		while (pos < sb.length()) {
			char c = sb.charAt(pos);
			if (yes != (c == ' ' || c == '\t'))
				break;
			pos++;
		}
		return pos;
	}

	public String get() {
		int p1 = skip_space(true);
		int p2 = skip_space(false);
		return sb.substring(p1, p2);
	}

}
