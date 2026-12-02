package devPilot.backend.service;

import devPilot.backend.dto.UploadRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.pdf.PagePdfDocumentReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class DocumentService {
    private final VectorStore vectorStore;

    public UploadRequest uploadPdf(MultipartFile file) throws IOException {
        //validate the uploaded file
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Please upload a PDF file");
        }

        String filename = file.getOriginalFilename();

        if (filename == null || !filename.endsWith(".pdf")) {
            throw new IllegalArgumentException("Document must be a PDF");
        }

        //convert file into spring resource
        ByteArrayResource resource = new ByteArrayResource(file.getBytes());

        //step1: extract text from pdf file
        PagePdfDocumentReader pdfReader = new PagePdfDocumentReader(resource);
        List<Document> pages = pdfReader.read();

        if (pages.isEmpty()) {
            throw new IllegalArgumentException("No readable data found");
        }

        //step2: add source metadata to documents
        List<Document> documents = new ArrayList<>();

        for (Document page : pages) {

            Map<String, Object> metadata = new HashMap<>(page.getMetadata());
            metadata.put("source", filename);

            Document document = new Document(page.getText(), metadata);
            documents.add(document);
        }

        //step3: split the documents into smaller chunks

        TokenTextSplitter splitter = TokenTextSplitter.builder()
                .withChunkSize(8000)
                .withMaxNumChunks(10000)
                .withKeepSeparator(true)
                .withMinChunkLengthToEmbed(5)
                .build();

        List<Document> chunks = splitter.split(documents);
        vectorStore.add(chunks);

        return new UploadRequest(
                filename,
                pages.size(),
                chunks.size()
        );
    }
}
