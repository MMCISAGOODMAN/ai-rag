package com.example.airag.controller;

import com.example.airag.model.DocumentEntity;
import com.example.airag.service.RagService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/rag")
@RequiredArgsConstructor
public class RagController {

    private final RagService ragService;

    @PostMapping("/ask")
    public ResponseEntity<RagResponse> askQuestion(@RequestBody RagRequest request) {
        try {
            String answer = ragService.askQuestion(request.question());
            return ResponseEntity.ok(new RagResponse(answer, true));
        } catch (Exception e) {
            log.error("Error processing question: {}", request.question(), e);
            return ResponseEntity.ok(new RagResponse("抱歉，处理您的问题时出现了错误。", false));
        }
    }

    @PostMapping("/documents")
    public ResponseEntity<String> uploadDocument(@RequestParam("file") MultipartFile file) {
        try {
            ragService.ingestDocument(file);
            return ResponseEntity.ok("文档上传并处理成功");
        } catch (Exception e) {
            log.error("Error uploading document", e);
            return ResponseEntity.badRequest().body("文档上传失败: " + e.getMessage());
        }
    }

    @GetMapping("/documents")
    public ResponseEntity<List<DocumentEntity>> getAllDocuments() {
        List<DocumentEntity> documents = ragService.getAllDocuments();
        return ResponseEntity.ok(documents);
    }

    @DeleteMapping("/documents/{id}")
    public ResponseEntity<String> deleteDocument(@PathVariable Long id) {
        try {
            ragService.deleteDocument(id);
            return ResponseEntity.ok("文档删除成功");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("文档删除失败");
        }
    }

    // Request/Response DTOs
    public record RagRequest(String question) {}

    public record RagResponse(String answer, boolean success) {}
}
