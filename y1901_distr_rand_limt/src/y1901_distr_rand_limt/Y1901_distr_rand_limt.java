package y1901_distr_rand_limt;

import java.util.Arrays;
import java.util.function.IntConsumer;
import java.util.stream.IntStream;

import team.sumus.Sys;

public class Y1901_distr_rand_limt {

	public static void main(String[] args) {
		// Config_ini cfg = new Config_ini(args);
		// new Y1901_distr_rand_limt(cfg);
		new Y1901_distr_rand_limt();
	}

	final static String actionDRL = "distribution random limit";

	public int max(int[] A) {
		int max = A[0];
		for (int x : A) {
			if (max < x)
				max = x;
		}
		return max;
	}

	public Y1901_distr_rand_limt() {
		/*
		 * cfg.set_action(actionDRL); cfg.set_root(null); cfg.set_log(null);
		 */
		//
		int X = 17; // оценка максимумов, последнее значение включает оставшиеся максимумы
		int N = 1 << 2; // количество возможных значений события
		int M = 1 << 4; // количество событий
		int[] A = new int[N]; // коллекция событий
		int[] B = new int[X]; // коллекция максимумов
		//
		IntConsumer convert_1 = (x) -> {
			A[x]++;
		};

		int R = 1 << 20; // количество повторов
		for (int r = R; r > 0; r--) {
			Arrays.fill(A, 0);
			//
			IntStream ints = Sys.rand.ints(M, 0, N);
			ints.forEach(convert_1);
			//
			int max = max(A);
			max = max < X ? max : X - 1;
			B[max]++;
		}

		System.out.printf("max=\thits=\tcasts=%d\n", R);
		for (int i = 0; i < X; i++) {
			if (B[i] > 0) {
				double p = 1.0 * B[i] / R;
				System.out.printf("%d\t%.12f\n", i, p);
			}
		}

	}

}
