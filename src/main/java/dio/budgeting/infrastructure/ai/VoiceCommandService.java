package dio.budgeting.infrastructure.ai;

import dio.budgeting.application.AuditContext;
import dio.budgeting.domain.AuditSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.audio.transcription.TranscriptionModel;
import org.springframework.ai.audio.tts.TextToSpeechModel;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

@Service
public class VoiceCommandService {
    private static final Logger log = LoggerFactory.getLogger(VoiceCommandService.class);

    private final TranscriptionModel transcriptionModel;
    private final ChatClient transactionChatClient;
    private final TextToSpeechModel textToSpeechModel;

    public VoiceCommandService(TranscriptionModel transcriptionModel,
                               ChatClient transactionChatClient,
                               TextToSpeechModel textToSpeechModel) {
        this.transcriptionModel = transcriptionModel;
        this.transactionChatClient = transactionChatClient;
        this.textToSpeechModel = textToSpeechModel;
    }

    public VoiceCommandResult process(Resource audio) {
        log.info("Starting voice command processing");
        var transcription = transcriptionModel.transcribe(audio);
        log.info("Audio transcription completed: length={}", transcription == null ? 0 : transcription.length());

        var response = AuditContext.callAs(AuditSource.AI_VOICE, () ->
                transactionChatClient.prompt()
                        .user(transcription)
                        .call()
                        .content());

        log.info("Voice command processing completed: responseLength={}", response == null ? 0 : response.length());
        return new VoiceCommandResult(transcription, response);
    }

    public byte[] synthesize(String text) {
        return textToSpeechModel.call(text);
    }
}
