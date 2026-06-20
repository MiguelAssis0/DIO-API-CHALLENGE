package dio.budgeting.application;

import dio.budgeting.domain.Category;
import dio.budgeting.domain.TransactionId;

import java.util.UUID;

final class TransactionValidation {
    private TransactionValidation() {
    }

    static void requireDescription(String description) {
        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException("Informe uma descrição clara para a transação.");
        }
    }

    static void requirePositiveAmount(long amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Informe um valor maior que zero para a transação.");
        }
    }

    static void requireCategory(Category category) {
        if (category == null) {
            throw new IllegalArgumentException("Informe uma categoria válida para a transação.");
        }
    }

    static TransactionId parseRequiredId(String id) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Informe o ID da transação para executar esta ação.");
        }

        try {
            return new TransactionId(UUID.fromString(id));
        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException("O ID da transação informado é inválido.", exception);
        }
    }
}
