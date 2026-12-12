package org.pipelineframework.search.common.canonical;

import java.time.Instant;
import java.util.UUID;
import org.pipelineframework.persistence.annotation.SnapshotColumn;
import org.pipelineframework.persistence.annotation.SnapshotId;

/** Canonical Search value at the pipeline boundary. */
public record SearchIndexDocument(
    @SnapshotId UUID docId,
    @SnapshotId @SnapshotColumn(nullable = false) String externalId,
    @SnapshotColumn(nullable = false) Integer batchIndex,
    Integer tokenCount,
    String tokens,
    @SnapshotColumn(nullable = false) String tokensHash,
    String contentHash,
    @SnapshotColumn(nullable = false) String vectorHash,
    @SnapshotColumn(nullable = false) String vectorVersion,
    @SnapshotColumn(nullable = false) String indexName,
    Instant preparedAt
) {
  public static SearchIndexDocument fromEntity(org.pipelineframework.search.common.domain.SearchIndexDocument source) {
    return new SearchIndexDocument(
        source.docId,
        source.externalId,
        source.batchIndex,
        source.tokenCount,
        source.tokens,
        source.tokensHash,
        source.contentHash,
        source.vectorHash,
        source.vectorVersion,
        source.indexName,
        source.preparedAt);
  }

  public org.pipelineframework.search.common.domain.SearchIndexDocument toEntity() {
    org.pipelineframework.search.common.domain.SearchIndexDocument result = new org.pipelineframework.search.common.domain.SearchIndexDocument();
    result.docId = docId;
    result.externalId = externalId;
    result.batchIndex = batchIndex;
    result.tokenCount = tokenCount;
    result.tokens = tokens;
    result.tokensHash = tokensHash;
    result.contentHash = contentHash;
    result.vectorHash = vectorHash;
    result.vectorVersion = vectorVersion;
    result.indexName = indexName;
    result.preparedAt = preparedAt;
    return result;
  }
}
