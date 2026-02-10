package tk.clive.sys;

import java.io.PrintStream;
import java.time.LocalTime;

public class Log {
	public final PrintStream out1;
	public final PrintStream out2;

	public boolean on = true;
	public String marg = "";

	public Log(PrintStream out1, PrintStream out2, String marg, boolean on) {
		this.out1 = out1;
		this.out2 = out2;
		this.marg = marg;
		this.on = on;
	}

	public Log(PrintStream out1, PrintStream out2) {
		this.out1 = out1;
		this.out2 = out2;
	}

	public Log(PrintStream out) {
		this(out, null);
	}

	public Log() {
		this(System.out, null);
	}

	public Log copy() {
		return new Log(out1, out2, marg, on);
	}

	public Log copy(String marg) {
		return new Log(out1, out2, this.marg + marg, on);
	}

	public void print(String s) {
		if (!on)
			return;
		if (out1 != null)
			out1.print(s);
		if (out2 != null)
			out2.print(s);
	}

	public void println() {
		print("\n");
	}

	public void println_marg_time(String s) {
		print(String.format("%s%s%tT\n", marg, s, LocalTime.now()));
	}

	public void println_marg(String s) {
		print(String.format("%s%s\n", marg, s));
	}

	public void println_marg_hex(byte[] data, int lineSize) {
		for (int i = 0; i < data.length; i++) {
			if (i % lineSize == 0) {
				if (i != 0)
					println();
				print(marg);
			}
			print(String.format("%02X", data[i]));
			if (i + 1 < data.length)
				print(".");
		}
		println();
		return;
	}

}
