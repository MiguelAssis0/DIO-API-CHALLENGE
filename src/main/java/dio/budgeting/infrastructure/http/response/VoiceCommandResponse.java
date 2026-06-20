package dio.budgeting.infrastructure.http.response;

import dio.budgeting.infrastructure.ai.VoiceCommandResult;

public record VoiceCommandResponse(String transcription, String message) {
    public static VoiceCommandResponse from(VoiceCommandResult result) {
        return new VoiceCommandResponse(result.transcription(), result.response());
    }
}
