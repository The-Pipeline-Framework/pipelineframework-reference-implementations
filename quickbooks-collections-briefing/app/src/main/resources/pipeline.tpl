module org.pipelineframework.examples.quickbooks
app "QuickBooks Collections Briefing" via local on compute

bind <mcp.client.QuickBooksAgedReceivablesRequest> = java org.pipelineframework.examples.quickbooks.domain.QuickBooksAgedReceivablesRequest
bind <tpf.connector.JsonPayload> = java org.pipelineframework.connector.JsonPayload
bind AgedReceivablesInterpreterService = java org.pipelineframework.examples.quickbooks.AgedReceivablesInterpreterService
bind CollectionPolicyService = java org.pipelineframework.examples.quickbooks.CollectionPolicyService
bind CollectionsBriefingService = java org.pipelineframework.examples.quickbooks.CollectionsBriefingService

// Defined by quickbooks.connection.reference in application.properties.
connector quickbooks = mcp.client@1 (
  connection = "quickbooks-sandbox"
)

java org.pipelineframework.examples.quickbooks.domain
  record CollectionAccount
    reportDate: string
    currency: string
    accountPresent: bool
    customerId: string
    customer: string
    current: decimal
    days1To30: decimal
    days31To60: decimal
    days61To90: decimal
    over90: decimal
    total: decimal

  record CollectionAction
    account: CollectionAccount
    overdue: decimal
    priority: string
    rationale: string
    recommendedAction: string

  record CollectionsBriefing
    reportDate: string
    currency: string
    totalOutstanding: decimal
    overdueOutstanding: decimal
    priorityAccounts: int64
    headline: string
    actions: list<CollectionAction>

pipeline of CollectionsBriefing: main
  query QuickBooksAgedReceivablesRequest using quickbooks/quickbooks.receivables.aged@1 as "Read aged receivables"
  extract JsonPayload using AgedReceivablesInterpreterService as "Extract receivables accounts"
  apply CollectionAccount* using CollectionPolicyService as "Apply collections policy"
  prepare CollectionAction* using CollectionsBriefingService as "Prepare collections briefing"
