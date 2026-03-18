package com.ontariotechu.sofe3980U;

import java.io.FileReader;
import java.util.List;

import com.opencsv.CSVReader;
import com.opencsv.CSVReaderBuilder;

public class App
{
    public static void main(String[] args)
    {
        String filePath = "model.csv";
        FileReader filereader;
        List<String[]> allData;

        try {
            filereader = new FileReader(filePath);
            CSVReader csvReader = new CSVReaderBuilder(filereader).withSkipLines(1).build();
            allData = csvReader.readAll();
        }
        catch (Exception e) {
            System.out.println("Error reading the CSV file");
            return;
        }

        double epsilon = 1e-12;
        double CE = 0;

        // 5×5 confusion matrix
        int[][] cm = new int[5][5];

        for (String[] row : allData) {

            // true class (1–5)
            int y_true = Integer.parseInt(row[0]);

            // predicted probabilities
            double[] probs = new double[5];
            for (int i = 0; i < 5; i++) {
                probs[i] = Double.parseDouble(row[i + 1]);
            }

            // Cross entropy: -log(p_true_class)
            CE += -Math.log(probs[y_true - 1] + epsilon);

            // Prediction = argmax
            int y_pred = argmax(probs) + 1;

            // Fill confusion matrix
            cm[y_pred - 1][y_true - 1]++;
        }

        CE /= allData.size();

        // Print results
        System.out.println("CE =" + CE);
        System.out.println("Confusion matrix");
        System.out.println("\t\t\ty=1\ty=2\ty=3\ty=4\ty=5");

        for (int i = 0; i < 5; i++) {
            System.out.print("\t\ty^=" + (i + 1));
            for (int j = 0; j < 5; j++) {
                System.out.print("\t" + cm[i][j]);
            }
            System.out.println();
        }
    }

    // Returns index of max value
    public static int argmax(double[] arr)
    {
        int idx = 0;
        double max = arr[0];

        for (int i = 1; i < arr.length; i++) {
            if (arr[i] > max) {
                max = arr[i];
                idx = i;
            }
        }
        return idx;
    }
}