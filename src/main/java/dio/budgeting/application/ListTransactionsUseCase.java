package dio.budgeting.application;

import dio.budgeting.application.output.TransactionOutput;
import dio.budgeting.domain.TransactionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ListTransactionsUseCase {
    private static final Logger log = LoggerFactory.getLogger(ListTransactionsUseCase.class);

    private final TransactionRepository transactionRepository;
    private final TransactionAuditService transactionAuditService;

    public ListTransactionsUseCase(TransactionRepository transactionRepository,
                                   TransactionAuditService transactionAuditService) {
        this.transactionRepository = transactionRepository;
        this.transactionAuditService = transactionAuditService;
    }

    @Tool(name = "list-transactions", description = "Lista todas as transações financeiras cadastradas")
    public List<TransactionOutput> execute() {
        try {
            var transactions = transactionRepository.findAll().stream().map(TransactionOutput::from).toList();
            log.info("Transactions listed: count={}, source={}", transactions.size(), AuditContext.currentSource());
            transactionAuditService.success(AuditContext.currentSource(), "LIST", null, "Consulta executada.");
            return transactions;
        } catch (RuntimeException exception) {
            transactionAuditService.error(AuditContext.currentSource(), "LIST", exception.getMessage());
            throw exception;
        }
    }
}
