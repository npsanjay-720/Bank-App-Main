package Exp1;
import java.util.*;  
import java.time.LocalDate;
abstract class Account {
    protected String accountNo;
    protected String holderName;
    protected double balance;
    protected LocalDate openedDate;
    protected List<String> transactions = new ArrayList<>();
    public Account(String accountNo, String holderName, double balance) {
        this.accountNo = accountNo;
        this.holderName = holderName;
        this.balance = balance;
        this.openedDate = LocalDate.now();
        addTransaction("Account created with balance: " + balance);
    }
    public String getAccountNo() { return accountNo; }
    public String getHolderName() { return holderName; }
    public double getBalance() { return balance; }
    public LocalDate getOpenedDate() { return openedDate; }
    protected void addTransaction(String details) {
        transactions.add(LocalDate.now() + " -> " + details);
    }
    public void deposit(double amount) {
        balance += amount;
        addTransaction("Deposited: " + amount + ", Balance: " + balance);
    }
    public abstract void withdraw(double amount);
    public void transfer(Account toAcc, double amount) {
        transfer(toAcc, amount, "No Remark");
    }
    public void transfer(Account toAcc, double amount, String remark) {
        if (this.balance >= amount) {
            this.withdraw(amount);
            toAcc.deposit(amount);
            addTransaction("Transferred " + amount + " to " + toAcc.getAccountNo() + " [" + remark + "]");
        } else {
            addTransaction("Failed transfer to " + toAcc.getAccountNo() + " due to insufficient funds");
            System.out.println("Insufficient balance!");
        }
    }

    public void miniStatement() {
        System.out.println("\nMini Statement for " + accountNo + " (" + holderName + ")");
        for (String t : transactions) {
            System.out.println(t);
        }
        System.out.println("Current Balance: " + balance);
    }

    public void printSummary() {
        System.out.println(accountNo + " | " + holderName + " | Balance: " + balance + " | Opened: " + openedDate);
    }
}

class SavingsAccount extends Account {
    private double interestRate;
    private double minBalance;
    public SavingsAccount(String accNo, String holder, double balance, double interestRate, double minBalance) {
        super(accNo, holder, balance);
        this.interestRate = interestRate;
        this.minBalance = minBalance;
    }

    @Override
    public void withdraw(double amount) {
        if (balance - amount >= minBalance) {
            balance -= amount;
            addTransaction("Withdrawn: " + amount + ", Balance: " + balance);
        } else {
            addTransaction("Failed withdrawal of " + amount + " due to minBalance rule");
            System.out.println("Cannot withdraw! Minimum balance rule violated.");
        }
    }

    public void applyInterest() {
        double interest = balance * interestRate / 100;
        balance += interest;
        addTransaction("Interest added: " + interest + ", Balance: " + balance);
    }
}
class CurrentAccount extends Account {
    private double overdraftLimit;
    private double serviceCharge;

    public CurrentAccount(String accNo, String holder, double balance, double overdraftLimit, double serviceCharge) {
        super(accNo, holder, balance);
        this.overdraftLimit = overdraftLimit;
        this.serviceCharge = serviceCharge;
    }

    @Override
    public void withdraw(double amount) {
        if (balance - amount >= -overdraftLimit) {
            balance -= amount;
            addTransaction("Withdrawn: " + amount + ", Balance: " + balance);
            if (balance < 0) {
                balance -= serviceCharge;
                addTransaction("Service charge applied: " + serviceCharge + ", Balance: " + balance);
            }
        } else {
            addTransaction("Failed withdrawal of " + amount + " due to overdraft limit");
            System.out.println("Cannot withdraw! Overdraft limit exceeded.");
        }
    }
}

class BankService {
    private List<Account> accounts = new ArrayList<>();

    public void addAccount(Account acc) {
        accounts.add(acc);
    }

    public Account findAccount(String accNo) {
        for (Account a : accounts) {
            if (a.getAccountNo().equals(accNo)) return a;
        }
        return null;
    }

    public void listAccounts() {
        System.out.println("\n--- All Accounts ---");
        for (Account a : accounts) {
            a.printSummary();
        }
    }

    public void dailyReport() {
        System.out.println("\n--- Daily Transaction Report ---");
        for (Account a : accounts) {
            a.miniStatement();
            System.out.println("---------------------");
        }
    }
}

public class BankAppMain {
    public static void main(String[] args) {
        BankService bank = new BankService();

        
        SavingsAccount s1 = new SavingsAccount("S1001", "Alice", 5000, 4.0, 1000);
        CurrentAccount c1 = new CurrentAccount("C2001", "Bob", 2000, 5000, 100);
        bank.addAccount(s1);
        bank.addAccount(c1);

        
        bank.listAccounts();

        
        s1.deposit(2000);
        s1.withdraw(1000);
        s1.applyInterest();

        c1.withdraw(2500);  
        c1.deposit(1000);

        
        s1.transfer(c1, 1500, "Bill Payment");

        
        s1.miniStatement();
        c1.miniStatement();

        
        bank.dailyReport();
    }
}
