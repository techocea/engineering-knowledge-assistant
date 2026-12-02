package devPilot.backend.service;

import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RAGService {
    private final VectorStore vectorStore;
    private final ChatClient  chatClient;

    public String askQuestion(String question){
        return "";
    }
}
