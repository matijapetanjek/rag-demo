package com._anjek.rag_example.metadata;

import org.springframework.data.repository.ListCrudRepository;
import org.springframework.data.repository.PagingAndSortingRepository;

public interface FileMetadataRepository
		extends ListCrudRepository<FileMetadata, Long>, PagingAndSortingRepository<FileMetadata, Long> {
}
