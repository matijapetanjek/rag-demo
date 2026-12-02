package com.petanjek.rag_example.web;

import com.petanjek.rag_example.chat.analytics.RAGTurnService;
import com.petanjek.rag_example.web.dto.RAGTurnResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/rag-analytics")
public class RAGAnalyticsController {

    private final RAGTurnService ragTurnService;

    public RAGAnalyticsController(RAGTurnService ragTurnService) {
        this.ragTurnService = ragTurnService;
    }

    @GetMapping("/conversations/{conversationId}/turns")
    public List<RAGTurnResponse> turns(@PathVariable UUID conversationId) {
        return ragTurnService.getRAGTurns(conversationId).stream().map(RAGTurnResponse::from).toList();
    }
}
