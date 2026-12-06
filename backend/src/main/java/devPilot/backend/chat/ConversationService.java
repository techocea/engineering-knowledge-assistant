package devPilot.backend.chat;

import devPilot.backend.common.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.json.JsonMapper;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ConversationService {

    private static final int TITLE_MAX_CHARS = 60;

    private final ConversationRepository repository;
    private final JsonMapper jsonMapper = JsonMapper.builder().build();

    //Fails with 404 if the conversation doesn't exist or belongs to someone else.
    public void requireOwned(UUID conversationId, String tenantId, String userId) {
        if (!repository.existsForUser(conversationId, tenantId, userId)) {
            throw new ResourceNotFoundException("Conversation not found");
        }
    }

    /**
     * Saves the question and the answer together. Creates the conversation first
     * if conversationId is null. Returns the conversation id.
     */
    @Transactional
    public UUID saveExchange(String tenantId, String userId, UUID conversationId,
                             String question, String answer, List<Citation> citations) {
        UUID id = conversationId != null
                ? conversationId
                : repository.create(tenantId, userId, titleFrom(question));

        repository.addMessage(id, "user", question, "[]");
        repository.addMessage(id, "assistant", answer, jsonMapper.writeValueAsString(citations));
        repository.touch(id);
        return id;
    }

    private String titleFrom(String question) {
        String normalized = question.strip().replaceAll("\\s+", " ");
        return normalized.length() <= TITLE_MAX_CHARS
                ? normalized
                : normalized.substring(0, TITLE_MAX_CHARS).stripTrailing() + "…";
    }
}
