package banking;
import java.util.*;
import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

class BankAccount {
    String accountNo;
    String password;
    double balance;

    BankAccount(String accountNo, String password, double balance) {
        this.accountNo = accountNo;
        this.password = password;
        this.balance = balance;
    }
}

public class BankingSystem {
	static Scanner sc = new Scanner(System.in);
    static ArrayList<BankAccount> accounts = new ArrayList<>();
    static Random random = new Random();

    // Transaction log file
    static File logFile = new File("transactions.txt");


	public static void main(String[] args) {
		 // Step 1: Hardcode some accounts
        accounts.add(new BankAccount("1001", "pass123", 5000));
        accounts.add(new BankAccount("1002", "abc123", 3000));

        System.out.println("------ Welcome to Indian Bank ------");

        // Step 2: Login
        BankAccount user = login();
        if (user != null) {
            menu(user);
        } else {
            System.out.println("Invalid credentials. Exiting...");
        }
    }

    // Login function
    public static BankAccount login() {
        System.out.print("Enter Account Number: ");
        String acc = sc.nextLine();
        System.out.print("Enter Password: ");
        String pwd = sc.nextLine();

        for (BankAccount a : accounts) {
            if (a.accountNo.equals(acc) && a.password.equals(pwd)) {
                return a;
            }
        }
        return null;
    }

    // Main Menu
    public static void menu(BankAccount user) {
        while (true) {
            System.out.println("\nChoose option:");
            System.out.println("1. Deposit");
            System.out.println("2. Withdraw");
            System.out.println("3. Transfer");
            System.out.println("4. Logout");
            System.out.print("Enter choice: ");
            int choice = sc.nextInt();

            switch (choice) {
                case 1 -> deposit(user);
                case 2 -> withdraw(user);
                case 3 -> transfer(user);
                case 4 -> {
                    System.out.println("Logging out...");
                    return;
                }
                default -> System.out.println("Invalid choice!");
            }
        }
    }

    // Deposit
    public static void deposit(BankAccount user) {
        System.out.print("Enter amount to deposit: ");
        double amt = sc.nextDouble();
        user.balance += amt;
        logTransaction(user.accountNo, "Deposit", amt, user.balance);
        System.out.println("Deposit successful. New balance = " + user.balance);
    }

    // Withdraw
    public static void withdraw(BankAccount user) {
        System.out.print("Enter amount to withdraw: ");
        double amt = sc.nextDouble();
        if (amt <= user.balance) {
            user.balance -= amt;
            logTransaction(user.accountNo, "Withdraw", amt, user.balance);
            System.out.println("Withdrawal successful. New balance = " + user.balance);
        } else {
            System.out.println("Insufficient balance!");
        }
    }

    // Transfer with OTP
    public static void transfer(BankAccount user) {
        System.out.print("Enter recipient account number: ");
        String recAcc = sc.next();
        BankAccount receiver = null;
        for (BankAccount a : accounts) {
            if (a.accountNo.equals(recAcc)) {
                receiver = a;
                break;
            }
        }

        if (receiver == null) {
            System.out.println("Recipient not found!");
            return;
        }

        System.out.print("Enter amount to transfer: ");
        double amt = sc.nextDouble();

        if (amt > user.balance) {
            System.out.println("Insufficient balance!");
            return;
        }

        // OTP verification
        int otp = 1000 + random.nextInt(9000);
        System.out.println("Generated OTP: " + otp);
        System.out.print("Enter OTP: ");
        int enteredOtp = sc.nextInt();

        if (enteredOtp == otp) {
            user.balance -= amt;
            receiver.balance += amt;
            logTransaction(user.accountNo, "Transfer to " + receiver.accountNo, amt, user.balance);
            System.out.println("Transfer successful! New balance = " + user.balance);
        } else {
            System.out.println("Invalid OTP. Transfer cancelled.");
        }
    }

    // Log transactions to file
    public static void logTransaction(String accNo, String type, double amt, double balance) {
        try (FileWriter fw = new FileWriter(logFile, true)) {
            DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm:ss");
            fw.write("[" + dtf.format(LocalDateTime.now()) + "] "
                    + "AccNo: " + accNo + ", " + type + " = " + amt
                    + ", Balance = " + balance + "\n");
        } catch (IOException e) {
            System.out.println("Error logging transaction.");
        }
    }


	}

