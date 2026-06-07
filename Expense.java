package expensetracker;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * Represents a single expense entry.
 * Demonstrates OOP: encapsulation via private fields + getters/setters.
 */
public class Expense {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private int id;
    private String description;
    private double amount;
    private LocalDate date;
    private Category category;

    public Expense(int id, String description, double amount, LocalDate date, Category category) {
        this.id          = id;
        this.description = description;
        this.amount      = amount;
        this.date        = date;
        this.category    = category;
    }

    // ── Getters ──────────────────────────────────────────────────────────────

    public int       getId()          { return id; }
    public String    getDescription() { return description; }
    public double    getAmount()      { return amount; }
    public LocalDate getDate()        { return date; }
    public Category  getCategory()    { return category; }

    // ── Setters ──────────────────────────────────────────────────────────────

    public void setDescription(String description) { this.description = description; }
    public void setAmount(double amount)            { this.amount = amount; }
    public void setDate(LocalDate date)             { this.date = date; }
    public void setCategory(Category category)      { this.category = category; }

    /**
     * Serializes this expense to a pipe-delimited string for file storage.
     * Format: id|description|amount|date|category
     */
    public String serialize() {
        return id + "|" + description + "|" + amount + "|"
                + date.format(FORMATTER) + "|" + category.name();
    }

    /**
     * Deserializes a pipe-delimited string back into an Expense object.
     */
    public static Expense deserialize(String line) {
        String[] parts = line.split("\\|", 5);
        if (parts.length != 5) throw new IllegalArgumentException("Invalid record: " + line);
        int      id          = Integer.parseInt(parts[0].trim());
        String   description = parts[1].trim();
        double   amount      = Double.parseDouble(parts[2].trim());
        LocalDate date       = LocalDate.parse(parts[3].trim(), FORMATTER);
        Category category    = Category.fromString(parts[4].trim());
        return new Expense(id, description, amount, date, category);
    }

    @Override
    public String toString() {
        return String.format("%-4d | %-30s | %10.2f | %s | %s",
                id, description, amount, date.format(FORMATTER), category);
    }
}
