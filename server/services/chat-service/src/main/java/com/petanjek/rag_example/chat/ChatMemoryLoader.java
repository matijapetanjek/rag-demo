package com.petanjek.rag_example.chat;

import com.petanjek.rag_example.config.ChatClientConfig;
import com.petanjek.rag_example.conversation.ConversationMemory;
import com.petanjek.rag_example.conversation.ConversationMessage;
import com.petanjek.rag_example.conversation.ConversationService;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

/**
 * Chat memory is in-memory only, so it is empty for a conversation resumed from the list or after a restart.
 * The conversation tables are the source of truth; reload the memory window from them.
 */
@Component
public class ChatMemoryLoader implements ConversationMemory {

    private final ChatMemory chatMemory;
    private final ConversationService conversationService;

    public ChatMemoryLoader(ChatMemory chatMemory, ConversationService conversationService) {
        this.chatMemory = chatMemory;
        this.conversationService = conversationService;
    }

    @Override
    public void loadIfEmpty(UUID conversationId) {
        String memoryId = conversationId.toString();
        if (!chatMemory.get(memoryId).isEmpty()) {
            return;
        }

        List<Message> history = conversationService
            .getConversationMessages(conversationId, ChatClientConfig.CHAT_MEMORY_MAX_MESSAGES).stream()
            .map(ChatMemoryLoader::toMessage)
            .toList();

        if (!history.isEmpty()) {
            chatMemory.add(memoryId, history);
        }
    }

    @Override
    public void clear(UUID conversationId) {
        chatMemory.clear(conversationId.toString());
    }

    private static Message toMessage(ConversationMessage message) {
        return switch (message.role()) {
            case USER -> new UserMessage(message.content());
            case ASSISTANT -> new AssistantMessage(message.content());
        };
    }
}