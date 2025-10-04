package org.example;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;

public class Main {
    public static void main(String[] args) {
        try {
            double[][] data = readCSVFromResources("data.csv");
            double[] X = data[0];
            double[] P = data[1];

            double sumP = 0;
            for (double p : P)
                sumP += p;

            if (Math.abs(sumP - 1.0) > 0.00001) {
                System.out.println("Сума ймовірностей більша за 1");
            }

            double M = expectation(X, P);
            double D = variance(X, P, M);
            double S = Math.sqrt(D);

            System.out.println("Математичне сподівання: " + M);
            System.out.println("Дисперсія: " + D);
            System.out.println("Середньоквадратичне відхилення: " + S);
        } catch (IOException e) {
            System.err.println("Помилка читання ресурсу: " + e.getMessage());
        }
    }

    private static double[][] readCSVFromResources(String resourceName) throws IOException {
        try (InputStream input = Main.class.getClassLoader().getResourceAsStream(resourceName)) {
            if (input == null) {
                throw new IOException("Ресурс не знайдено: " + resourceName);
            }

            BufferedReader br = new BufferedReader(new InputStreamReader(input, StandardCharsets.UTF_8));
            String line;
            ArrayList<double[]> rows = new ArrayList<>();

            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                double[] values = new double[parts.length];
                for (int i = 0; i < parts.length; i++) {
                    values[i] = Double.parseDouble(parts[i]);
                }
                rows.add(values);
            }

            if (rows.size() < 2) {
                throw new IOException("CSV повинен містити принаймні 2 рядки (X і P)");
            }

            return new double[][]{rows.get(0), rows.get(1)};
        }
    }

    private static double expectation(double[] x, double[] p) {
        double sum = 0;
        for (int i = 0; i < x.length; i++)
            sum += x[i] * p[i];
        return sum;
    }

    private static double variance(double[] x, double[] p, double m) {
        double sum = 0;
        for (int i = 0; i < x.length; i++)
            sum += Math.pow(x[i] - m, 2) * p[i];
        return sum;
    }
}