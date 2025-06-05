package ru.egartech.balancepredictionservice.utils;

import java.util.ArrayList;
import java.util.List;

public class NumberPredictor {

    public enum PredictionDirection {
        FORWARD,  // Предсказание следующих чисел
        BACKWARD  // Предсказание предыдущих чисел
    }

    public static List<Long> predictNumbers(List<Long> series,
                                            int count,
                                            PredictionDirection direction) {
        if (series.size() < 2) {
            throw new IllegalArgumentException("Ряд должен содержать минимум 2 числа");
        }

        List<Long> result = new ArrayList<>();
        List<Long> diffs = calculateDifferences(series, direction);

        double growthRate = calculateAverageGrowthRate(diffs);

        long lastDiff = diffs.get(diffs.size() - 1);
        long lastNumber = direction == PredictionDirection.FORWARD
                ? series.get(series.size() - 1)
                : series.get(0);

        for (int i = 0; i < count; i++) {
            lastDiff = (long)(lastDiff * (1 + growthRate));
            lastNumber = direction == PredictionDirection.FORWARD
                    ? lastNumber - lastDiff
                    : lastNumber + lastDiff;
            if (direction == PredictionDirection.FORWARD) {
                result.add(lastNumber);
            } else {
                result.add(0, lastNumber);
            }
        }

        return result;
    }

    private static List<Long> calculateDifferences(List<Long> series,
                                                   PredictionDirection direction) {
        List<Long> diffs = new ArrayList<>();
        int size = series.size();

        if (direction == PredictionDirection.FORWARD) {
            for (int i = 0; i < size - 1; i++) {
                diffs.add(series.get(i) - series.get(i + 1));
            }
        } else {
            for (int i = size - 1; i > 0; i--) {
                diffs.add(series.get(i) - series.get(i - 1));
            }
        }

        return diffs;
    }

    private static double calculateAverageGrowthRate(List<Long> diffs) {
        if (diffs.size() < 2) return 0.25; // Значение по умолчанию

        double growthRate = 0.0;
        for (int i = 1; i < diffs.size(); i++) {
            growthRate += (double)(diffs.get(i) - diffs.get(i - 1)) / diffs.get(i - 1);
        }
        return growthRate / (diffs.size() - 1);
    }
}