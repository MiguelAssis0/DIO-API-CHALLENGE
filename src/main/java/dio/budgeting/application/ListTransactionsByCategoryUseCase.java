package dio.budgeting.application;

import dio.budgeting.application.output.TransactionOutput;
import dio.budgeting.domain.Category;
import dio.budgeting.domain.TransactionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ListTransactionsByCategoryUseCase {
    private static final Logger log = LoggerFactory.getLogger(ListTransactionsByCategoryUseCase.class);

    private final TransactionRepository transactionRepository;
    private final TransactionAuditService transactionAuditService;

    public ListTransactionsByCategoryUseCase(TransactionRepository transactionRepository,
                                             TransactionAuditService transactionAuditService) {
        this.transactionRepository = transactionRepository;
        this.transactionAuditService = transactionAuditService;
    }

    @Tool(name = "list-transactions-by-category", description = "Lista transações financeiras por categoria")
    public List<TransactionOutput> execute(@ToolParam(description = "Categoria de uma transação") Category category) {
        try {
            TransactionValidation.requireCategory(category);
            var transactions = transactionRepository.findAllByCategory(category).stream().map(TransactionOutput::from).toList();
            log.info("Transactions listed by category: category={}, count={}, source={}",
                    category, transactions.size(), AuditContext.currentSource());
            transactionAuditService.success(AuditContext.currentSource(), "LIST_BY_CATEGORY", null,
                    "Consulta por categoria executada.");
            return transactions;
        } catch (RuntimeException exception) {
            transactionAuditService.error(AuditContext.currentSource(), "LIST_BY_CATEGORY", exception.getMessage());
            throw exception;
        }
    }
}
