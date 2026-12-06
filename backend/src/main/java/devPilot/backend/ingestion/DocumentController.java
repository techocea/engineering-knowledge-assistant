package devPilot.backend.ingestion;

import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
@RequestMapping("/api/documents")
@RequiredArgsConstructor
public class DocumentController {

    private final DocumentService documentService;

    @PostMapping(
            value = "/upload",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public UploadResponse uploadPdf(
            @RequestHeader("X-Tenant-Id") String tenantId,
            @RequestParam("file") MultipartFile file) throws IOException {
        return documentService.uploadPdf(tenantId, file);

    }
}
