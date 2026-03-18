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

        printResults("model_1.csv", m1);
        printResults("model_2.csv", m2);
        printResults("model_3.csv", m3);

        System.out.println("According to BCE, The best model is " + bestLower(m1[0], m2[0], m3[0]));
        System.out.println("According to Accuracy, The best model is " + bestHigher(m1[1], m2[1], m3[1]));
        System.out.println("According to Precision, The best model is " + bestHigher(m1[2], m2[2], m3[2]));
        System.out.println("According to Recall, The best model is " + bestHigher(m1[3], m2[3], m3[3]));
        System.out.println("According to F1 score, The best model is " + bestHigher(m1[4], m2[4], m3[4]));
        System.out.println("According to AUC ROC, The best model is " + bestHigher(m1[5], m2[5], m3[5]));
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
            return new double[]{0,0,0,0,0,0};
        }

        double epsilon = 1e-15;
        double bce = 0;

        int TP = 0, FP = 0, FN = 0, TN = 0;

        double[] y_true_arr = new double[allData.size()];
        double[] y_pred_arr = new double[allData.size()];
        int idx = 0;

        for (String[] row : allData) {
            int y = Integer.parseInt(row[0]);
            double p = Double.parseDouble(row[1]);

            y_true_arr[idx] = y;
            y_pred_arr[idx] = p;
            idx++;

            // Clamp probability to avoid log(0)
            p = Math.max(epsilon, Math.min(1 - epsilon, p));

            // BCE - sum of losses without negation
            double loss = y * Math.log(p) + (1 - y) * Math.log(1 - p);
            bce += loss;

            // Confusion matrix
            int y_hat = (p >= 0.5) ? 1 : 0;

            if (y == 1 && y_hat == 1) TP++;
            else if (y == 0 && y_hat == 1) FP++;
            else if (y == 1 && y_hat == 0) FN++;
            else TN++;
        }

        bce /= allData.size();
        bce = -bce;

        double accuracy = (TP + TN) / (double)(TP + TN + FP + FN);
        double precision = TP / (double)(TP + FP);
        double recall = TP / (double)(TP + FN);
        double f1 = 2 * precision * recall / (precision + recall);

        double auc = computeAUC(y_true_arr, y_pred_arr);

        return new double[]{bce, accuracy, precision, recall, f1, auc, TP, FP, FN, TN};
    }

    public static double computeAUC(double[] y_true, double[] y_pred)
    {
        int n = y_true.length;

        int nPos = 0, nNeg = 0;
        for (double v : y_true) {
            if (v == 1) nPos++;
            else nNeg++;
        }

        double[] TPR = new double[101];
        double[] FPR = new double[101];

        for (int t = 0; t <= 100; t++) {
            double th = t / 100.0;

            int TP = 0, FP = 0;

            for (int i = 0; i < n; i++) {
                if (y_pred[i] >= th) {
                    if (y_true[i] == 1) TP++;
                    else FP++;
                }
            }

            TPR[t] = TP / (double) nPos;
            FPR[t] = FP / (double) nNeg;
        }

        double auc = 0;
        for (int i = 1; i <= 100; i++) {
            auc += (TPR[i - 1] + TPR[i]) * Math.abs(FPR[i - 1] - FPR[i]) / 2.0;
        }

        return auc;
    }

    public static void printResults(String name, double[] m)
    {
        System.out.println("for " + name);
        System.out.printf("        BCE =%.7g%n", m[0]);
        System.out.println("        Confusion matrix");
        System.out.println("                        y=1      y=0");
        System.out.printf("                y^=1    %4d    %4d%n", (int)m[6], (int)m[7]);
        System.out.printf("                y^=0    %4d     %4d%n", (int)m[8], (int)m[9]);
        System.out.printf("        Accuracy =%.4g%n", m[1]);
        System.out.printf("        Precision =%.7g%n", m[2]);
        System.out.printf("        Recall =%.8g%n", m[3]);
        System.out.printf("        f1 score =%.8g%n", m[4]);
        System.out.printf("        auc roc =%.8g%n", m[5]);
    }

    public static String bestLower(double a, double b, double c)
    {
        if (a < b && a < c) return "model_1.csv";
        if (b < a && b < c) return "model_2.csv";
        return "model_3.csv";
    }

    public static String bestHigher(double a, double b, double c)
    {
        if (a > b && a > c) return "model_1.csv";
        if (b > a && b > c) return "model_2.csv";
        return "model_3.csv";
    }
}