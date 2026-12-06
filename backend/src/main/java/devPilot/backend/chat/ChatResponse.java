package devPilot.backend.chat;

import java.util.List;
import java.util.UUID;

public record ChatResponse(
        String question,
        String answer,
        int sourceCount,
        List<Citation> citations,
        UUID conversationId
) {
}
