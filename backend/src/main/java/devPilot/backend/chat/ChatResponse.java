package devPilot.backend.chat;

import java.util.List;

public record ChatResponse(
        String question,
        String answer,
        int sourceCount,
        List<Citation> citations
) {
}
