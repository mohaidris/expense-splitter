import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

public class ExpenseSplitter {
    public static void main(String[] args) {
        Path csvPath = args.length >= 1 ? Path.of(args[0]) : Path.of("sample_expenses.csv");
        if (!Files.exists(csvPath)) {
            System.err.println("File not found: " + csvPath);
            System.exit(1);
        }
        Map<String, Double> totals = new LinkedHashMap<>();
        try (BufferedReader reader = Files.newBufferedReader(csvPath, StandardCharsets.UTF_8)) {
            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.isBlank()) continue;
                String[] parts = line.split(",", 3);
                if (parts.length < 2) {
                    System.err.println("Line " + lineNumber + ": expected person,amount[,note]");
                    System.exit(1);
                }
                String person = parts[0].trim();
                double amount = Double.parseDouble(parts[1].trim());
                totals.merge(person, amount, Double::sum);
            }
        } catch (IOException | NumberFormatException e) {
            System.err.println("Error: " + e.getMessage());
            System.exit(1);
        }
        if (totals.isEmpty()) {
            System.out.println("No expenses found.");
            return;
        }
        double grandTotal = 0.0;
        for (double paid : totals.values()) grandTotal += paid;
        double share = grandTotal / totals.size();
        System.out.printf("Total spent : %.2f%n", grandTotal);
        System.out.printf("Equal share : %.2f per person (%d people)%n%n", share, totals.size());
        for (Map.Entry<String, Double> entry : totals.entrySet()) {
            double diff = entry.getValue() - share;
            String status = diff > 0.005 ? String.format("gets back %.2f", diff)
                : diff < -0.005 ? String.format("owes %.2f", -diff) : "settled";
            System.out.printf("- %s: paid %.2f | %s%n", entry.getKey(), entry.getValue(), status);
        }
    }
}
