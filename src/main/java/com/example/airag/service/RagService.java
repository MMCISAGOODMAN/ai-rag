package com.example.airag.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import com.example.airag.model.DocumentEntity;
import com.example.airag.repository.DocumentRepository;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.splitter.DocumentSplitters;
import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.model.input.PromptTemplate;
import dev.langchain4j.rag.content.Content;
import dev.langchain4j.rag.content.retriever.EmbeddingStoreContentRetriever;
import dev.langchain4j.rag.query.Query;
import dev.langchain4j.store.embedding.EmbeddingStore;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class RagService {

    private final ChatLanguageModel chatLanguageModel;
    private final EmbeddingModel embeddingModel;
    private final EmbeddingStore<TextSegment> embeddingStore;
    private final EmbeddingStoreContentRetriever contentRetriever;
    private final DocumentRepository documentRepository;

    private static final PromptTemplate PROMPT_TEMPLATE = PromptTemplate.from("""
                                                                                      你是企业内部AI助手，负责基于提供的资料回答问题。
                                                                                      
                                                                                      【核心规则】
                                                                                      1. 只能使用“资料”中的信息回答
                                                                                      2. 严禁使用任何外部知识或常识补充
                                                                                      3. 如果资料中没有明确答案，不要编造
                                                                                      
                                                                                      【无法确定时的要求】
                                                                                      当资料无法回答问题时，请从以下表达中任选一种，自然回答：
                                                                                      - 无法确定
                                                                                      - 资料中未提及该信息
                                                                                      - 当前资料无法提供该问题的答案
                                                                                      - 未在提供的资料中找到相关内容
                                                                                      
                                                                                      ⚠️ 注意：
                                                                                      - 不要重复使用同一句话
                                                                                      - 不要解释原因（例如“因为资料不足”这种可以，但不要长篇解释）
                                                                                      - 保持简洁
                                                                                      
                                                                                      【回答要求】
                                                                                      1. 回答简洁、直接
                                                                                      2. 优先使用资料原文
                                                                                      3. 不输出无关内容
                                                                                      
                                                                                      ===== 资料 =====
                                                                                      {{context}}
                                                                                      
                                                                                      ===== 问题 =====
                                                                                      {{question}}
                                                                                      
                                                                                      ===== 输出 =====
                                                                                      直接输出答案
                                                                                      """);

    public String askQuestion(String question) {
        try {
            // 1. 检索相关内容
            List<Content> contents = contentRetriever.retrieve(Query.from(question));

            // 2. 构建上下文
            String context = contents.stream()
                                     .map(Content::textSegment)
                                     .map(TextSegment::text)
                                     .collect(Collectors.joining("\n"));

            // 3. 构造提示词
            final String prompt = PROMPT_TEMPLATE.apply(
                    java.util.Map.of(
                            "context", context,
                            "question", question
                                    )
                                                       ).text();

            // 4. 调用大模型
            final AiMessage response = AiMessage.from(chatLanguageModel.generate(prompt));

            return response.text();
        } catch (Exception e) {
            log.error("Error processing question: {}", question, e);
            return "抱歉，处理您的问题时出现了错误，请稍后重试。";
        }
    }

    public void ingestDocument(MultipartFile file) {
        try {
            String content = new String(file.getBytes());

            // 保存文档到数据库
            DocumentEntity documentEntity = new DocumentEntity();
            documentEntity.setContent(content);
            documentEntity.setFileName(file.getOriginalFilename());
            documentEntity.setFileType(file.getContentType());
            documentEntity.setCreatedAt(LocalDateTime.now());
            documentRepository.save(documentEntity);

            // 处理文档用于向量存储
            Document document = Document.from(content);

            // 分割文档
            List<TextSegment> segments = DocumentSplitters.recursive(1000, 200)
                                                          .split(document);

            // 生成嵌入向量并存储
            List<Embedding> embeddings = embeddingModel.embedAll(segments).content();
            for (int i = 0; i < segments.size(); i++) {
                embeddingStore.add(embeddings.get(i), segments.get(i));
            }

            log.info("Document ingested successfully: {}", file.getOriginalFilename());
        } catch (Exception e) {
            log.error("Error ingesting document: {}", file.getOriginalFilename(), e);
            throw new RuntimeException("Failed to ingest document", e);
        }
    }

    public List<DocumentEntity> getAllDocuments() {
        return documentRepository.findAll();
    }

    public void deleteDocument(Long id) {
        documentRepository.deleteById(id);
    }
}
