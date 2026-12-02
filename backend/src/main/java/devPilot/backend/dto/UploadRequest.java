package devPilot.backend.dto;

public record UploadRequest(
        String filename,
        int totalPages,
        int totalChunks
) {
}
