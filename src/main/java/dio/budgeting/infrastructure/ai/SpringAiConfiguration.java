package dio.budgeting.infrastructure.ai;

import dio.budgeting.application.DeleteTransactionUseCase;
import dio.budgeting.application.ListTransactionsByCategoryUseCase;
import dio.budgeting.application.ListTransactionsUseCase;
import dio.budgeting.application.PersistTransactionUseCase;
import dio.budgeting.application.UpdateTransactionUseCase;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

@Configuration
public class SpringAiConfiguration {
    @Bean
    ChatClient transactionChatClient(ChatClient.Builder chatClientBuilder,
                                     @Value("classpath:prompts/system-message.st") Resource systemPrompt,
                                     PersistTransactionUseCase persistTransactionUseCase,
                                     ListTransactionsUseCase listTransactionsUseCase,
                                     ListTransactionsByCategoryUseCase listTransactionsByCategoryUseCase,
                                     UpdateTransactionUseCase updateTransactionUseCase,
                                     DeleteTransactionUseCase deleteTransactionUseCase) throws IOException {
        return chatClientBuilder
                .defaultSystem(systemPrompt.getContentAsString(StandardCharsets.UTF_8))
                .defaultTools(
                        persistTransactionUseCase,
                        listTransactionsUseCase,
                        listTransactionsByCategoryUseCase,
                        updateTransactionUseCase,
                        deleteTransactionUseCase)
                .build();
    }
}
