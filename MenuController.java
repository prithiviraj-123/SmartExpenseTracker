package expensetracker;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.*;

/**
 * Console UI layer — Scanner-driven REPL menu loop.
 * Demonstrates: separation of concerns (UI vs logic), input validation.
 */
public class MenuController {

    private static final String SEPARATOR = "─".repeat(58);
    private static final String LINE      = "═".repeat(58);

    private final ExpenseManager manager;
    private final Scanner        scanner;

    public MenuController(ExpenseManager manager) {
        this.manager = manager;
        this.scanner = new Scanner(System.in);
    }

    public void run() {
        printBanner();
        System.out.printf("  ✓ Loaded %d records from expenses.dat%n%n",
                manager.getCount());

        boolean running = true;
        while (running) {
            printMenu();
            String choice = scanner.nextLine().trim();
            System.out.println();
            switch (choice) {
                case "1" -> handleAdd();
                case "2" -> handleViewAll();
                case "3" -> handleFilterCategory();
                case "4" -> handleFilterMonth();
                case "5" -> handleSearch();
                case "6" -> handleSummary();
                case "7" -> handleDelete();
                case "8" -> handleExportCSV();
                case "9" -> { running = false; handleExit(); }
                default  -> System.out.println("  [!] Invalid option. Enter 1–9.");
            }
            if (running) pressEnterToContinue();
        }
        scanner.close();
    }

    // ── Menu Screens ──────────────────────────────────────────────────────────

    private void printBanner() {
        System.out.println();
        System.out.println("  ███████╗██╗  ██╗██████╗ ███████╗");
        System.out.println("  ██╔════╝╚██╗██╔╝██╔══██╗██╔════╝");
        System.out.println("  █████╗   ╚███╔╝ ██████╔╝███████╗");
        System.out.println("  ██╔══╝   ██╔██╗ ██╔═══╝ ╚════██║");
        System.out.println("  ███████╗██╔╝ ██╗██║     ███████║");
        System.out.println("  ╚══════╝╚═╝  ╚═╝╚═╝     ╚══════╝");
        System.out.println("        Smart Expense Tracker v1.0");
        System.out.println("  " + LINE);
    }

    private void printMenu() {
        System.out.println("  " + SEPARATOR);
        System.out.println("  MAIN MENU");
        System.out.println("  " + SEPARATOR);
        System.out.println("  [1] Add Expense          [2] View All Expenses");
        System.out.println("  [3] Filter by Category   [4] Filter by Month");
        System.out.println("  [5] Search by Keyword    [6] Monthly Summary");
        System.out.println("  [7] Delete Expense       [8] Export to CSV");
        System.out.println("  [9] Exit");
        System.out.println("  " + SEPARATOR);
        System.out.print("  Enter choice: ");
    }

    // ── Handlers ──────────────────────────────────────────────────────────────

    private void handleAdd() {
        System.out.println("  ── Add New Expense ──────────────────────────────────");

        System.out.print("  Description : ");
        String desc = scanner.nextLine().trim();
        if (desc.isEmpty()) { System.out.println("  [!] Description cannot be empty."); return; }

        double amount = readDouble("  Amount (₹)  : ");
        if (amount <= 0) { System.out.println("  [!] Amount must be positive."); return; }

        LocalDate date = readDate("  Date (YYYY-MM-DD, Enter = today): ");

        System.out.println("  Category:");
        Category.printAll();
        System.out.print("  Choose [1-6]: ");
        int catChoice = readInt();
        if (catChoice < 1 || catChoice > Category.values().length) {
            System.out.println("  [!] Invalid category."); return;
        }
        Category category = Category.values()[catChoice - 1];

        Expense expense = new Expense(0, desc, amount, date, category);
        manager.addExpense(expense);
        System.out.printf("%n  ✓ Expense saved: %s — ₹%.2f [%s]%n", desc, amount, category);
    }

    private void handleViewAll() {
        List<Expense> list = manager.getAllExpenses();
        printExpenseTable("ALL EXPENSES", list);
        System.out.printf("%n  Total: ₹%.2f  |  Entries: %d%n",
                manager.getTotalSpending(), list.size());
    }

    private void handleFilterCategory() {
        System.out.println("  ── Filter by Category ───────────────────────────────");
        System.out.println("  Categories:");
        Category.printAll();
        System.out.print("  Choose [1-6]: ");
        int choice = readInt();
        if (choice < 1 || choice > Category.values().length) {
            System.out.println("  [!] Invalid category."); return;
        }
        Category cat = Category.values()[choice - 1];
        List<Expense> list = manager.filterByCategory(cat);
        printExpenseTable("CATEGORY: " + cat, list);
        System.out.printf("%n  Subtotal: ₹%.2f  |  Entries: %d  |  Avg: ₹%.2f%n",
                manager.getTotalByCategory(cat),
                list.size(),
                list.isEmpty() ? 0 : manager.getTotalByCategory(cat) / list.size());
    }

    private void handleFilterMonth() {
        System.out.print("  Month (YYYY-MM, Enter = current): ");
        String input = scanner.nextLine().trim();
        YearMonth ym;
        try {
            ym = input.isEmpty() ? YearMonth.now() : YearMonth.parse(input);
        } catch (DateTimeParseException e) {
            System.out.println("  [!] Invalid format. Use YYYY-MM."); return;
        }
        List<Expense> list = manager.filterByMonth(ym);
        printExpenseTable("MONTH: " + ym, list);
        double total = list.stream().mapToDouble(Expense::getAmount).sum();
        System.out.printf("%n  Total for %s: ₹%.2f  |  Entries: %d%n", ym, total, list.size());
    }

    private void handleSearch() {
        System.out.print("  Keyword: ");
        String kw = scanner.nextLine().trim();
        if (kw.isEmpty()) { System.out.println("  [!] Enter a keyword."); return; }
        List<Expense> list = manager.searchByKeyword(kw);
        printExpenseTable("SEARCH: \"" + kw + "\"", list);
    }

    private void handleSummary() {
        System.out.println("  ── Monthly Summary ──────────────────────────────────");
        Map<java.time.YearMonth, Double> monthly = manager.getSpendingByMonth();
        Map<Category, Double> byCat = manager.getSpendingByCategory();

        System.out.println();
        System.out.printf("  %-15s  %s%n", "MONTH", "AMOUNT");
        System.out.println("  " + SEPARATOR);
        monthly.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .forEach(e -> System.out.printf("  %-15s  ₹%.2f%n", e.getKey(), e.getValue()));

        System.out.println();
        System.out.printf("  %-15s  %s%n", "CATEGORY", "AMOUNT");
        System.out.println("  " + SEPARATOR);
        byCat.entrySet().stream()
                .sorted(Map.Entry.<Category, Double>comparingByValue().reversed())
                .forEach(e -> System.out.printf("  %-15s  ₹%.2f%n", e.getKey(), e.getValue()));

        System.out.println("  " + SEPARATOR);
        System.out.printf("  %-15s  ₹%.2f%n", "GRAND TOTAL", manager.getTotalSpending());

        manager.getHighestExpense().ifPresent(e ->
                System.out.printf("%n  Highest: %s — ₹%.2f on %s%n",
                        e.getDescription(), e.getAmount(), e.getDate()));
    }

    private void handleDelete() {
        handleViewAll();
        System.out.print("%n  Enter Expense ID to delete (0 to cancel): ".formatted());
        int id = readInt();
        if (id == 0) return;
        if (manager.deleteExpense(id)) {
            System.out.println("  ✓ Expense #" + id + " deleted.");
        } else {
            System.out.println("  [!] No expense found with ID " + id + ".");
        }
    }

    private void handleExportCSV() {
        String path = "data/expenses_export.csv";
        manager.exportCSV(path);
    }

    private void handleExit() {
        System.out.println("  Saving data...");
        System.out.println("  ✓ Goodbye! All data persisted to expenses.dat");
        System.out.println();
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private void printExpenseTable(String title, List<Expense> list) {
        System.out.println();
        System.out.println("  ── " + title + " " + "─".repeat(Math.max(0, 52 - title.length())));
        if (list.isEmpty()) {
            System.out.println("  (no records found)");
            return;
        }
        System.out.printf("  %-4s  %-30s  %10s  %-12s  %s%n",
                "ID", "DESCRIPTION", "AMOUNT", "DATE", "CATEGORY");
        System.out.println("  " + SEPARATOR);
        for (Expense e : list) {
            System.out.printf("  %-4d  %-30s  ₹%9.2f  %-12s  %s%n",
                    e.getId(), e.getDescription(), e.getAmount(),
                    e.getDate(), e.getCategory());
        }
    }

    private double readDouble(String prompt) {
        System.out.print(prompt);
        try { return Double.parseDouble(scanner.nextLine().trim()); }
        catch (NumberFormatException e) { return -1; }
    }

    private int readInt() {
        try { return Integer.parseInt(scanner.nextLine().trim()); }
        catch (NumberFormatException e) { return -1; }
    }

    private LocalDate readDate(String prompt) {
        System.out.print(prompt);
        String input = scanner.nextLine().trim();
        if (input.isEmpty()) return LocalDate.now();
        try { return LocalDate.parse(input); }
        catch (DateTimeParseException e) {
            System.out.println("  [!] Invalid date format. Using today.");
            return LocalDate.now();
        }
    }

    private void pressEnterToContinue() {
        System.out.println();
        System.out.print("  Press Enter to continue...");
        scanner.nextLine();
        System.out.println();
    }
}
