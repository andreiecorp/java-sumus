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

public class Algo_1 {
	Configuration config;

	public Algo_1(Configuration config) throws IOException {
		this.config = config;

		int P = config.getInt("P", 5);
		int No = config.getInt("No", P * 10);
		int Na = config.getInt("Na", No);

		// загрузка вектора значений
		double[] z;
		final int N;
		{
			String finpName = config.getString("finp", "finp.txt"); // имя входного файла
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
			//
			N = list.size();
			z = Linear.vector(N);
			for (int n = 0; n < N; n++)
				z[n] = list.get(n);
		}

		// вычисление оценки МО и центрированной последовательности
		double[] z_me = Linear.vector(N);
		double[] z_o = Linear.vector(N);
		for (int n = 0; n < N; n++) {
			double d = 0;
			for (int j = 0; j < No; j++) {
				int i = n - j;
				if (i >= 0)
					d += z[i];
			}
			z_me[n] = d / No;
			z_o[n] = z[n] - z_me[n];
		}

		// вычисление оценки Дисперсии
		double[] z_dis = Linear.vector(N);
		for (int n = 0; n < N; n++) {
			double d = 0;
			for (int j = 0; j < No; j++) {
				int i = n - j;
				if (i >= 0)
					d += z_o[i] * z_o[i];
			}
			z_dis[n] = d / No;
		}

		// вычисление оценки АКФ
		double[][] ro = Linear.matrix(N, P + 1);
		for (int n = 0; n < N; n++) {
			double kappa = 1.0 / (Na * z_dis[n]);
			double[] ro_n = ro[n];
			for (int k = 0; k < P + 1; k++) {
				double d = 0;
				for (int j = 0; j < Na; j++) {
					int i0 = n - j;
					int i1 = i0 - k;
					if (i1 >= 0 && i0 >= 0)
						d += z_o[i0] * z_o[i1];
				}
				ro_n[k] = kappa * d;
			}
		}

		// вычисление коэффициентов прогноза
		double[][] phi = Linear.matrix(N, P);
		//
		double[][] ropp = Linear.matrix(P, P);
		double[] rop = Linear.vector(P);
		for (int n = 0; n < N; n++) {
			double[] ron = ro[n];
			// заполнение матрицы и вектора свободных членов
			fill_matrix_simm_diag(ro[n], ropp);
			System.arraycopy(ron, 1, rop, 0, P);
			// решение
			Linear.decide_GaussianElimination(ropp, rop);
			phi[n] = Linear.copy(rop);
		}

		// вычисление прогноза
		double[] zf = Linear.vector(N);
		for (int n = 0; n < N; n++) {
			double[] phi_n = phi[n];
			double d = (n - 1 < 0) ? 0 : z_me[n - 1];
			for (int j = 0; j < P; j++)
				d += phi_n[j] * phi_n[j];
			zf[n] = d;
		}

		///////////////////////

		String foutName = config.getString("fout", "fout.txt");
		PrintWriter fout = new PrintWriter(new BufferedWriter(new FileWriter(foutName)));

		fout.printf("%s" + delim, "n");
		for (int j = 0; j < N; j++)
			fout.printf("%d" + delim, j);
		fout.println();
		vector_out(fout, "z", z);
		vector_out(fout, "z_me", z_me);
		vector_out(fout, "z_o", z_o);
		vector_out(fout, "z_dis", z_dis);
		fout.println();
		matrix_out_t(fout, "ro", ro);
		fout.println();
		matrix_out_t(fout, "phi", phi);
		fout.println();
		vector_out(fout, "zf", zf);

		fout.close();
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

}
