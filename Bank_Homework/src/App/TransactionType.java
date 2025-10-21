package App;

public enum TransactionType {
    DEPOSIT ("Пополнение"),
    WITHDRAWAL ("Снятие");

    private final String title;
    TransactionType(String title) {
        this.title = title;
    }

    public String getTitle() {
        return title;
    }
}
