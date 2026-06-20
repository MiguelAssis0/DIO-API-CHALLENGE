package dio.budgeting.application;

import dio.budgeting.application.input.PersistTransactionInput;
import dio.budgeting.application.output.TransactionOutput;
import dio.budgeting.domain.Transaction;
import dio.budgeting.domain.TransactionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Service;

@Service
public class PersistTransactionUseCase {
    private static final Logger log = LoggerFactory.getLogger(PersistTransactionUseCase.class);

    private final TransactionRepository transactionRepository;
    private final TransactionAuditService transactionAuditService;

    public PersistTransactionUseCase(TransactionRepository transactionRepository,
                                     TransactionAuditService transactionAuditService) {
        this.transactionRepository = transactionRepository;
        this.transactionAuditService = transactionAuditService;
    }

    @Tool(name = "persist-transaction", description = "Persiste uma nova transação financeira")
    public TransactionOutput execute(PersistTransactionInput input) {
        try {
            TransactionValidation.requireDescription(input.description());
            TransactionValidation.requirePositiveAmount(input.amount());
            TransactionValidation.requireCategory(input.category());

            var transaction = transactionRepository.save(
                    new Transaction(input.description(), input.amount(), input.category()));

            log.info("Transaction created: id={}, source={}", transaction.getId().uuid(), AuditContext.currentSource());
            transactionAuditService.success(AuditContext.currentSource(), "CREATE", transaction.getId(), "Transação criada.");
            return TransactionOutput.from(transaction);
        } catch (RuntimeException exception) {
            transactionAuditService.error(AuditContext.currentSource(), "CREATE", exception.getMessage());
            throw exception;
        }
    }
}
