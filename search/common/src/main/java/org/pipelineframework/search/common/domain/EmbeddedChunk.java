package org.pipelineframework.search.common.domain;

import java.io.Serializable;
import java.time.Instant;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@NoArgsConstructor
public class EmbeddedChunk extends BaseEntity implements Serializable {

  public Integer batchIndex;
  public Integer tokenCount;
  public String tokens;
  public String tokensHash;
  public String contentHash;
  public String vectorHash;
  public String vectorVersion;
  public Instant embeddedAt;

  protected void validateRequiredFields() {
    if (docId == null) {
      throw new IllegalStateException("docId is required");
    }
    if (batchIndex == null) {
      throw new IllegalStateException("batchIndex is required");
    }
    if (batchIndex < 0) {
      throw new IllegalStateException("batchIndex must be >= 0");
    }
    if (tokenCount == null) {
      throw new IllegalStateException("tokenCount is required");
    }
    if (tokenCount <= 0) {
      throw new IllegalStateException("tokenCount must be > 0");
    }
    if (vectorHash == null || vectorHash.isBlank()) {
      throw new IllegalStateException("vectorHash is required");
    }
  }
}
