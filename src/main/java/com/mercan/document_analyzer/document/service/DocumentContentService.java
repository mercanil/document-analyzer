package com.mercan.document_analyzer.document.service;


import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class DocumentContentService {

    public String getDocumentContent(Long documentId) {
        log.debug("Retrieving content for document {}", documentId);
        return "This is presumed to be implemented";
    }
}
