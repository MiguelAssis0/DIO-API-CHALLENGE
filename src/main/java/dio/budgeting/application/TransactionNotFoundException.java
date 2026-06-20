package dio.budgeting.application;

public class TransactionNotFoundException extends RuntimeException {
    public TransactionNotFoundException(String id) {
        super("Transação não encontrada: " + id);
    }
}
