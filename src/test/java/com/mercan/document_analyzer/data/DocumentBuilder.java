package com.mercan.document_analyzer.data;


import com.mercan.document_analyzer.document.entity.Document;
import com.mercan.document_analyzer.user.entity.User;

import java.time.LocalDateTime;


public class DocumentBuilder {
    private Long id;
    private String name = "test-document.txt";
    private Integer wordCount = 10;
    private LocalDateTime uploadedAt = LocalDateTime.now();
    private String content = "This is test content for document analysis.";
    private User user;
    private final LocalDateTime createdAt = LocalDateTime.now();
    private final LocalDateTime updatedAt = LocalDateTime.now();

    private DocumentBuilder() {}

    public static DocumentBuilder aDocument() {
        return new DocumentBuilder();
    }

    public DocumentBuilder withId(Long id) {
        this.id = id;
        return this;
    }

    public DocumentBuilder withName(String name) {
        this.name = name;
        return this;
    }

    public DocumentBuilder uploadedAt(LocalDateTime uploadedAt) {
        this.uploadedAt = uploadedAt;
        return this;
    }

    public DocumentBuilder withContent(String content) {
        this.content = content;
        this.wordCount = content.split("\\s+").length;
        return this;
    }

    public DocumentBuilder withUser(User user) {
        this.user = user;
        return this;
    }

    public Document build() {
        Document document = new Document();
        document.setId(id);
        document.setName(name);
        document.setWordCount(wordCount);
        document.setUploadedAt(uploadedAt);
        document.setContent(content);
        document.setUser(user);
        document.setCreatedAt(createdAt);
        document.setUpdatedAt(updatedAt);
        return document;
    }
}