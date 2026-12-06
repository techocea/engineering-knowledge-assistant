package devPilot.backend.ingestion;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.pdf.PagePdfDocumentReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.filter.Filter;
import org.springframework.ai.vectorstore.filter.FilterExpressionBuilder;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.Instant;
import java.util.*;
import java.util.stream.IntStream;

@Slf4j
@Service
@RequiredArgsConstructor
public class DocumentService {

    private static final int CHUNK_SIZE_TOKENS = 1000;

    private final VectorStore vectorStore;

    //split the documents into smaller chunks
    private final TokenTextSplitter splitter = TokenTextSplitter.builder()
            .withChunkSize(CHUNK_SIZE_TOKENS)
            .withMaxNumChunks(10000)
            .withKeepSeparator(true)
            .withMinChunkLengthToEmbed(5)
            .build();

    public UploadResponse uploadPdf(String tenantId, MultipartFile file) throws IOException {
        long start = System.currentTimeMillis();

        //check whether tenantId is present in the request
        if (tenantId == null || tenantId.isBlank()) {
            throw new IllegalArgumentException("Tenant id is required");
        }

        //validate the uploaded file
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Please upload a PDF file");
        }

        String filename = file.getOriginalFilename();

        if (filename == null || !filename.toLowerCase().endsWith(".pdf")) {
            throw new IllegalArgumentException("Document must be a PDF");
        }

        //step1: Extract text, one Document per page (blank pages are dropped)
        List<Document> pages = new PagePdfDocumentReader(new ByteArrayResource(file.getBytes()))
                .read()
                .stream()
                .filter(page -> page.getText() != null && !page.getText().isBlank())
                .toList();

        if (pages.isEmpty()) {
            throw new IllegalArgumentException("No readable text found");
        }

        //step2: Attach metadata
        String documentId = UUID.randomUUID().toString();
        String uploadedAt = Instant.now().toString();

        List<Document> pageDocuments  = pages.stream()
                .map(page -> {
                    Map<String, Object> metadata = new HashMap<>(page.getMetadata());
                    metadata.put("tenant_id", tenantId);
                    metadata.put("document_id", documentId);
                    metadata.put("filename", filename);
                    metadata.put("uploaded_at", uploadedAt);
                    return new Document(page.getText(),metadata);
                })
                .toList();

        //step3: Split into chunks and number them
        List<Document> splitChunks  = splitter.split(pageDocuments);
        List<Document> chunks = IntStream.range(0, splitChunks.size())
                .mapToObj(i -> splitChunks.get(i).mutate().metadata("chunk_index", i).build())
                .toList();

        //step4: Store the new version first, then remove older versions of the same file
        vectorStore.add(chunks);
        deleteOlderVersions(tenantId, filename, documentId);

        log.info("Ingested document tenant={} filename={} documentId={} pages={} chunks={} elapsedMs={}",
                tenantId, filename, documentId, pages.size(), chunks.size(),
                System.currentTimeMillis() - start);

        return new UploadResponse(
                documentId,
                filename,
                pages.size(),
                chunks.size()
        );
    }

    private void deleteOlderVersions(String tenantId, String filename, String currentDocumentId) {
        var b = new FilterExpressionBuilder();
        Filter.Expression olderVersions = b.and(
                b.and(b.eq("tenant_id", tenantId), b.eq("filename", filename)),
                b.ne("document_id", currentDocumentId)
        ).build();
        vectorStore.delete(olderVersions);
    }
}
