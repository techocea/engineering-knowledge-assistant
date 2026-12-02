package devPilot.backend.dto;

public record ChatResponse(
        String question,
        String answer,
        int numChunks
) {
}
