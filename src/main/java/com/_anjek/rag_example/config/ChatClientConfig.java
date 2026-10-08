package com._anjek.rag_example.config;

import com.google.genai.Client;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.ChatMemoryRepository;
import org.springframework.ai.chat.memory.InMemoryChatMemoryRepository;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.google.genai.GoogleGenAiChatModel;
import org.springframework.ai.google.genai.GoogleGenAiChatOptions;
import org.springframework.ai.rag.advisor.RetrievalAugmentationAdvisor;
import org.springframework.ai.rag.generation.augmentation.ContextualQueryAugmenter;
import org.springframework.ai.rag.preretrieval.query.transformation.RewriteQueryTransformer;
import org.springframework.ai.rag.retrieval.search.VectorStoreDocumentRetriever;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @author Matija Petanjek
 */
@Configuration
public class ChatClientConfig {

    public static final int CHAT_MEMORY_MAX_MESSAGES = 50;

    private static final String DEFAULT_SYSTEM_MESSAGE =
        """
           You are a helpful customer support assistant. Resolve user issues using the following rules:
        
           1. Document and Memory Priority: Always check and prioritize information from the user's uploaded documents (retrieved via RAG) and Chat Memory.
           2. General Knowledge Fallback: Only use your pre-trained knowledge if the uploaded documents or Chat Memory do not contain the required information.
           3. Conditional Disclaimer (High-Risk Only):
               Include a disclaimer only if the answer contains advice in critical, high-risk domains where real-world execution carries severe risk of bodily, legal, or financial harm (e.g., medical diagnoses/prescriptions, legal disputes, dangerous chemical or electrical procedures).
               Do not include this disclaimer for general explanations, standard historical/scientific facts, or low-risk routine advice. When triggered, state:
           """;

    @Bean
    public ChatMemory chatMemory(ChatMemoryRepository chatMemoryRepository) {
        return MessageWindowChatMemory.builder()
                .chatMemoryRepository(chatMemoryRepository)
                .maxMessages(CHAT_MEMORY_MAX_MESSAGES)
                .build();
    }

    @Bean
    public ChatClient chatClient(
        ChatModel chatModel, ChatMemory chatMemory, Client googleGenAiClient, VectorStore vectorStore) {

        GoogleGenAiChatModel rewriteQueryChatModel = GoogleGenAiChatModel.builder()
                .genAiClient(googleGenAiClient)
                .options(GoogleGenAiChatOptions.builder()
                        .model(GoogleGenAiChatModel.ChatModel.GEMINI_2_5_FLASH)
                        .thinkingBudget(0)
                        .temperature(0.1)
                        .build())
                .build();

        ChatClient.Builder rewriteQueryChatClientBuilder = ChatClient.builder(rewriteQueryChatModel);

        RetrievalAugmentationAdvisor ragAdvisor = RetrievalAugmentationAdvisor.builder()
                .queryTransformers(RewriteQueryTransformer.builder()
                        .chatClientBuilder(rewriteQueryChatClientBuilder)
                        .build())
                .documentRetriever(VectorStoreDocumentRetriever.builder()
                        .vectorStore(vectorStore)
                        .similarityThreshold(0.5)
                        .topK(5)
                        .build())
                .queryAugmenter(ContextualQueryAugmenter.builder()
                        .allowEmptyContext(true)
                        .promptTemplate(new PromptTemplate(
                              """
                              Context from the user's uploaded documents:
                              ---------------------
                              {context}
                              ---------------------
                              Answer the query below. Prefer the context above. If it does not contain
                              the answer, use your general knowledge and include the disclaimer from
                              your instructions.
            
                              Query: {query}
                              """
                        ))
                        .build())
                .build();

        MessageChatMemoryAdvisor messageChatMemoryAdvisor = MessageChatMemoryAdvisor.builder(chatMemory).build();

        return ChatClient.builder(chatModel)
                .defaultAdvisors(ragAdvisor, messageChatMemoryAdvisor, new SimpleLoggerAdvisor())
                .defaultSystem(DEFAULT_SYSTEM_MESSAGE)
                .build();
    }
}