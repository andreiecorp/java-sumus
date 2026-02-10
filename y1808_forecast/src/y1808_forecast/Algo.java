package y1808_forecast;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;

import org.apache.commons.configuration2.Configuration;

import team.sumus.maths.Linear;

public class Algo {
	Configuration config;

	final int algo;

	final int P;
	final int N;
	final int Xq;
	final int Mq;
	final int Xd;
	final int Dx;
	final double Dq;

	String finpName; // имя входного файла
	String foutName;

	double[] x; // Входная последовательность
	final int X; // Количество значений входной последовательности

	public Algo(Configuration config) throws IOException {
		this.config = config;

		algo = config.getInt("algo", 0);

		P = config.getInt("P", 3);
		N = config.getInt("N", 20);
		Xq = config.getInt("Xq", -1); // "-1" означает режим непрерывного получения коэффициентов
		Mq = config.getInt("Mq", 1);
		Xd = config.getInt("Xd", -1); // "-1" означает отсутствие искажения
		Dx = config.getInt("Dx", 10);
		Dq = config.getDouble("Dq", 1.0);

		finpName = config.getString("finp", "finp.txt");
		foutName = config.getString("fout", "fout.txt");

		// загрузка вектора значений
		BufferedReader finp = new BufferedReader(new FileReader(finpName));
		List<Double> list = new ArrayList<Double>();
		String s;
		while ((s = finp.readLine()) != null) {
			s = s.trim();
			if (s.length() == 0)
				continue;
			list.add(Double.parseDouble(s));
		}
		finp.close();
		X = list.size();
		x = Linear.vector(X);
		for (int n = 0; n < X; n++)
			x[n] = list.get(n);

		// Введение искажения
		if (Xd >= 0) {
			for (int n = 0; n < Dx; n++)
				x[Xd + n] *= Dq;
		}

		switch (algo) {
		case 1:
			exec_1();
			break;
		case 2:
			exec_2();
			break;
		// case 3: exec_3(); break;
		default:
			break;
		}
	}

	public void exec_1() throws IOException {
		final int O1 = N - 1;
		final int O2 = O1 + P;

		// вычисление оценки МО
		double[] m0x = Linear.vector(X);
		for (int n = O1; n < X; n++) {
			double dd = 0;
			for (int i = 0; i < N; i++)
				dd += x[n - i];
			m0x[n] = dd / N;
		}

		// вычисление оценки АКФ
		double[] m2x = Linear.vector(X);
		double[][] r = Linear.matrix(X, P + 1);
		for (int n = O2; n < X; n++) {
			double[] rn = r[n];
			double m2xn = 0;
			for (int k = 0; k <= P; k++) {
				int nk = n - k;
				double m0xn = m0x[n];
				double m0xnk = m0x[nk];
				double dd = 0;
				for (int i = 0; i < N; i++)
					dd += (x[n - i] - m0xn) * (x[nk - i] - m0xnk);
				if (k == 0)
					m2x[n] = m2xn = dd;
				rn[k] = dd / m2xn;
			}
		}

		// Составление системы уравнений. АКФ выступает как "вес" значения
		double[][] a = Linear.matrix(X, P);
		for (int n = O2; n < X; n++) {
			double[] c = Linear.vector(P);
			double[][] m = Linear.matrix(P, P);
			for (int i = 0; i < P; i++) {
				double[] rn = r[n];
				for (int j = 0; j < P; j++)
					m[i][j] = i > j ? rn[i - j] : rn[j - i];
				c[i] = rn[P];
			}
			Linear.decide_GaussianElimination(m, c);
			a[n] = c;
		}

		// реализация аппроксимации
		double[] y = Linear.vector(X);
		for (int n = O2; n < X; n++) {
			double[] fn = a[n];
			double dd = 0;
			for (int i = 0; i < P; i++)
				dd += x[n - 1 - i] * fn[i];
			y[n] = dd;
		}

		///////////////////////

		PrintWriter fout = new PrintWriter(new BufferedWriter(new FileWriter(foutName)));

		fout.printf("%s\n\n", "Yule-Walker autoregression");
		fout.printf("%s" + delim, "n");
		for (int j = 0; j < X; j++)
			fout.printf("%d" + delim, j);
		fout.println();
		vector_out(fout, "x", x);
		vector_out(fout, "y", y);
		vector_out(fout, "m0x", m0x);
		vector_out(fout, "m2x", m2x);

		fout.println();
		matrix_out_t(fout, "r", r);
		fout.println();
		matrix_out_t(fout, "a", a);

		fout.close();
	}

	/**
	 * Нахождение коэффициентов AR без свободного члена a[0] методом OLS
	 * 
	 * @param x базовая последовательность
	 * @param n предел сбора информации, точка следующая за последней
	 * @param N количество точек
	 * @param a результат - набор коэффициентов AR (без свободного члена)
	 */
	static void solve_ar_quots__a1(double[] x, int n, int N, double[] a) {
		final int P = a.length;
		double[][] m = Linear.matrix(P, P);

		double sum;
		for (int k = 0; k < P; k++) {
			for (int i = 0; i < P; i++) {
				sum = 0;
				for (int j = 0; j < N; j++)
					sum += x[n - 1 - k - j] * x[n - 1 - i - j];
				m[k][i] = sum;
			}
			//
			sum = 0;
			for (int j = 0; j < N; j++)
				sum += x[n - j] * x[n - 1 - k - j];
			a[k] = sum;
		}
		Linear.decide_GaussianElimination(m, a);
	}

	void exec_2() throws IOException {
		final int O2;
		double[] a = Linear.vector(P);
		if (Xq >= 0) { // режим разового получения коэффициентов
			O2 = (P - 1) + (N * Mq + Xq);
			//
			// получим эти коэффициенты
			double[] b = Linear.vector(P);
			for (int s = 0; s < Mq; s++) {
				int On = Xq + N * s + (1 + P - 1 + N - 1);
				solve_ar_quots__a1(x, On, N, b);
				Linear.vect_add(a, b, a);
			}
			// Усредним
			Linear.vect_mult_scalar(a, 1.0 / Mq, a);
			//
		} else { // режим непрерывного получения коэффициентов
			O2 = (P - 1) + N;
		}

		//
		// решение
		// реализация аппроксимации
		double[] y = Linear.vector(X);

		for (int n = O2; n < X; n++) {
			double sum;
			if (Xq < 0) // режим непрерывного получения коэффициентов
				solve_ar_quots__a1(x, n, N, a);
			// теперь сделаем прогноз
			sum = 0;
			for (int i = 0; i < P; i++)
				sum += a[i] * x[n - i - 1];
			y[n] = sum;
		}

		//////////////////////////////////
		PrintWriter fout = new PrintWriter(new BufferedWriter(new FileWriter(foutName)));
		fout.printf("%s\n\n", "Least Squares autoregression");

		fout.printf("%s" + delim, "n");
		for (int j = 0; j < X; j++)
			fout.printf("%d" + delim, j);
		fout.println();
		vector_out(fout, "x", x);
		vector_out(fout, String.format("y, N=%d, P=%d", N, P), y);

		fout.close();
	}

	public void exec_3() throws IOException {
		final int O2 = P + N - 1;

		//
		// решение
		double[][] a = Linear.matrix(P, X);
		// реализация аппроксимации
		double[] y = Linear.vector(X);
		for (int n = O2; n < X; n++) {
			//
			double[][] m = Linear.matrix(P, P);
			double[] c = Linear.vector(P);
			//
			double sum;
			{ //// k = 0
				{ //// i = 0
					m[0][0] = N;
				}
				for (int i = 1; i < P; i++) {
					// i > 0
					sum = 0;
					for (int j = 0; j < N; j++)
						sum += x[n - i - j];
					m[0][i] = sum;
				}

				{
					sum = 0;
					for (int j = 0; j < N; j++)
						sum += x[n - j];
					c[0] = sum;
				}
			}

			for (int k = 1; k < P; k++) {
				// k > 0
				{ // i = 0
					sum = 0;
					for (int j = 0; j < N; j++)
						sum += x[n - k - j];
					m[k][0] = sum;
				}
				for (int i = 1; i < P; i++) {
					sum = 0;
					for (int j = 0; j < N; j++)
						sum += x[n - k - j] * x[n - i - j];
					m[k][i] = sum;
				}
				//
				sum = 0;
				for (int j = 0; j < N; j++)
					sum += x[n - j] * x[n - k - j];
				c[k] = sum;
			}
			// теперь решим систему
			Linear.decide_GaussianElimination(m, c);

			for (int k = 0; k < P; k++)
				a[k][n] = c[k];

			// теперь сделаем прогноз
			sum = c[0];
			for (int i = 1; i < P; i++)
				sum += c[i] * x[n - i];
			y[n] = sum;
		}

		//////////////////////////////////
		PrintWriter fout = new PrintWriter(new BufferedWriter(new FileWriter(foutName)));
		fout.printf("%s\n\n", "Least Squares autoregression");

		fout.printf("%s" + delim, "n");
		for (int j = 0; j < X; j++)
			fout.printf("%d" + delim, j);

		fout.println();
		vector_out(fout, "x", x);
		vector_out(fout, String.format("y, N=%d, P=%d", N, P), y);

		fout.println();
		for (int k = 0; k < P; k++)
			vector_out(fout, String.format("a[%d]", k), a[k]);

		fout.close();
	}

	/**
	 * заполнение матрицы из вектора по формуле m[r,c] = (c >= r) ? v[c-r] : v[r-c]
	 * 
	 * @param v вектор - источник
	 * @param m матрица - получатель
	 */
	static void fill_matrix_simm_diag(double[] v, double[][] m) {
		final int P = m[0].length;
		for (int r = 0; r < P; r++) {
			double[] mr = m[r];
			for (int c = 0; c < P; c++)
				mr[c] = (c >= r) ? v[c - r] : v[r - c];
		}
	}

	static char delim = '\t';

	static void vector_out(PrintWriter fout, String txt, double[] v) {
		fout.printf("%s" + delim, txt);
		for (int j = 0; j < v.length; j++)
			fout.printf("%f" + delim, v[j]);
		fout.println();
	}

	static void matrix_out(PrintWriter fout, String txt, double[][] m) {
		for (int i = 0; i < m.length; i++)
			vector_out(fout, String.format("%s[%d]", txt, i), m[i]);
	}

	static void matrix_out_t(PrintWriter fout, String txt, double[][] m) {
		int I = m.length;
		int J = m[0].length;
		for (int j = 0; j < J; j++) {
			fout.printf("%s[%d]" + delim, txt, j);
			for (int i = 0; i < I; i++)
				fout.printf("%f" + delim, m[i][j]);
			fout.println();
		}
	}

}
