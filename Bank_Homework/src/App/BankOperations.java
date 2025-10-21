package App;

import java.util.Scanner;

public interface BankOperations {
    void open(Scanner scanner);
    void delete(Scanner scanner);
    void deposit(Scanner scanner);
    void withdraw(Scanner scanner);
    void balance(Scanner scanner);
    void showHistory();
    void search(Scanner scanner);
}
