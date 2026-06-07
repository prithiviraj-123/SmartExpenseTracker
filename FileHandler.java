package expensetracker;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Handles all file I/O for persistent storage.
 * Demonstrates: BufferedReader/Writer, exception handling, CSV export.
 */
public class FileHandler {

    private final String dataFilePath;

    public FileHandler(String dataFilePath) {
        this.dataFilePath = dataFilePath;
    }

    /**
     * Loads all expenses from the data file.
     * Returns an empty list if the file does not exist yet.
     */
    public List<Expense> loadExpenses() {
        List<Expense> expenses = new ArrayList<>();
        File file = new File(dataFilePath);
        if (!file.exists()) return expenses;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (!line.isEmpty() && !line.startsWith("#")) {
                    try {
                        expenses.add(Expense.deserialize(line));
                    } catch (IllegalArgumentException e) {
                        System.err.println("[WARN] Skipping malformed record: " + line);
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("[ERROR] Could not read file: " + e.getMessage());
        }
        return expenses;
    }

    /**
     * Saves all expenses to the data file (overwrites existing content).
     */
    public void saveExpenses(List<Expense> expenses) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(dataFilePath))) {
            writer.write("# Smart Expense Tracker — data file");
            writer.newLine();
            writer.write("# Format: id|description|amount|date|category");
            writer.newLine();
            for (Expense e : expenses) {
                writer.write(e.serialize());
                writer.newLine();
            }
        } catch (IOException e) {
            System.err.println("[ERROR] Could not save file: " + e.getMessage());
        }
    }

    /**
     * Exports all expenses to a CSV file for spreadsheet use.
     */
    public void exportCSV(List<Expense> expenses, String csvPath) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(csvPath))) {
            pw.println("ID,Description,Amount,Date,Category");
            for (Expense e : expenses) {
                pw.printf("%d,\"%s\",%.2f,%s,%s%n",
                        e.getId(), e.getDescription(), e.getAmount(),
                        e.getDate(), e.getCategory());
            }
            System.out.println("[OK] Exported " + expenses.size() + " records to: " + csvPath);
        } catch (IOException e) {
            System.err.println("[ERROR] CSV export failed: " + e.getMessage());
        }
    }
}
