package com.petanjek.rag_example.chat.analytics;

import com.petanjek.rag_example.analytics.RAGTurn;
import com.petanjek.rag_example.analytics.RAGTurnRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class RAGTurnService {

    private final RAGTurnRepository ragTurnRepository;

    public RAGTurnService(RAGTurnRepository ragTurnRepository) {
        this.ragTurnRepository = ragTurnRepository;
    }

    public List<RAGTurn> getRAGTurns(UUID conversationId) {
        return ragTurnRepository.findByConversationId(conversationId);
    }
}
