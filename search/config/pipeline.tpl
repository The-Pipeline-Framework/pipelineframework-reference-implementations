module org.pipelineframework.search
app "Search Pipeline" via rest on compute

bind CanonicalCrawlSourceService = java org.pipelineframework.search.crawl_source.service.CanonicalCrawlSourceService
bind CanonicalParseDocumentService = java org.pipelineframework.search.parse_document.service.CanonicalParseDocumentService
bind CanonicalTokenizeContentService = java org.pipelineframework.search.tokenize_content.service.CanonicalTokenizeContentService
bind CanonicalEmbedContentService = java org.pipelineframework.search.embed_content.service.CanonicalEmbedContentService
bind CanonicalBuildSearchIndexDocumentService = java org.pipelineframework.search.index_document.service.CanonicalBuildSearchIndexDocumentService
bind CanonicalSearchIndexDocumentCommandIdGenerator = java org.pipelineframework.search.common.command.CanonicalSearchIndexDocumentCommandIdGenerator
bind CanonicalSummarizeIndexWritesService = java org.pipelineframework.search.index_document.service.CanonicalSummarizeIndexWritesService

plugin persistence          = org.pipelineframework.search.persistence.SearchPersistenceService
plugin cache                = org.pipelineframework.plugin.cache.CacheService
plugin cache-invalidate-all = org.pipelineframework.plugin.cache.CacheInvalidationAllService
plugin cache-invalidate     = org.pipelineframework.plugin.cache.CacheInvalidationService

java org.pipelineframework.search.common.canonical
  record FetchHeader
    name: string
    value: string

  record CrawlRequest
    docId: uuid
    sourceUrl: string
    fetchMethod: string
    accept: string
    acceptLanguage: string
    authScope?: string
    fetchHeaders: list<FetchHeader>

  record RawDocument
    docId: uuid
    sourceUrl: string
    fetchOptions: string
    rawContent: string
    rawContentHash: string
    fetchedAt: timestamp

  record ParsedDocument
    docId: uuid
    title: string
    content: string
    contentHash: string
    rawContentHash: string
    extractedAt: timestamp

  record TokenBatch
    docId: uuid
    batchIndex: int32
    tokenCount: int32
    tokens: string
    tokensHash: string
    contentHash: string
    tokenizedAt: timestamp

  record EmbeddedChunk
    docId: uuid
    batchIndex: int32
    tokenCount: int32
    tokens: string
    tokensHash: string
    contentHash: string
    vectorHash: string
    vectorVersion: string
    embeddedAt: timestamp

  record SearchIndexDocument
    docId: uuid
    externalId: string
    batchIndex: int32
    tokenCount: int32
    tokens: string
    tokensHash: string
    contentHash: string
    vectorHash: string
    vectorVersion: string
    indexName: string
    preparedAt: timestamp

  record SearchIndexWriteResult
    docId: uuid
    externalId: string
    commandId: string
    indexName: string
    resultStatus: string
    createdOrUpdated: bool
    recordedDuplicate: bool
    batchIndex: int32
    tokenCount: int32
    tokens: string
    tokensHash: string
    vectorHash: string
    vectorVersion: string
    indexedAt: timestamp

  record IndexAck
    docId: uuid
    indexVersion: string
    tokensHash: string
    tokenBatchCount: int32
    uniqueTokenCount: int32
    topToken: string
    indexedAt: timestamp
    success: bool

pipeline of IndexAck: main
  crawl CrawlRequest using CanonicalCrawlSourceService and persistence and cache and cache-invalidate-all as "Crawl Source"
  parse RawDocument using CanonicalParseDocumentService and persistence and cache and cache-invalidate as "Parse Document"
  tokenize ParsedDocument using CanonicalTokenizeContentService and persistence and cache as "Tokenize Content"
  embed TokenBatch* using CanonicalEmbedContentService and persistence and cache as "Embed Content"
  build EmbeddedChunk* using CanonicalBuildSearchIndexDocumentService and persistence and cache as "Build Search Index Document"
  command SearchIndexDocument* using opensearch-index-document-v3 (
    id = CanonicalSearchIndexDocumentCommandIdGenerator,
    duplicates = return_recorded
  ) and persistence and cache as "Write Search Index Document"
  summarize SearchIndexWriteResult* using CanonicalSummarizeIndexWritesService and persistence and cache as "Summarize Index Writes"
