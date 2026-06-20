package dio.budgeting.application.input;

import dio.budgeting.domain.Category;
import org.springframework.ai.tool.annotation.ToolParam;

public record UpdateTransactionInput(
        @ToolParam(description = "ID da transação existente") String id,
        @ToolParam(description = "Nova descrição do gasto") String description,
        @ToolParam(description = "Novo valor do gasto em centavos") long amount,
        @ToolParam(description = "Nova categoria da transação") Category category) {
}
