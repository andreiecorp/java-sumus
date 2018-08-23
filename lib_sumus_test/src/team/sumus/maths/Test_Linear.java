package team.sumus.maths;

import static org.junit.jupiter.api.Assertions.assertTrue;
import java.util.Random;
import org.junit.Test;
import team.sumus.Log;

public final class Test_Linear {

	Random rand = new Random(42);

	public double rnd() {
		return rand.nextDouble() * 2 - 1;
	}

	@Test
	public void test() {
		Log.message_time("Linear Algebra Decide Test\n");
		Log.message_time(">> START >>\n");

		Log.message_time("[%s] ...", "Gaussian Elimination");
		for (int iter = 0; iter < 1000; iter++) {
			int dim = rand.nextInt(10) + 2;
			double[][] m = Linear.matrix(dim, dim);
			double[] a = Linear.vector(dim);
			double[] b = Linear.vector(dim);
			for (int i = 0; i < dim; i++) {
				a[i] = rnd();
				//
				double[] t = m[i];
				for (int j = 0; j < dim; j++)
					t[j] = rnd();
			}
			Linear.multiply(m, a, b);
			//
			Linear.decide_GaussianElimination(m, b);
			//
			double diff = Linear.vect_difference(a, b);
			assertTrue(diff < 1e-12);
		}
		Log.message(" ok\n");

		Log.message_time("<< FINIS <<\n");
	}
	
}
