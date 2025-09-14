import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.time.LocalDateTime;
import java.text.DecimalFormat;

public class banksim {
    static DecimalFormat euro = new DecimalFormat("€0.00");

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

      
        System.out.println("\n==============================");
        System.out.println("      SECUREBANK SYSTEM       ");
        System.out.println("==============================");

        System.out.print("Enter your name: ");
        String ownerName = scanner.nextLine();

        System.out.print("Enter your account number: ");
        String accountNumber = scanner.nextLine();

        double startingBalance = promptForBalance(scanner);

        Account acc = new Account(accountNumber, ownerName, startingBalance);
        BankService bank = new BankService(acc);

      
        int choice = -1;
        while (choice != 5) {
            showMenu();
            choice = promptForInt(scanner);

            switch (choice) {
                case 1 -> handleDeposit(scanner, bank);
                case 2 -> handleWithdraw(scanner, bank);
                case 3 -> System.out.println("Current Balance: " + euro.format(bank.getBalance()));
                case 4 -> showTransactions(bank);
                case 5 -> System.out.println("Goodbye, " + ownerName + "!");
                default -> System.out.println("Invalid option. Please choose a number from the menu.");
            }
        }

        scanner.close();
    }

    public static void showMenu() {
        System.out.println("\n===== MAIN MENU =====");
        System.out.println("1. Deposit");
        System.out.println("2. Withdraw");
        System.out.println("3. Check Balance");
        System.out.println("4. View Transaction History");
        System.out.println("5. Exit");
        System.out.print("Choose an option: ");
    }

    public static double promptForBalance(Scanner scanner) {
        double balance = 0;
        while (true) {
            System.out.print("Enter your starting balance: ");
            try {
                balance = Double.parseDouble(scanner.nextLine());
                if (balance < 0) {
                    System.out.println("❌ Error: Starting balance cannot be negative.");
                } else {
                    break;
                }
            } catch (NumberFormatException e) {
                System.out.println("❌ Invalid input. Please enter a number like 100.00");
            }
        }
        return balance;
    }

    public static int promptForInt(Scanner scanner) {
        try {
            return Integer.parseInt(scanner.nextLine());
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    public static void handleDeposit(Scanner scanner, BankService bank) {
        System.out.print("Enter amount to deposit: ");
        try {
            double amount = Double.parseDouble(scanner.nextLine());
            bank.deposit(amount);
        } catch (NumberFormatException e) {
            System.out.println("❌ Invalid input. Please enter a number like 50.00");
        }
    }

    public static void handleWithdraw(Scanner scanner, BankService bank) {
        System.out.print("Enter amount to withdraw: ");
        try {
            double amount = Double.parseDouble(scanner.nextLine());
            bank.withdraw(amount);
        } catch (NumberFormatException e) {
            System.out.println("❌ Invalid input. Please enter a number like 20.00");
        }
    }

    public static void showTransactions(BankService bank) {
        List<Transaction> txns = bank.getTransactions();
        if (txns.isEmpty()) {
            System.out.println("ℹ️  No transactions recorded yet.");
            return;
        }

        System.out.println("----- Transaction History -----");
        for (Transaction txn : txns) {
            System.out.println(txn.getDate() + " | " + txn.getDescription() + " | " + euro.format(txn.getAmount()));
        }
    }
}

class Account {
    private String accountNumber;
    private String ownerName;
    private double balance;
    private List<Transaction> transactions;

    public Account(String accountNumber, String ownerName, double balance) {
        this.accountNumber = accountNumber;
        this.ownerName = ownerName;
        this.balance = balance;
        this.transactions = new ArrayList<>();
    }

    public String getAccountNumber() { return accountNumber; }
    public String getOwnerName() { return ownerName; }
    public double getBalance() { return balance; }
    public void setBalance(double balance) { this.balance = balance; }
    public List<Transaction> getTransactions() { return transactions; }
}
class Transaction {
    private String transactionId;
    private double amount;
    private String date;
    private String description;

    public Transaction(String transactionId, double amount, String date, String description) {
        this.transactionId = transactionId;
        this.amount = amount;
        this.date = date;
        this.description = description;
    }

    public String getTransactionId() { return transactionId; }
    public double getAmount() { return amount; }
    public String getDate() { return date; }
    public String getDescription() { return description; }
}
class BankService {
    private Account account;

    public BankService(Account account) {
        this.account = account;
    }

    public void deposit(double amount) {
        if (amount <= 0) {
            System.out.println("❌ Error: Deposit amount must be greater than zero.");
            return;
        }

        account.setBalance(account.getBalance() + amount);

        Transaction txn = new Transaction(
            "TXN_" + System.currentTimeMillis(),
            amount,
            LocalDateTime.now().toString(),
            "Deposit"
        );

        account.getTransactions().add(txn);
        System.out.println("✅ Deposit of " + banksim.euro.format(amount) + " successful.");
    }

    public boolean withdraw(double amount) {
        if (amount <= 0) {
            System.out.println("❌ Error: Withdrawal amount must be greater than zero.");
            return false;
        }

        if (account.getBalance() < amount) {
            System.out.println("❌ Error: Insufficient funds.");
            return false;
        }

        account.setBalance(account.getBalance() - amount);

        Transaction txn = new Transaction(
            "TXN_" + System.currentTimeMillis(),
            -amount,
            LocalDateTime.now().toString(),
            "Withdrawal"
        );

        account.getTransactions().add(txn);
        System.out.println("✅ Withdrawal of " + banksim.euro.format(amount) + " successful.");
        return true;
    }

    public double getBalance() {
        return account.getBalance();
    }

    public List<Transaction> getTransactions() {
        return account.getTransactions();
    }
}
