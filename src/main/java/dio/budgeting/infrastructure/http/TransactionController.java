package dio.budgeting.infrastructure.http;

import dio.budgeting.application.ListTransactionsByCategoryUseCase;
import dio.budgeting.application.ListTransactionsUseCase;
import dio.budgeting.application.PersistTransactionUseCase;
import dio.budgeting.application.DeleteTransactionUseCase;
import dio.budgeting.application.UpdateTransactionUseCase;
import dio.budgeting.application.input.UpdateTransactionInput;
import dio.budgeting.domain.Category;
import dio.budgeting.infrastructure.ai.VoiceCommandService;
import dio.budgeting.infrastructure.http.request.TransactionRequest;
import dio.budgeting.infrastructure.http.response.TransactionResponse;
import dio.budgeting.infrastructure.http.response.VoiceCommandResponse;
import jakarta.validation.Valid;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/transactions")
public class TransactionController {
    private final PersistTransactionUseCase persistTransactionUseCase;
    private final ListTransactionsUseCase listTransactionsUseCase;
    private final ListTransactionsByCategoryUseCase listTransactionsByCategoryUseCase;
    private final UpdateTransactionUseCase updateTransactionUseCase;
    private final DeleteTransactionUseCase deleteTransactionUseCase;
    private final VoiceCommandService voiceCommandService;

    public TransactionController(PersistTransactionUseCase persistTransactionUseCase,
                                 ListTransactionsUseCase listTransactionsUseCase,
                                 ListTransactionsByCategoryUseCase listTransactionsByCategoryUseCase,
                                 UpdateTransactionUseCase updateTransactionUseCase,
                                 DeleteTransactionUseCase deleteTransactionUseCase,
                                 VoiceCommandService voiceCommandService) {
        this.persistTransactionUseCase = persistTransactionUseCase;
        this.listTransactionsUseCase = listTransactionsUseCase;
        this.listTransactionsByCategoryUseCase = listTransactionsByCategoryUseCase;
        this.updateTransactionUseCase = updateTransactionUseCase;
        this.deleteTransactionUseCase = deleteTransactionUseCase;
        this.voiceCommandService = voiceCommandService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TransactionResponse createTransaction(@Valid @RequestBody TransactionRequest request) {
        var transaction = persistTransactionUseCase.execute(request.toInput());
        return TransactionResponse.from(transaction);
    }

    @GetMapping
    public List<TransactionResponse> readTransactions() {
        return listTransactionsUseCase.execute().stream().map(TransactionResponse::from).toList();
    }

    @GetMapping("/categories/{category}")
    public List<TransactionResponse> readTransactions(@PathVariable Category category) {
        return listTransactionsByCategoryUseCase.execute(category).stream().map(TransactionResponse::from).toList();
    }

    @GetMapping("/{category}")
    public List<TransactionResponse> readTransactionsLegacy(@PathVariable Category category) {
        return readTransactions(category);
    }

    @PutMapping("/{id}")
    public TransactionResponse updateTransaction(@PathVariable String id,
                                                 @Valid @RequestBody TransactionRequest request) {
        var transaction = updateTransactionUseCase.execute(
                new UpdateTransactionInput(id, request.description(), request.amount(), request.category()));
        return TransactionResponse.from(transaction);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteTransaction(@PathVariable String id) {
        deleteTransactionUseCase.execute(id);
    }

    @PostMapping(value = "/voice", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public VoiceCommandResponse processVoiceCommand(@RequestParam("file") MultipartFile file) {
        validateAudioFile(file);
        return VoiceCommandResponse.from(voiceCommandService.process(file.getResource()));
    }

    @PostMapping(value = "/ai", consumes = MediaType.MULTIPART_FORM_DATA_VALUE, produces = "audio/mp3")
    ResponseEntity<Resource> processVoiceCommandAsAudio(@RequestParam("file") MultipartFile file) {
        validateAudioFile(file);
        var result = voiceCommandService.process(file.getResource());
        byte[] audio = voiceCommandService.synthesize(result.response());
        var resource = new ByteArrayResource(audio);

        return ResponseEntity.ok()
                .contentType(MediaType.valueOf("audio/mp3"))
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment()
                                .filename("audio.mp3")
                                .build()
                .toString())
                .body(resource);
    }

    private void validateAudioFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Envie um arquivo de áudio para processar o comando.");
        }
    }
}
