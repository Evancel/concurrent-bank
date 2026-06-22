import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

public class ConcurrentBank {
    private final long accountTemplate = 111111111;
    private final AtomicLong count = new AtomicLong(0);
    private final Map<Long, BankAccount> bankAccounts = new ConcurrentHashMap<>();

    //методы createAccount для создания нового счета и transfer для выполнения переводов между счетами
    public BankAccount createAccount(long balance) {
        if (balance < 0) {
            throw new IllegalArgumentException("Balance cannot be negative");
        }
        long accountNumber = accountTemplate + count.getAndIncrement();
        BankAccount bankAccount = new BankAccount(accountNumber, balance);
        bankAccounts.put(accountNumber, bankAccount);
        return bankAccount;
    }

    public void transfer(BankAccount from, BankAccount to, long amount) {
        if (from == null || to == null) {
            throw new IllegalArgumentException("Accounts cannot be null");
        }

        if (from.getAccountNumber() == to.getAccountNumber()) {
            throw new IllegalArgumentException("Accounts must be different");
        }

        if (amount <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }

        BankAccount account1, account2;
        if (from.getAccountNumber() < to.getAccountNumber()) {
            account1 = from;
            account2 = to;
        } else {
            account1 = to;
            account2 = from;
        }

        synchronized (account1) {
            synchronized (account2) {
                from.withdraw(amount);
                to.deposit(amount);
            }
        }
    }

    public long getTotalBalance() {
        List<BankAccount> accounts = new ArrayList<>(bankAccounts.values());

        accounts.sort(Comparator.comparingLong(BankAccount::getAccountNumber));

        return getTotalBalanceLocked(accounts, 0);
    }

    private long getTotalBalanceLocked(List<BankAccount> accounts, int index) {
        if (index == accounts.size()) {
            long totalBalance = 0;

            for (BankAccount account : accounts) {
                totalBalance += account.getBalance();
            }

            return totalBalance;
        }

        synchronized (accounts.get(index)) {
            return getTotalBalanceLocked(accounts, index + 1);
        }
    }
}

