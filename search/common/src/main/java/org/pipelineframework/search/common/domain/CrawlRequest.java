package org.pipelineframework.search.common.domain;

import java.io.Serializable;
import java.util.Map;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


@Setter
@Getter
@NoArgsConstructor
public class CrawlRequest extends BaseEntity implements Serializable {

  public String sourceUrl;
  public String fetchMethod;
  public String accept;
  public String acceptLanguage;
  public String authScope;
  public transient Map<String, String> fetchHeaders;

}
