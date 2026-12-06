package devPilot.backend.chat;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class ConversationRepository {

    private final JdbcClient jdbc;

    public UUID create(String tenantId, String userId, String title) {
        return jdbc.sql("""
                            INSERT INTO conversations(tenant_id, user_id, title)
                            VALUES(:tenantId, :userId, :title)
                            RETURNING id
                        """)
                .param("tenantId", tenantId)
                .param("userId", userId)
                .param("title", title)
                .query(UUID.class)
                .single();
    }

    public boolean existsForUser(UUID conversationId, String tenantId, String userId) {
        return jdbc.sql("""
                        SELECT EXISTS(
                            SELECT 1 FROM conversations
                            WHERE id = :id AND tenant_id = :tenantId AND user_id = :userId
                        )
                        """)
                .param("id", conversationId)
                .param("tenantId", tenantId)
                .param("userId", userId)
                .query(Boolean.class)
                .single();
    }

    public void addMessage(UUID conversationId, String role, String content, String citationsJson) {
        jdbc.sql("""
                        INSERT INTO messages (conversation_id, role, content, citations)
                        VALUES (:conversationId, :role, :content, CAST(:citations AS jsonb))
                        """)
                .param("conversationId", conversationId)
                .param("role", role)
                .param("content", content)
                .param("citations", citationsJson)
                .update();
    }

    public void touch(UUID conversationId) {
        jdbc.sql("UPDATE conversations SET updated_at = now() WHERE id = :id")
                .param("id", conversationId)
                .update();
    }
}
