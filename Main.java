package expensetracker;

import java.io.File;

/**
 * Entry point — wires everything together.
 *
 *  Compile:  javac -d bin src/expensetracker/*.java
 *  Run:      java -cp bin expensetracker.Main
 */
public class Main {

    private static final String DATA_DIR  = "data";
    private static final String DATA_FILE = DATA_DIR + "/expenses.dat";

    public static void main(String[] args) {
        // Ensure data directory exists
        new File(DATA_DIR).mkdirs();

        FileHandler     fileHandler = new FileHandler(DATA_FILE);
        ExpenseManager  manager     = new ExpenseManager(fileHandler);
        MenuController  controller  = new MenuController(manager);

        controller.run();
    }
}
