package devPilot.backend.chat;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/chat")
@RequiredArgsConstructor
public class ChatController {

    private final RAGService ragService;

    @PostMapping
    public ChatResponse chat(
            @RequestHeader("X-Tenant-Id") String tenantId,
            @RequestHeader("X-User-Id") String userId,
            @RequestBody ChatRequest request) {
        return ragService.askQuestion(tenantId, userId, request.conversationId(), request.question());
    }
}
