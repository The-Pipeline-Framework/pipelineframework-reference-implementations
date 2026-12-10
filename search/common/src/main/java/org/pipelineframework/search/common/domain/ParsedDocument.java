package org.pipelineframework.search.common.domain;

import java.io.Serializable;
import java.time.Instant;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@NoArgsConstructor
public class ParsedDocument extends BaseEntity implements Serializable {

  public String title;
  public String content;
  public String contentHash;
  public String rawContentHash;
  public Instant extractedAt;
}
