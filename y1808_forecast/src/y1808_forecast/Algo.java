package y1808_forecast;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.apache.commons.configuration2.Configuration;

import team.sumus.maths.Linear;

public class Algo {
	Configuration config;

	final int algo;

	final int P;
	final int N;

	String finpName; // имя входного файла
	String foutName;

	double[] x; // Входная последовательность
	final int X; // Количество значений входной последовательности

	public Algo(Configuration config) throws IOException {
		this.config = config;

		algo = config.getInt("algo", 0);

		P = config.getInt("P", 3);
		N = config.getInt("N", 20);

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

		switch (algo) {
		case 1:
			exec_1();
			break;
		case 2:
			exec_2();
			break;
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

	public void exec_2() throws IOException {
		final int O2 = P + N - 1;

		// формируем функцию взвешивания
		double[] w = Linear.vector(N);
		int w_form = config.getInt("w_form", 0);
		switch (w_form) {
		case 0:
			Arrays.fill(w, 1);
			break;
		case 1:
			for (int i = 0; i < N; i++)
				w[i] = N - i;
			break;
		default:
			return;
		}
		Linear.vect_normalize(w, w);

		//
//		double[][] a = Linear.matrix(X, P);
		// решение
		// реализация аппроксимации
		double[] y = Linear.vector(X);
		for (int n = O2; n < X; n++) {
			//
			double[][] m = Linear.matrix(P, P);
			double[] c = Linear.vector(P);
			//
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
				c[k] = sum;
			}
			// теперь решим систему
			Linear.decide_GaussianElimination(m, c);
			// теперь сделаем прогноз
			sum = 0;
			for (int i = 0; i < P; i++)
				sum += c[i] * x[n - i - 1];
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
