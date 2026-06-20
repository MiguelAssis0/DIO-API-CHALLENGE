package dio.budgeting.application;

import dio.budgeting.domain.TransactionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Service;

@Service
public class DeleteTransactionUseCase {
    private static final Logger log = LoggerFactory.getLogger(DeleteTransactionUseCase.class);

    private final TransactionRepository transactionRepository;
    private final TransactionAuditService transactionAuditService;

    public DeleteTransactionUseCase(TransactionRepository transactionRepository,
                                    TransactionAuditService transactionAuditService) {
        this.transactionRepository = transactionRepository;
        this.transactionAuditService = transactionAuditService;
    }

    @Tool(name = "delete-transaction", description = "Remove uma transação financeira existente. Use somente quando o ID estiver claro.")
    public String execute(@ToolParam(description = "ID da transação existente") String id) {
        try {
            var transactionId = TransactionValidation.parseRequiredId(id);
            if (transactionRepository.findById(transactionId).isEmpty()) {
                throw new TransactionNotFoundException(id);
            }

            transactionRepository.deleteById(transactionId);
            log.info("Transaction deleted: id={}, source={}", transactionId.uuid(), AuditContext.currentSource());
            transactionAuditService.success(AuditContext.currentSource(), "DELETE", transactionId, "Transação removida.");
            return "Transação removida com sucesso.";
        } catch (RuntimeException exception) {
            transactionAuditService.error(AuditContext.currentSource(), "DELETE", exception.getMessage());
            throw exception;
        }
    }
}
