package com.example.airag.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.model.openai.OpenAiEmbeddingModel;
import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.rag.content.retriever.EmbeddingStoreContentRetriever;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.pgvector.PgVectorEmbeddingStore;

@Configuration
public class LangChain4jConfig {

    @Value("${openai.api-key}")
    private String openaiApiKey;

    @Value("${openai.url}")
    private String openaiUrl;

    @Value("${openai.model-name}")
    private String modelName;

    @Bean
    public ChatLanguageModel chatLanguageModel() {
        return OpenAiChatModel.builder()
                              .baseUrl(openaiUrl)
                              .apiKey(openaiApiKey)
                              .modelName(modelName)
                              .build();
    }

    @Bean
    public EmbeddingStore<TextSegment> embeddingStore() {
        return PgVectorEmbeddingStore.builder()
                                     .host("localhost")
                                     .port(5432)
                                     .database("ai_rag_db")
                                     .user("postgres")
                                     .password("123456")
                                     .table("knowledge")
                                     .dimension(1536)
                                     .createTable(false)// 禁用自动创建，使用 Flyway 管理
                                     .build();
    }

    @Bean
    public EmbeddingModel embeddingModel() {
        return OpenAiEmbeddingModel.builder()
                .baseUrl(openaiUrl)
                .apiKey(openaiApiKey)
                .modelName("text-embedding-3-small")
                .build();
    }

    @Bean
    public EmbeddingStoreContentRetriever contentRetriever(
            final EmbeddingStore embeddingStore,
            final EmbeddingModel embeddingModel) {
        return EmbeddingStoreContentRetriever.builder()
                                             .embeddingStore(embeddingStore)
                                             .embeddingModel(embeddingModel)
                                             .maxResults(3)
                                             .minScore(0.7)
                                             .build();
    }
}
