package com._anjek.rag_example.service;

import com._anjek.rag_example.storage.StoredFile;
import org.springframework.ai.document.DocumentReader;
import org.springframework.ai.reader.pdf.PagePdfDocumentReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.core.io.FileSystemResource;
import org.springframework.stereotype.Service;

import java.util.Set;

/**
 * @author Matija Petanjek
 */
@Service
public class DocumentIndexerService {

    private final VectorStore vectorStore;
    private final TokenTextSplitter tokenTextSplitter;

    public DocumentIndexerService(VectorStore vectorStore) {
        this.vectorStore = vectorStore;
        tokenTextSplitter = new TokenTextSplitter();
    }

    public void loadDocuments(Set<StoredFile> storedFiles) {
        for (StoredFile storedFile : storedFiles) {

            FileSystemResource resource = new FileSystemResource(storedFile.path());

            DocumentReader documentReader = new PagePdfDocumentReader(resource);

            vectorStore.accept(tokenTextSplitter.apply(documentReader.get()));
        }
    }
}