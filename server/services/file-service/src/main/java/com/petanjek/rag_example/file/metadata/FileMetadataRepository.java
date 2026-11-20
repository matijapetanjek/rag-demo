package com.petanjek.rag_example.file.metadata;

import org.springframework.data.jdbc.repository.query.Modifying;
import org.springframework.data.jdbc.repository.query.Query;
import org.springframework.data.repository.ListCrudRepository;
import org.springframework.data.repository.PagingAndSortingRepository;
import org.springframework.data.repository.query.Param;

public interface FileMetadataRepository
		extends ListCrudRepository<FileMetadata, Long>, PagingAndSortingRepository<FileMetadata, Long> {

	@Modifying
	@Query("UPDATE file_metadata SET vectorization_status = :status WHERE absolute_path = :path")
	int updateVectorizationStatus(@Param("path") String absolutePath, @Param("status") String status);
}
