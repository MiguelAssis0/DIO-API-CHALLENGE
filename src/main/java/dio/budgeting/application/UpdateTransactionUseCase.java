package dio.budgeting.application;

import dio.budgeting.application.input.UpdateTransactionInput;
import dio.budgeting.application.output.TransactionOutput;
import dio.budgeting.domain.TransactionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Service;

@Service
public class UpdateTransactionUseCase {
    private static final Logger log = LoggerFactory.getLogger(UpdateTransactionUseCase.class);

    private final TransactionRepository transactionRepository;
    private final TransactionAuditService transactionAuditService;

    public UpdateTransactionUseCase(TransactionRepository transactionRepository,
                                    TransactionAuditService transactionAuditService) {
        this.transactionRepository = transactionRepository;
        this.transactionAuditService = transactionAuditService;
    }

    @Tool(name = "update-transaction", description = "Atualiza uma transação financeira existente. Use somente quando o ID estiver claro.")
    public TransactionOutput execute(UpdateTransactionInput input) {
        try {
            var id = TransactionValidation.parseRequiredId(input.id());
            TransactionValidation.requireDescription(input.description());
            TransactionValidation.requirePositiveAmount(input.amount());
            TransactionValidation.requireCategory(input.category());

            var transaction = transactionRepository.findById(id)
                    .orElseThrow(() -> new TransactionNotFoundException(input.id()));

            var updated = transactionRepository.save(transaction.update(input.description(), input.amount(), input.category()));
            log.info("Transaction updated: id={}, source={}", updated.getId().uuid(), AuditContext.currentSource());
            transactionAuditService.success(AuditContext.currentSource(), "UPDATE", updated.getId(), "Transação atualizada.");
            return TransactionOutput.from(updated);
        } catch (RuntimeException exception) {
            transactionAuditService.error(AuditContext.currentSource(), "UPDATE", exception.getMessage());
            throw exception;
        }
    }
}
