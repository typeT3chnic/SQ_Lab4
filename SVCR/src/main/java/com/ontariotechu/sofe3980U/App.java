package com.ontariotechu.sofe3980U;

import java.io.FileReader;
import java.util.List;

import com.opencsv.CSVReader;
import com.opencsv.CSVReaderBuilder;

public class App
{
    public static void main(String[] args)
    {
        double[] m1 = evaluate("model_1.csv");
        double[] m2 = evaluate("model_2.csv");
        double[] m3 = evaluate("model_3.csv");

		System.out.println("for model_1.csv");
		System.out.printf("\tMSE =%.8f%n", m1[0]);
		System.out.printf("\tMAE =%.8f%n", m1[1]);
		System.out.printf("\tMARE =%.8f%n", m1[2]);

		System.out.println("for model_2.csv");
		System.out.printf("\tMSE =%.8f%n", m2[0]);
		System.out.printf("\tMAE =%.8f%n", m2[1]);
		System.out.printf("\tMARE =%.8f%n", m2[2]);

		System.out.println("for model_3.csv");
		System.out.printf("\tMSE =%.8f%n", m3[0]);
		System.out.printf("\tMAE =%.8f%n", m3[1]);
		System.out.printf("\tMARE =%.8f%n", m3[2]);

        System.out.println("According to MSE, The best model is " + best(m1[0], m2[0], m3[0]));
        System.out.println("According to MAE, The best model is " + best(m1[1], m2[1], m3[1]));
        System.out.println("According to MARE, The best model is " + best(m1[2], m2[2], m3[2]));
    }

    public static double[] evaluate(String filePath)
    {
        FileReader filereader;
        List<String[]> allData;

        try {
            filereader = new FileReader(filePath);
            CSVReader csvReader = new CSVReaderBuilder(filereader).withSkipLines(1).build();
            allData = csvReader.readAll();
        }
        catch (Exception e) {
            System.out.println("Error reading " + filePath);
            return new double[]{0,0,0};
        }

        double mse = 0;
        double mae = 0;
        double mare = 0;
        double epsilon = 1e-8;
        int n = 0;

        for (String[] row : allData) {
            float y = Float.parseFloat(row[0]);
            float yhat = Float.parseFloat(row[1]);

            double error = y - yhat;

            mse += error * error;
            mae += Math.abs(error);
            mare += Math.abs(error) / (Math.abs(y) + epsilon);

            n++;
        }

        mse /= n;
        mae /= n;
        mare /= n;

        return new double[]{mse, mae, mare};
    }

    public static String best(double a, double b, double c)
    {
        if (a < b && a < c) return "model_1.csv";
        if (b < a && b < c) return "model_2.csv";
        return "model_3.csv";
    }
}