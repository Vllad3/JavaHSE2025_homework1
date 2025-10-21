package App;
import java.time.LocalDate;

public class Transaction {
    private final LocalDate date;
    private final int sum;
    private final TransactionType type;
    private final String accountName;
    private final int currBalance;
    public static final String RESET = "\u001B[0m";
    public static final String GREEN = "\u001B[32m";
    public static final String RED = "\u001B[31m";

    public Transaction(int sum, TransactionType type, String accountName, int currBalance) {
        this.accountName = accountName;
        this.currBalance = currBalance;
        this.date = LocalDate.now();
        this.sum = sum;
        this.type = type;
    }

    public void print() {
        String color;
        if (getType() == TransactionType.DEPOSIT) {
            color = GREEN;
        }
        else {
            color = RED;
        }


        System.out.println("Тип операции: " + color + getType().getTitle() + RESET + " - дата операции: " + getDate() +
                " - имя аккаунта: " + getAccountName() + " - сумма операции: " + getSum() +
                " - баланс после операции " + getCurrBalance());
    }

    public LocalDate getDate() {
        return date;
    }

    public int getSum() {
        return sum;
    }

    public TransactionType getType() {
        return type;
    }

    public String getAccountName() {
        return accountName;
    }

    public int getCurrBalance() {
        return currBalance;
    }
}
