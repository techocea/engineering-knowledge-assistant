package devPilot.backend.ingestion;

public record UploadResponse(
        String documentId,
        String filename,
        int pages,
        int chunks
) {
}
