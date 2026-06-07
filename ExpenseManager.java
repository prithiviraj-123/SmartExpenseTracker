package expensetracker;

import java.time.Month;
import java.time.YearMonth;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Core business logic layer.
 * Manages the in-memory list of expenses and all operations on it.
 * Demonstrates: Java Streams, filtering, grouping, sorting.
 */
public class ExpenseManager {

    private final List<Expense> expenses;
    private final FileHandler   fileHandler;
    private int                 nextId;

    public ExpenseManager(FileHandler fileHandler) {
        this.fileHandler = fileHandler;
        this.expenses    = fileHandler.loadExpenses();
        this.nextId      = expenses.stream()
                                   .mapToInt(Expense::getId)
                                   .max()
                                   .orElse(0) + 1;
    }

    // ── CRUD ─────────────────────────────────────────────────────────────────

    public void addExpense(Expense expense) {
        expense = new Expense(nextId++,
                expense.getDescription(),
                expense.getAmount(),
                expense.getDate(),
                expense.getCategory());
        expenses.add(expense);
        fileHandler.saveExpenses(expenses);
    }

    public boolean deleteExpense(int id) {
        boolean removed = expenses.removeIf(e -> e.getId() == id);
        if (removed) fileHandler.saveExpenses(expenses);
        return removed;
    }

    public List<Expense> getAllExpenses() {
        return Collections.unmodifiableList(expenses);
    }

    // ── Filtering ─────────────────────────────────────────────────────────────

    public List<Expense> filterByCategory(Category category) {
        return expenses.stream()
                .filter(e -> e.getCategory() == category)
                .collect(Collectors.toList());
    }

    public List<Expense> filterByMonth(YearMonth yearMonth) {
        return expenses.stream()
                .filter(e -> YearMonth.from(e.getDate()).equals(yearMonth))
                .collect(Collectors.toList());
    }

    public List<Expense> filterByAmountRange(double min, double max) {
        return expenses.stream()
                .filter(e -> e.getAmount() >= min && e.getAmount() <= max)
                .collect(Collectors.toList());
    }

    public List<Expense> searchByKeyword(String keyword) {
        String kw = keyword.toLowerCase();
        return expenses.stream()
                .filter(e -> e.getDescription().toLowerCase().contains(kw))
                .collect(Collectors.toList());
    }

    // ── Aggregation ───────────────────────────────────────────────────────────

    public double getTotalSpending() {
        return expenses.stream().mapToDouble(Expense::getAmount).sum();
    }

    public double getTotalByCategory(Category category) {
        return expenses.stream()
                .filter(e -> e.getCategory() == category)
                .mapToDouble(Expense::getAmount)
                .sum();
    }

    public Map<Category, Double> getSpendingByCategory() {
        return expenses.stream()
                .collect(Collectors.groupingBy(
                        Expense::getCategory,
                        Collectors.summingDouble(Expense::getAmount)));
    }

    public Map<YearMonth, Double> getSpendingByMonth() {
        return expenses.stream()
                .collect(Collectors.groupingBy(
                        e -> YearMonth.from(e.getDate()),
                        Collectors.summingDouble(Expense::getAmount)));
    }

    public Optional<Expense> getHighestExpense() {
        return expenses.stream().max(Comparator.comparingDouble(Expense::getAmount));
    }

    public List<Expense> getTopExpenses(int n) {
        return expenses.stream()
                .sorted(Comparator.comparingDouble(Expense::getAmount).reversed())
                .limit(n)
                .collect(Collectors.toList());
    }

    public int getCount() { return expenses.size(); }

    public void exportCSV(String path) {
        fileHandler.exportCSV(expenses, path);
    }
}
