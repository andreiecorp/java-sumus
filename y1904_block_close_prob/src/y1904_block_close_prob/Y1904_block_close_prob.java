package y1904_block_close_prob;

import team.sumus.Config_ini;
import team.sumus.Sys;

public class Y1904_block_close_prob {

	public static void main(String[] args) {
		Config_ini cfg = new Config_ini(args);
		new Y1904_block_close_prob(cfg);
	}

	public Y1904_block_close_prob(Config_ini cfg) {
		Sys.root = cfg.get_string("root", ".");
		String action = cfg.get_string("action", "?").toLowerCase();
		if (!action.equals("block_close_prob")) {
			Sys.log("** unknown action\n");
			return;
		}
		//
		Sys.log_time(">> START >> %s\n", action);
		// ---------------------------------------------------------------------
		for (int m = 4; m <= 10; m++) {
			int mp0 = m * 3 / 4 - 1;
			mp0 = mp0 < 1 ? 1 : mp0;
			for (int mp = mp0; mp <= m; mp++) {
				for (int n = 32; n <= 32; n += 16) {  // 64
					for (int np = 32; n <= 64; n += 1) {
//						double r = eval(n, np, m, mp);
//			Sys.log("eval: n=%d, n'=%d, m=%d, m'=%d, P=%f\n", n, np, m, mp, r);
						Sys.log("%d %d %d %d",m,mp,n,np);
						eval(n, np, m, mp);
						Sys.log("\n");
					}
				}
			}
		}

		// ---------------------------------------------------------------------
		Sys.log_time("<< FINIS <<\n");
		Sys.log_set(null);
	}

	/**
	 * Подсчёт количества подходящих сочетаний
	 * 
	 * @param n  количество элементов множества A
	 * @param np количество элементов множества A класса <b>prim</b> (дейстующие)
	 * @param m  количество элементов множества B (кортеж)
	 * @param mp требуемое минимальное количество элементов класса <b>prim</b> в
	 *           множестве B
	 * @return
	 */
	double eval(int n, int np, int m, int mp) {
		int[] a = new int[m];
		for (int i = 0; i < m; i++)
			a[i] = i;
		//
		long k0 = comb(n, m);
		long k1 = 0;
		do {
			boolean ok = a[mp - 1] < np;
			if (!ok) {
//				log(a, ok);
				break;
			}
			k1++;
		} while (next(a, n));
		Sys.log(" %d %d", k1, k0);
		return (double) k1 / k0;
	}

	void log(int[] a, boolean ok) {
		final int m = a.length;
		for (int i = 0; i < m; i++)
			Sys.log(" %d", a[i]);
		if (!ok)
			Sys.log(" ** stop");
		Sys.log("\n");
	}

	boolean next(int[] a, int n) {
		final int m = a.length;
		int v = n - 1;
		for (int i = m - 1; i >= 0; i--, v--) {
			if (a[i] < v) {
				v = ++a[i];
				for (int j = i + 1; j < m; j++)
					a[j] = ++v;
				return true;
			}
		}
		return false;
	}

	/**
	 * Перемножает числа диапазона.
	 * 
	 * @param n0 первое число диапазона
	 * @param n1 последнее число диапазона
	 * @return произведение
	 */
	long fact(int n0, int n1) {
		long f = 1;
		for (int i = n0; i <= n1; i++)
			f *= i;
		return f;
	}

	/**
	 * Возвращает количество сочетаний (комбинаций) из <b>m</b> элементов множества
	 * из <b>n</b> элементов
	 * 
	 * @param n количество элементов исходного множества
	 * @param m количество элементов в комбинации
	 * @return количество сочетаний
	 */
	long comb(int n, int m) {
		int nm = n - m;
		if (m < nm)
			return fact(nm + 1, n) / (fact(2, m));
		else
			return fact(m + 1, n) / (fact(2, nm));
	}

	double factd(int n0, int n1) {
		double f = 1.0;
		for (int i = n0; i <= n1; i++)
			f *= i;
		return f;
	}

	double combd(int n, int m) {
		int nm = n - m;
		if (m < nm)
			return factd(nm + 1, n) / (fact(2, m));
		else
			return factd(m + 1, n) / (fact(2, nm));
	}
}
