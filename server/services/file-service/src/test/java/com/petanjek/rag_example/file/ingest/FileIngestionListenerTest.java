package com.petanjek.rag_example.file.ingest;

import com.petanjek.rag_example.file.metadata.FileMetadataService;
import com.petanjek.rag_example.file.metadata.VectorizationStatus;
import com.petanjek.rag_example.file.vectore.store.VectoreStoreService;
import com.petanjek.rag_example.rabbitmq.consumer.RabbitMQConsumer;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

class FileIngestionListenerTest {

	private static final String PATH = "/tmp/uuid__notes.pdf";

	private final VectoreStoreService vectoreStoreService = mock(VectoreStoreService.class);
	private final FileMetadataService fileMetadataService = mock(FileMetadataService.class);
	private final FileIngestionListener listener =
			new FileIngestionListener(mock(RabbitMQConsumer.class), vectoreStoreService, fileMetadataService);

	@Test
	void clearsOldChunksThenLoadsAndMarksSuccess() {
		listener.process(PATH);

		InOrder inOrder = inOrder(vectoreStoreService, fileMetadataService);
		inOrder.verify(vectoreStoreService).deleteDocument("uuid__notes.pdf");
		inOrder.verify(vectoreStoreService).loadDocument(Path.of(PATH));
		inOrder.verify(fileMetadataService).updateVectorizationStatus(PATH, VectorizationStatus.SUCCESS);
	}

	@Test
	void leavesStatusUntouchedWhenLoadFailsSoConsumerCanRetry() {
		doThrow(new RuntimeException("embedding down")).when(vectoreStoreService).loadDocument(any());

		assertThrows(RuntimeException.class, () -> listener.process(PATH));

		verify(fileMetadataService, never()).updateVectorizationStatus(any(), any());
	}

	@Test
	void marksFailedWhenRetriesExhausted() {
		listener.markFailed(PATH);

		verify(fileMetadataService).updateVectorizationStatus(PATH, VectorizationStatus.FAILED);
	}
}
