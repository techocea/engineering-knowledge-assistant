package devPilot.backend.controller;

import devPilot.backend.dto.ChatRequest;
import devPilot.backend.dto.ChatResponse;
import devPilot.backend.service.RAGService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;

@RestController
@RequestMapping("/api/chat")
@RequiredArgsConstructor
public class ChatController {

    private final RAGService ragService;

    @PostMapping
    public ChatResponse chat(@RequestBody ChatRequest request) throws IOException {
        return ragService.askQuestion(request.question());
    }
}
