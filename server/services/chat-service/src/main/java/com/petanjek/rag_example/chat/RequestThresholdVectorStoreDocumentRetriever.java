package com.petanjek.rag_example.chat;

import java.util.List;
import java.util.function.Supplier;

import org.jspecify.annotations.Nullable;
import org.springframework.ai.document.Document;
import org.springframework.ai.rag.Query;
import org.springframework.ai.rag.retrieval.search.DocumentRetriever;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.filter.Filter;
import org.springframework.ai.vectorstore.filter.FilterExpressionTextParser;
import org.springframework.util.Assert;
import org.springframework.util.StringUtils;

public final class RequestThresholdVectorStoreDocumentRetriever implements DocumentRetriever {

    public static final String FILTER_EXPRESSION = "vector_store_filter_expression";

    public static final String SIMILARITY_THRESHOLD = "vector_store_similarity_threshold";

    private final VectorStore vectorStore;

    private final Integer topK;

    private final Supplier<Filter.@Nullable Expression> filterExpression;

    public RequestThresholdVectorStoreDocumentRetriever(VectorStore vectorStore, @Nullable Integer topK,
            @Nullable Supplier<Filter.@Nullable Expression> filterExpression) {
        Assert.notNull(vectorStore, "vectorStore cannot be null");
        Assert.isTrue(topK == null || topK > 0, "topK must be greater than 0");
        this.vectorStore = vectorStore;
        this.topK = topK != null ? topK : SearchRequest.DEFAULT_TOP_K;
        this.filterExpression = filterExpression != null ? filterExpression : () -> null;
    }

    @Override
    public List<Document> retrieve(Query query) {
        Assert.notNull(query, "query cannot be null");
        SearchRequest searchRequest = SearchRequest.builder()
            .query(query.text())
            .filterExpression(computeRequestFilterExpression(query))
            .similarityThreshold(requestSimilarityThreshold(query))
            .topK(this.topK)
            .build();
        return this.vectorStore.similaritySearch(searchRequest);
    }

    private double requestSimilarityThreshold(Query query) {
        Object similarityThreshold = query.context().get(SIMILARITY_THRESHOLD);
        Assert.isInstanceOf(Number.class, similarityThreshold,
            "query context must contain a numeric " + SIMILARITY_THRESHOLD);
        double threshold = ((Number) similarityThreshold).doubleValue();
        Assert.isTrue(threshold >= 0.0 && threshold <= 1.0, "similarityThreshold must be between 0.0 and 1.0");
        return threshold;
    }

    private Filter.@Nullable Expression computeRequestFilterExpression(Query query) {
        Object contextFilterExpression = query.context().get(FILTER_EXPRESSION);
        if (contextFilterExpression instanceof Filter.Expression expression) {
            return expression;
        }
        if (contextFilterExpression != null && StringUtils.hasText(contextFilterExpression.toString())) {
            return new FilterExpressionTextParser().parse(contextFilterExpression.toString());
        }
        return this.filterExpression.get();
    }

    public static Builder builder() {
        return new Builder();
    }

    public static final class Builder {

        private @Nullable VectorStore vectorStore;

        private @Nullable Integer topK;

        private @Nullable Supplier<Filter.@Nullable Expression> filterExpression;

        private Builder() {
        }

        public Builder vectorStore(VectorStore vectorStore) {
            this.vectorStore = vectorStore;
            return this;
        }

        public Builder topK(Integer topK) {
            this.topK = topK;
            return this;
        }

        public Builder filterExpression(Filter.Expression filterExpression) {
            this.filterExpression = () -> filterExpression;
            return this;
        }

        public Builder filterExpression(Supplier<Filter.@Nullable Expression> filterExpression) {
            this.filterExpression = filterExpression;
            return this;
        }

        public RequestThresholdVectorStoreDocumentRetriever build() {
            Assert.state(this.vectorStore != null, "vectorStore cannot be null");
            return new RequestThresholdVectorStoreDocumentRetriever(this.vectorStore, this.topK, this.filterExpression);
        }
    }
}
