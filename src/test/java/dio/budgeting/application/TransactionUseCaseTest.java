package dio.budgeting.application;

import dio.budgeting.application.input.PersistTransactionInput;
import dio.budgeting.application.input.UpdateTransactionInput;
import dio.budgeting.domain.Category;
import dio.budgeting.domain.Transaction;
import dio.budgeting.domain.TransactionId;
import dio.budgeting.domain.TransactionRepository;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class TransactionUseCaseTest {
    private final TransactionRepository transactionRepository = mock(TransactionRepository.class);
    private final TransactionAuditService transactionAuditService = mock(TransactionAuditService.class);

    @Test
    void should_createTransaction_when_inputIsValid() {
        var transaction = new Transaction(new TransactionId(UUID.randomUUID()), "Mercado", 8050, Category.GROCERIES);
        when(transactionRepository.save(any(Transaction.class))).thenReturn(transaction);

        var useCase = new PersistTransactionUseCase(transactionRepository, transactionAuditService);

        var output = useCase.execute(new PersistTransactionInput("Mercado", 8050, Category.GROCERIES));

        assertThat(output.value()).isEqualTo(80.50);
        verify(transactionRepository).save(any(Transaction.class));
    }

    @Test
    void should_rejectCreateTransaction_when_amountIsInvalid() {
        var useCase = new PersistTransactionUseCase(transactionRepository, transactionAuditService);

        assertThatThrownBy(() -> useCase.execute(new PersistTransactionInput("Mercado", 0, Category.GROCERIES)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Informe um valor maior que zero para a transação.");

        verify(transactionRepository, never()).save(any(Transaction.class));
    }

    @Test
    void should_updateTransaction_when_idExists() {
        var id = UUID.randomUUID();
        var transaction = new Transaction(new TransactionId(id), "Mercado", 8050, Category.GROCERIES);
        when(transactionRepository.findById(new TransactionId(id))).thenReturn(Optional.of(transaction));
        when(transactionRepository.save(any(Transaction.class)))
                .thenReturn(new Transaction(new TransactionId(id), "Farmácia", 3210, Category.PHARMA));

        var useCase = new UpdateTransactionUseCase(transactionRepository, transactionAuditService);

        var output = useCase.execute(new UpdateTransactionInput(id.toString(), "Farmácia", 3210, Category.PHARMA));

        assertThat(output.description()).isEqualTo("Farmácia");
        assertThat(output.value()).isEqualTo(32.10);
    }

    @Test
    void should_rejectDeleteTransaction_when_idIsMissing() {
        var useCase = new DeleteTransactionUseCase(transactionRepository, transactionAuditService);

        assertThatThrownBy(() -> useCase.execute(" "))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Informe o ID da transação para executar esta ação.");

        verify(transactionRepository, never()).deleteById(any(TransactionId.class));
    }

    @Test
    void should_listAllTransactions() {
        var transaction = new Transaction(new TransactionId(UUID.randomUUID()), "Combustível", 20000, Category.AUTO);
        when(transactionRepository.findAll()).thenReturn(List.of(transaction));

        var useCase = new ListTransactionsUseCase(transactionRepository, transactionAuditService);

        var output = useCase.execute();

        assertThat(output).hasSize(1);
        assertThat(output.getFirst().value()).isEqualTo(200.00);
    }
}
