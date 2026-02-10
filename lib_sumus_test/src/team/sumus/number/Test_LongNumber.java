package team.sumus.number;

import org.junit.*;

import team.sumus.Sys;
import team.sumus.number.LongDecimal;
import team.sumus.number.LongInteger;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.BufferedReader;
import java.io.FileReader;

public final class Test_LongNumber {

	boolean log(String[] arg, String res, String cmp) {
		boolean ok = res.equals(cmp);
		if (!ok) {
			Sys.log("arguments:");
			for (int i = 0; i < arg.length; i++)
				Sys.log("  %s", arg[i]);
			Sys.log("\n  expected:  %s", res);
			Sys.log("\n  received:  %s\n", cmp);
		}
		return ok;
	}

	@Test
	public void test() {
		Sys.log_time("Long Numbers Test\n");
		Sys.log_time(">> START >>\n");
		try {
			String sa, sb, sc;

			BufferedReader finp = new BufferedReader(new FileReader(RandomNumber.fname_test));

			String cntx = "";
			while ((sa = finp.readLine()) != null) {
				sa = sa.trim();
				if (sa.length() == 0)
					continue;
				if (sa.startsWith("[")) {
					cntx = sa;
					Sys.log("%s\n", cntx);
					continue;
				}
				// -------------------------------------------------------------
				if (cntx.equals(RandomNumber.cntx_int)) {
					sc = finp.readLine().trim();
					//
					LongInteger a = LongInteger.create_integer(sa);
					assertTrue(log(new String[] { sa }, sc, a.toString()));
				}
				// -------------------------------------------------------------
				if (cntx.equals(RandomNumber.cntx_int_add)) {
					sb = finp.readLine().trim();
					sc = finp.readLine().trim();
					//
					LongInteger a = LongInteger.create_integer(sa);
					LongInteger b = LongInteger.create_integer(sb);
					a.add(b);
					assertTrue(log(new String[] { sa, sb }, sc, a.toString()));
				}
				// -------------------------------------------------------------
				if (cntx.equals(RandomNumber.cntx_int_sub)) {
					sb = finp.readLine().trim();
					sc = finp.readLine().trim();
					//
					LongInteger a = LongInteger.create_integer(sa);
					LongInteger b = LongInteger.create_integer(sb);
					a.sub(b);
					assertTrue(log(new String[] { sa, sb }, sc, a.toString()));
				}
				// -------------------------------------------------------------
				if (cntx.equals(RandomNumber.cntx_int_mul)) {
					sb = finp.readLine().trim();
					sc = finp.readLine().trim();
					//
					LongInteger a = LongInteger.create_integer(sa);
					LongInteger b = LongInteger.create_integer(sb);
					a.mul(b);
					assertTrue(log(new String[] { sa, sb }, sc, a.toString()));
				}
				// -------------------------------------------------------------
				if (cntx.equals(RandomNumber.cntx_int_div)) {
					sb = finp.readLine().trim();
					sc = finp.readLine().trim();
					//
					LongInteger a = LongInteger.create_integer(sa);
					LongInteger b = LongInteger.create_integer(sb);
					if (b.signum() == 0) {
						assertTrue(log(new String[] { sa, sb }, sc, "NA"));
					} else {
						a.div(b, true);
						assertTrue(log(new String[] { sa, sb }, sc, a.toString()));
					}
				}
				// -------------------------------------------------------------
				if (cntx.equals(RandomNumber.cntx_dec)) {
					sc = finp.readLine().trim();
					//
					LongDecimal a = LongDecimal.create_decimal(sa);
					assertTrue(log(new String[] { sa }, sc, a.toString()));
				}
				// -------------------------------------------------------------
				if (cntx.equals(RandomNumber.cntx_dec_sub)) {
					sb = finp.readLine().trim();
					sc = finp.readLine().trim();
					//
					LongDecimal a = LongDecimal.create_decimal(sa);
					LongDecimal b = LongDecimal.create_decimal(sb);
					a.sub(b);
					assertTrue(log(new String[] { sa, sb }, sc, a.toString()));
				}
				// -------------------------------------------------------------
				if (cntx.equals(RandomNumber.cntx_dec_mul)) {
					sb = finp.readLine().trim();
					sc = finp.readLine().trim();
					//
					LongDecimal a = LongDecimal.create_decimal(sa);
					LongDecimal b = LongDecimal.create_decimal(sb);
					a.mul(b);
					assertTrue(log(new String[] { sa, sb }, sc, a.toString()));
				}
				// -------------------------------------------------------------
				if (cntx.equals(RandomNumber.cntx_dec_div)) {
					sb = finp.readLine().trim();
					sc = finp.readLine().trim();
					//
					LongDecimal a = LongDecimal.create_decimal(sa);
					LongDecimal b = LongDecimal.create_decimal(sb);
					if (b.signum() == 0) {
						assertTrue(log(new String[] { sa, sb }, sc, "NA"));
					} else {
						a.div(b, true);
						assertTrue(log(new String[] { sa, sb }, sc, a.toString()));
					}
				}
				// -------------------------------------------------------------
			}

			finp.close();
		} catch (Exception e) {
			Sys.log_error(e, "");
		}
		Sys.log_time("<< FINIS <<\n");
	}

}
