public class BankAccount {
    private final long accountNumber;
    private long balance;


    public BankAccount(long accountNumber,long balance) {
        if (balance <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }

        this.accountNumber = accountNumber;
        this.balance = balance;
    }
    //deposit, withdraw и getBalance, поддерживающими многопоточное взаимодействие
    public synchronized void deposit(long amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }
        this.balance += amount;
    }

    public synchronized void withdraw(long amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }

        if(this.balance < amount) {
            throw new InsufficientFundsException("Insufficient funds");
        }

        this.balance -= amount;
    }

    public synchronized long getBalance() {
        return this.balance;
    }

    public long getAccountNumber() {
        return this.accountNumber;
    }
}

