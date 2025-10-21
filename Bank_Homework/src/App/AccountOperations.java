package App;

import java.util.ArrayList;

public interface AccountOperations {
    void deposit(int sum);
    void withdraw(int sum);
    int getBalance();
    void showBalance();
    ArrayList<Transaction> getHistory();
    String getName();
}
