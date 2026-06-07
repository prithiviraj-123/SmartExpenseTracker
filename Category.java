package expensetracker;

/**
 * Enum for expense categories.
 * Using an enum ensures only valid categories are used throughout the app.
 */
public enum Category {
    FOOD,
    TRAVEL,
    UTILITIES,
    ENTERTAINMENT,
    HEALTH,
    OTHER;

    /**
     * Case-insensitive lookup so user input is flexible.
     */
    public static Category fromString(String value) {
        for (Category c : values()) {
            if (c.name().equalsIgnoreCase(value.trim())) return c;
        }
        throw new IllegalArgumentException("Unknown category: " + value
                + ". Valid: FOOD, TRAVEL, UTILITIES, ENTERTAINMENT, HEALTH, OTHER");
    }

    public static void printAll() {
        for (int i = 0; i < values().length; i++) {
            System.out.printf("  [%d] %s%n", i + 1, values()[i]);
        }
    }
}
