import java.io.*;
import java.util.*;

class Transaction implements Serializable {
    private String description;
    private double amount;
    private String type;

    public Transaction(String description, double amount, String type) {
        this.description = description;
        this.amount = amount;
        this.type = type;
    }

    @Override
    public String toString() {
        return String.format("[%s] %s: $%.2f", type, description, amount);
    }

    public double getAmount() { return amount; }
    public String getType() { return type; }
}

class Portfolio {
    private double cashBalance;
    private List<Transaction> transactionHistory;
    private Map<String, Integer> investments;

    public Portfolio() {
        this.cashBalance = 0.0;
        this.transactionHistory = new ArrayList<>();
        this.investments = new HashMap<>();
    }

    public void addTransaction(String description, double amount, String type) {
        transactionHistory.add(new Transaction(description, amount, type));
        if (type.equalsIgnoreCase("INCOME")) cashBalance += amount;
        else if (type.equalsIgnoreCase("EXPENSE")) cashBalance -= amount;
    }

    public void buyStock(String ticker, int shares, double pricePerShare) {
        double cost = shares * pricePerShare;
        if (cost > cashBalance) {
            System.out.println("Error: Insufficient funds.");
            return;
        }
        cashBalance -= cost;
        investments.put(ticker, investments.getOrDefault(ticker, 0) + shares);
        transactionHistory.add(new Transaction("Bought " + shares + " shares of " + ticker, cost, "EXPENSE"));
        System.out.println("Purchase successful!");
    }

    public void viewSummary() {
        System.out.println("\n--- Financial Summary ---");
        System.out.printf("Cash Balance: $%.2f\n", cashBalance);
        System.out.println("\nInvestments:");
        if (investments.isEmpty()) System.out.println("  No current investments.");
        for (Map.Entry<String, Integer> entry : investments.entrySet()) {
            System.out.println("  " + entry.getKey() + ": " + entry.getValue() + " shares");
        }
    }

    public void viewHistory() {
        System.out.println("\n--- Transaction History ---");
        if (transactionHistory.isEmpty()) System.out.println("  No transactions found.");
        for (Transaction t : transactionHistory) {
            System.out.println("  " + t.toString());
        }
    }
}

class FileManager {
    private static final String FILE_NAME = "portfolio_data.txt";

    public static void savePortfolio(Portfolio portfolio) {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(FILE_NAME))) {
            out.writeObject(portfolio);
            System.out.println("Data saved successfully.");
        } catch (IOException e) {
            System.out.println("Error saving data: " + e.getMessage());
        }
    }

    public static Portfolio loadPortfolio() {
        File file = new File(FILE_NAME);
        if (!file.exists()) return new Portfolio();

        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(FILE_NAME))) {
            return (Portfolio) in.readObject();
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("Error loading data, starting fresh.");
            return new Portfolio();
        }
    }
}

public class FinanceTrackerApp {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        Portfolio portfolio = FileManager.loadPortfolio();
        boolean running = true;

        System.out.println("Welcome to the Command-Line Finance Tracker!");

        while (running) {
            System.out.println("\nMain Menu:");
            System.out.println("1. Add Income/Expense");
            System.out.println("2. Buy Stock");
            System.out.println("3. View Financial Summary");
            System.out.println("4. View Transaction History");
            System.out.println("5. Save and Exit");
            System.out.print("Choose an option: ");

            try {
                int choice = scanner.nextInt();
                scanner.nextLine();

                switch (choice) {
                    case 1:
                        System.out.print("Enter description: ");
                        String desc = scanner.nextLine();
                        System.out.print("Enter amount: ");
                        double amount = scanner.nextDouble();
                        scanner.nextLine();
                        System.out.print("Is this INCOME or EXPENSE? ");
                        String type = scanner.nextLine().toUpperCase();

                        if (type.equals("INCOME") || type.equals("EXPENSE")) {
                            portfolio.addTransaction(desc, amount, type);
                            System.out.println("Transaction added.");
                        } else {
                            System.out.println("Invalid type. Please enter INCOME or EXPENSE.");
                        }
                        break;
                    case 2:
                        System.out.print("Enter Stock Ticker (e.g., AAPL): ");
                        String ticker = scanner.nextLine().toUpperCase();
                        System.out.print("Enter number of shares: ");
                        int shares = scanner.nextInt();
                        System.out.print("Enter price per share: ");
                        double price = scanner.nextDouble();
                        portfolio.buyStock(ticker, shares, price);
                        break;
                    case 3:
                        portfolio.viewSummary();
                        break;
                    case 4:
                        portfolio.viewHistory();
                        break;
                    case 5:
                        FileManager.savePortfolio(portfolio);
                        running = false;
                        System.out.println("Exiting... Goodbye!");
                        break;
                    default:
                        System.out.println("Invalid option. Please choose between 1 and 5.");
                }
            } catch (InputMismatchException e) {
                System.out.println("Invalid input! Please enter a number.");
                scanner.nextLine();
            }
        }
        scanner.close();
    }
}
