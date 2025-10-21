package App;

import java.util.ArrayList;

public class BankAccount implements AccountOperations {
    BankAccount(String name) {
        this.name = name;
        this.balance = 0;
        this.history = new ArrayList<>();
    }
    private int balance;
    private ArrayList<Transaction> history;
    private String name;

    public int getBalance() {
        return balance;
    }

    public ArrayList<Transaction> getHistory() {
        return history;
    }

    public String getName() {
        return name;
    }

    public void showBalance() {
        System.out.println("Баланс счёта " + name + ": " + balance);
    }

    public void deposit(int sum) {
        balance += sum;
    }

    public void withdraw(int sum) {
        balance -= sum;
    }

}
