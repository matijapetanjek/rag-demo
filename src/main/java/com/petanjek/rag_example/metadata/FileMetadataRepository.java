package com.petanjek.rag_example.metadata;

import org.springframework.data.repository.ListCrudRepository;
import org.springframework.data.repository.PagingAndSortingRepository;

public interface FileMetadataRepository
		extends ListCrudRepository<FileMetadata, Long>, PagingAndSortingRepository<FileMetadata, Long> {
}