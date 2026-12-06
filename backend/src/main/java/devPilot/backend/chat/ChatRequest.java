package devPilot.backend.chat;

import java.util.UUID;

public record ChatRequest(
        String question,
        UUID conversationId
) {
}
