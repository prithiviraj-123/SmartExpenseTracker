# Smart Expense Tracker
> A console-based expense management application built in Java.

## Features
- Add, view, and delete expenses
- Categorize expenses (Food, Travel, Utilities, Entertainment, Health, Other)
- Filter by category, month, or keyword search
- Monthly and category-wise spending summary
- Persistent storage via flat-file (`expenses.dat`)
- Export data to CSV

## Project Structure
```
ExpenseTracker/
├── src/
│   └── expensetracker/
│       ├── Main.java             # Entry point
│       ├── Expense.java          # Model class
│       ├── Category.java         # Enum for categories
│       ├── ExpenseManager.java   # Business logic (Streams, filtering)
│       ├── FileHandler.java      # File I/O (BufferedReader/Writer)
│       └── MenuController.java   # Console UI (Scanner REPL)
├── data/
│   └── expenses.dat              # Auto-created on first run
├── .gitignore
└── README.md
```

## OOP Concepts Used
| Concept | Where |
|---|---|
| Encapsulation | `Expense.java` — private fields + getters/setters |
| Enum | `Category.java` — type-safe category constants |
| Separation of Concerns | Manager (logic) · FileHandler (I/O) · Controller (UI) |
| Java Streams | `ExpenseManager.java` — filter, map, groupingBy, sum |
| File Handling | `FileHandler.java` — BufferedReader/Writer, PrintWriter |

## How to Run

### Compile
```bash
javac -d bin src/expensetracker/*.java
```

### Run
```bash
java -cp bin expensetracker.Main
```

### Requirements
- Java 11 or higher

## Data File Format
Expenses are stored in `data/expenses.dat` as pipe-delimited records:
```
# id|description|amount|date|category
1|Grocery Store|1240.0|2024-06-01|FOOD
2|Electricity Bill|1400.0|2024-06-03|UTILITIES
```

## Sample Session
```
  MAIN MENU
  ─────────────────────────────────────────────────────
  [1] Add Expense          [2] View All Expenses
  [3] Filter by Category   [4] Filter by Month
  [5] Search by Keyword    [6] Monthly Summary
  [7] Delete Expense       [8] Export to CSV
  [9] Exit
  ─────────────────────────────────────────────────────
  Enter choice: 1

  Description : Netflix Subscription
  Amount (₹)  : 499
  Date        : (Enter for today)
  Category:
    [1] FOOD
    [2] TRAVEL
    [3] UTILITIES
    [4] ENTERTAINMENT
    [5] HEALTH
    [6] OTHER
  Choose [1-6]: 4

  ✓ Expense saved: Netflix Subscription — ₹499.00 [ENTERTAINMENT]
```
