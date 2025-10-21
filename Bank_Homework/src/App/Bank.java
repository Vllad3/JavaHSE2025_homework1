package App;
import java.util.HashMap;
import java.util.Scanner;

class BankException extends RuntimeException {
    public BankException(String message) {
        super(message);
    }
}

class AccountNotFoundException extends BankException {
    public AccountNotFoundException(String name) {
        super("Счёт с именем " + name + " не найден");
    }
}

class InsufficientFundsException extends BankException {
    public InsufficientFundsException(int currentBalance, int requestedAmount) {
        super("Недостаточно средств. Баланс: " + currentBalance + ", запрошено: " + requestedAmount);
    }
}

class InvalidAmountException extends BankException {
    public InvalidAmountException(String message) {
        super(message);
    }
}

class TheSameAccountException extends BankException {
    public TheSameAccountException(String name) {
        super("Счёт с именем " + name + " уже существует");
    }
}

class EmptyAccountNameException extends BankException {
    public EmptyAccountNameException() {
        super("Имя счёта не может быть пустым!");
    }
}



public class Bank implements BankOperations {
    public Bank() {
        this.accounts = new HashMap<>();
        this.count_accounts = 0;
    }
    private final HashMap<String, BankAccount> accounts;
    private int count_accounts;
    public static final String RESET = "\u001B[0m";
    public static final String GREEN = "\u001B[32m";
    public static final String RED = "\u001B[31m";



    public void run() {
        Scanner scanner = new Scanner(System.in);
        while (true) {
            welcome_message();
            String action = scanner.nextLine();
            try {
                switch (action) {
                    case "open": {
                        open(scanner);
                        break;
                    }
                    case "delete": {
                        delete(scanner);
                        break;
                    }
                    case "balance": {
                        balance(scanner);
                        break;
                    }
                    case "withdraw": {
                        withdraw(scanner);
                        break;
                    }
                    case "deposit": {
                        deposit(scanner);
                        break;
                    }
                    case "history": {
                        showHistory();
                        break;
                    }
                    case "search": {
                        search(scanner);
                        break;
                    }
                    case "accounts": {
                        showAccounts();
                        break;
                    }
                    case "exit": {
                        exit(scanner);
                        break;
                    }
                    default: {
                        System.out.println("Я не знаю такого действия");

                        System.out.println("\n-----------------------------\n");
                        break;
                    }
                }
            }
            catch (AccountNotFoundException | InsufficientFundsException |
                    InvalidAmountException | TheSameAccountException | EmptyAccountNameException e) {
                System.out.println(RED + "Ошибка: " + e.getMessage() + RESET);
            }
            catch (NumberFormatException e) {
                System.out.println(RED + "Ошибка: Введите корректное число!" + RESET);
            }
            catch (Exception e) {
                System.out.println(RED + "Неизвестная ошибка: " + e.getMessage() + RESET);
            }
            finally {
                System.out.println("\n-----------------------------\n");
            }
        }
    }

    private void welcome_message() {
        System.out.println("""
                Выберете действие:
                open - открыть новый счёт
                delete - удалить счёт
                balance - показать баланс
                withdraw - снять деньги со счёта
                deposit - положить деньги на счёт
                history - показать историю транзакций
                search - найти транзакции по атрибутам
                accounts - показать все аккаунты
                Напишите exit для выхода""");
    }


    private void validCreateAccount(String name){
        if (name.isEmpty()) {
            throw new EmptyAccountNameException();
        }

        if (accounts.get(name) != null) {
            throw new TheSameAccountException(name);
        }
    }

    private void validUseAccount(String name){
        if (name.isEmpty()) {
            throw new EmptyAccountNameException();
        }

        if (accounts.get(name) == null) {
            throw new AccountNotFoundException(name);
        }
    }

    public void open(Scanner scanner) {
        System.out.println("Введите имя нового счёта: ");
        String name = scanner.nextLine();

        validCreateAccount(name);

        BankAccount account = new BankAccount(name);
        accounts.put(name, account);
        count_accounts++;
        System.out.println("Счёт с именем " + name + " успешно создан!");

        System.out.println("\n-----------------------------\n");
    }

    public void delete(Scanner scanner) {
        System.out.println("Введите имя удаляемого счёта: ");
        String name = scanner.nextLine();

        validUseAccount(name);

        accounts.remove(name);
        count_accounts--;
        System.out.println("Счёт с именем " + name + " успешно удалён!");

        System.out.println("\n-----------------------------\n");
    }

    public void balance(Scanner scanner) {
        if (count_accounts > 0) {
            System.out.println("Введите имя счёта, у которого хотите узнать баланс: ");
            String name = scanner.nextLine();

            validUseAccount(name);

            BankAccount account = accounts.get(name);
            account.showBalance();
        }
        else {
            System.out.println("У вас не открыто ни одного счёта!");

            System.out.println("\n-----------------------------\n");
        }
    }

    public void deposit(Scanner scanner) {
        System.out.println("Введите имя счёта, который хотите пополнить: ");
        String name = scanner.nextLine();

        validUseAccount(name);

        System.out.println("Введите суммму, на которую хотите пополнить: ");
        int sum = Integer.parseInt(scanner.nextLine());
        if (sum <= 0) {
            throw new InvalidAmountException("Сумма пополнения должна быть положительной: " + sum);
        }

        BankAccount account = accounts.get(name);
        account.deposit(sum);
        System.out.println("Баланс счёта " + name + " пополнен на сумму " + sum);
        account.showBalance();
        account.getHistory().add(new Transaction(sum, TransactionType.DEPOSIT, name, account.getBalance()));

        System.out.println("\n-----------------------------\n");
    }

    public void withdraw(Scanner scanner) {
        System.out.println("Введите имя счёта, с которого хотите снять: ");
        String name = scanner.nextLine();

        validUseAccount(name);

        System.out.println("Текущий баланс счёта " + name + " равен " + accounts.get(name).getBalance() + ". Введите суммму, которую хотите снять: ");
        int sum = Integer.parseInt(scanner.nextLine());
        if (sum <= 0) {
            throw new InvalidAmountException("Сумма снятия должна быть положительной: " + sum);
        }
        if (accounts.get(name).getBalance() < sum) {
            throw new InsufficientFundsException(accounts.get(name).getBalance(), sum);
        }
        BankAccount account = accounts.get(name);
        account.withdraw(sum);
        System.out.println("С баланса счёта " + name + " снята сумма " + sum);
        account.showBalance();
        account.getHistory().add(new Transaction(sum, TransactionType.WITHDRAWAL, name, account.getBalance()));

        System.out.println("\n-----------------------------\n");
    }

    public void showHistory() {
        System.out.println("История всех транзакций на аккаунтах: ");
        for (BankAccount account: accounts.values()) {
            for (Transaction transaction: account.getHistory()) {
                transaction.print();
            }
        }

        System.out.println("\n-----------------------------\n");

    }

    public void search(Scanner scanner) {
        System.out.println("""
                Выбери параметр поиска:
                1 - по дате
                2 - по типу операции
                3 - по имени аккаунта""");

        int choice = Integer.parseInt(scanner.nextLine());
        switch (choice) {
            case 1: {
                searchByDate(scanner);
                break;
            }
            case 2: {
                searchByType(scanner);
                break;
            }
            case 3: {
                searchByName(scanner);
                break;
            }
            default: {
                System.out.println("Выберите одну из предложенных опций.");
            }
        }
    }

    private void searchByDate(Scanner scanner) {
        System.out.println("Введите дату в формате ГГГГ-ММ-ДД: ");
        String dateInput = scanner.nextLine();

        try {
            java.time.LocalDate searchDate = java.time.LocalDate.parse(dateInput);
            boolean flag = false;

            System.out.println("Результаты поиска по дате: " + searchDate + ":");

            for (BankAccount account : accounts.values()) {
                for (Transaction transaction : account.getHistory()) {
                    if (transaction.getDate().equals(searchDate)) {
                        transaction.print();
                        flag = true;
                    }
                }
            }

            if (!flag) {
                System.out.println("Транзакции за указанную дату не найдены.");
            }

        }
        catch (java.time.format.DateTimeParseException e) {
            System.out.println("Неверный формат даты! Используйте ГГГГ-ММ-ДД");
        }
    }

    private void searchByType(Scanner scanner) {
        System.out.println("""
            Выберите тип операции:
            1 - Пополнение;
            2 - Снятие""");
        boolean flag = false;
        int choice = Integer.parseInt(scanner.nextLine());

        for (BankAccount account: accounts.values()) {
            for (Transaction transaction: account.getHistory()) {
                switch (choice) {
                    case 1: {
                        if (transaction.getType() == TransactionType.DEPOSIT) {
                            transaction.print();
                            flag = true;
                        }
                        break;
                    }

                    case 2: {
                        if (transaction.getType() == TransactionType.WITHDRAWAL) {
                            transaction.print();
                            flag = true;
                        }
                        break;
                    }

                    default: {
                        System.out.println("Выберите одну из предложенных опций.");
                        break;
                    }
                }
            }
        }

        if (!flag) {
            System.out.println("Транзакций данного типа не было совершено");

            System.out.println("\n-----------------------------\n");
        }

    }

    private void searchByName(Scanner scanner) {
        System.out.println("Введите имя счёта: ");
        String name = scanner.nextLine();

        validUseAccount(name);

        if (accounts.get(name).getHistory().isEmpty()) {
            System.out.println("История транзакций счёта " + name + " пуста");

            System.out.println("\n-----------------------------\n");
            return;
        }
        System.out.println("История транзакций счёта " + name + ": ");
        for (Transaction transaction: accounts.get(name).getHistory()) {
            transaction.print();
        }
    }

    public void showAccounts() {
        if (accounts.isEmpty()) {
            System.out.println("У вас нет открытых счетов");

            System.out.println("\n-----------------------------\n");
            return;
        }
        System.out.println("Список ваших счетов: ");
        for (BankAccount account: accounts.values()) {
            System.out.println(account.getName());
        }

        System.out.println("\n-----------------------------\n");
    }

    private void exit(Scanner scanner) {
        System.out.println("Спасибо за использование нашего банка! До свидания!");
        scanner.close();
        System.exit(0);
    }
}
