# VVN01 引擎服務細項目錄 V1.0

- 文件 ID：VVN01-ENGINE-SERVICE-CATALOG-001
- 狀態：SOURCE-TRACED / PER-ENGINE ACCEPTANCE INCOMPLETE
- 程式碼核對基準：36f8bed031f94f9032d2a54a25eded32bef3be92
- 系統操作手冊：[VVN01 System User & Maintenance Manual](VVN01_SYSTEM_USER_AND_MAINTENANCE_MANUAL_V1.0.md)
- 全系統索引：[PDS System & Engine Documentation Index](../index/PDS_SYSTEM_ENGINE_DOCUMENTATION_INDEX_V1.0.md)

> 本目錄列出原始碼可見的公開入口及模組責任。未在此列出的內部私有方法不代表不存在。輸入輸出以該基準 commit 的 Java 型別為準；本文件不將模組包裝成獨立 HTTP service。

## 1. 15 個內部分析引擎與 ResultGenerator 服務目錄

| 引擎 | 主要公開入口 | 主要輸入 | 輸出／結果 | 來源檔案 | 測試狀態 |
|---|---|---|---|---|---|
| FiveEvidenceEngine | analyze(text)、analyze(text, core)、analyze(text, core, facts) | 文字、CoreOptimizationResult、FactExtractionResult | FiveEvidence | evidence/FiveEvidenceEngine.java | Pipeline 間接涵蓋；需獨立專項測試 |
| ThreeLensEngine | analyze(text) | 文字 | ThreeLensResult：logic、psychology、manipulation | lens/ThreeLensEngine.java | Pipeline／Risk 測試部分涵蓋 |
| ScamDnaEngine | analyze(text) | 文字 | ScamDnaResult | dna/ScamDnaEngine.java | Pipeline／Risk 測試部分涵蓋 |
| FactExtractionEngine | extract(text) | 文字 | FactExtractionResult、ExtractedFact（sentence、speaker、target、action 等） | fact/FactExtractionEngine.java | FactExtractionEngineTests 存在 |
| CounterEvidenceEngine | analyze(text) | 文字 | CounterEvidenceResult：findings、insufficientIndependentCounterEvidence | evidence/CounterEvidenceEngine.java | Pipeline 涵蓋；V-24 3 項 acceptance tests Disabled |
| UnknownEngine | analyze(text)、analyze(text, core) | 文字、可選 CoreOptimizationResult | UnknownResult：unknowns、evidenceCoverageScore | unknown/UnknownEngine.java | Pipeline 涵蓋；V-24 3 項 acceptance tests Disabled |
| ConfidenceEngine | calculate(risk, evidence)、calculate(risk, evidence, unknowns, counter) | RiskResult、FiveEvidence、可選 UnknownResult／CounterEvidenceResult | ConfidenceResult：score、level | confidence/ConfidenceEngine.java | 4 項測試，1 項 Disabled |
| JudgeEngine | judge(matrix)、judge(matrix, unknowns, counter)、judge(matrix, unknowns, counter, core) | EvidenceMatrix、未知／反證／核心結果 | JudgeDecision | judge/JudgeEngine.java | Pipeline tests；需獨立 authority boundary tests |
| ResultGenerator | generate(input, keywordMatches, ...) | CanonicalInput、關鍵字與分析結果 | AnalysisResult | result/ResultGenerator.java | Pipeline tests |
| AttackChainEngine | analyze(dna) | ScamDnaResult | AttackChainResult：stages、chained、strongChain | attackchain/AttackChainEngine.java | Pipeline tests；需獨立邊界測試 |
| MoneyFlowEngine | analyze(text) | 文字 | MoneyFlowResult：stages、moneyInvolved、escalationPattern | moneyflow/MoneyFlowEngine.java | Pipeline tests；需交易證據分離測試 |
| ScamTypeEngine | classify(text) | 文字 | ScamTypeResult：types、multiScam | scamtype/ScamTypeEngine.java | Pipeline tests；需分類混淆測試 |
| KeywordEngine | match(text) | 文字 | List<KeywordMatch> | keyword/KeywordEngine.java | KeywordEngineTests 存在 |
| ReferenceCheckEngine | check(collectedSignals) | CollectedSignals | ReferenceResult：findings、identifierCount | reference/ReferenceCheckEngine.java | Pipeline tests；需來源真實性負向測試 |
| VerificationActionEngine | plan(text, risk)、plan(text, risk, core) | 文字、風險字串、可選 CoreOptimizationResult | VerificationPlan：actions、official165Url、guidance165、gatewayStatus | verification/VerificationActionEngine.java | Pipeline tests；需外部提交隔離測試 |
| CoreOptimizationEngine | preflight(caseId,text)、optimize(caseId,text) | caseId、文字 | CoreGateResult、CoreOptimizationResult | core/CoreOptimizationEngine.java | Pipeline tests；已找到 @Service |

## 2. 獨立系統級引擎（程式碼仍在 VVN01 repository）

| 引擎 | 公開入口 | 輸入／輸出 | 來源 | 測試 |
|---|---|---|---|---|
| RiskEngine | calculate(lens,dna)、calculate(lens,dna,...) | ThreeLensResult、ScamDnaResult → RiskResult(score,level) | risk/RiskEngine.java | RiskEngineTests 3 項 |
| RoutingEngine | route(riskLevel) | risk level → AUTO / HUMAN_REVIEW / HUMAN_FIRST | routing/RoutingEngine.java | RoutingEngineTests 4 項 |

RiskEngine、RoutingEngine 的獨立系統地位已核准，但目前仍是同一 repository 內的 Java 類別。拆分服務／repository 前須完成穩定契約、資料／權限邊界、故障策略、獨立 CI 與整合驗收。

## 3. 主要 orchestration 與資料服務

IntegrationIntegrityEngine 是歷史 18 引擎清單中的整合完整性引擎；目前為 VVN01-local adapter/module，待精確對應 UDE/Audit 契約，不能當成獨立部署服務。來源：src/main/java/com/scamtruth/integration/IntegrationIntegrityEngine.java。

| 元件 | 職責 | 來源 |
|---|---|---|
| ScamInputController | /api/scam/analyze、案件讀取、事件讀取 | controller/ScamInputController.java |
| TerminalController | /api/terminals/{channel}/analyze | controller/TerminalController.java |
| InputCenter | 輸入完整性檢查、案件查找、pipeline、保存與 audit | input/InputCenter.java |
| JudgmentPipeline | 組合各分析模組並產生判斷輸入 | pipeline/JudgmentPipeline.java |
| CaseRepository / JdbcCaseRepository | 案件讀寫 | casefile/ |
| IntegrationLedgerService | 整合事件記錄及查詢 | integration/ |
| AuditRepository / JdbcAuditRepository | 案件 audit 記錄 | audit/ |
| SafetyGateway | 安全閘道責任 | safety/SafetyGateway.java |
| CargoAiGateway | 外部 AI gateway abstraction | cargo/ |

## 4. 引擎通用維修檢查

每個模組至少檢查：
- 輸入是否符合型別、大小、空值與語境限制；
- 未知、否定、引用、說話者、時間、矛盾與來源狀態；
- 輸出 schema 與 null／exception 行為；
- 是否只做自身專業責任，不跨權限作決策；
- provenance、trace、policy/version reference 是否保留；
- 相鄰模組 contract 是否相容；
- 單元、負向、邊界、故障注入、迴歸及獨立 QA。

## 5. 測試補正優先序

1. V-24：UnknownEngine／CounterEvidenceEngine 可信來源與反證充分性。
2. V-26：ConfidenceEngine 對 UNKNOWN／UNVERIFIED evidence eligibility。
3. Routing：risk-only contract 與 confidence/unknown 治理缺口；先核准政策，再補行為測試。
4. FiveEvidence：五類證據各自來源、狀態、反證及 provenance。
5. ThreeLens／ScamDNA：誤判、語境、非人格診斷邊界。
6. MoneyFlow：使用者陳述、交易紀錄、獨立驗證分離。
7. ReferenceCheck：來源自述不等於官方來源驗證。
8. VerificationAction：165 gateway 僅準備報告，不得自動提交。
9. Judge／Result：AI gateway 不得改變 JudgeDecision，輸出不得冒充法律判決。
10. Risk／Routing：邊界值、未知、低信心與 fail-closed 行為。

## 6. 修訂紀錄

| 版本 | 日期 | 內容 | 狀態 |
|---|---|---|---|
| 1.0.0 | 2026-12-20 | 依 18 個 Java 類別原始碼及測試檔建立服務入口、型別、測試狀態與補正優先序 | SOURCE-TRACED |

## 6. UAP 與 MoneyFlowEngine 使用者服務整合要求

UAP 一鍵掃描不直接取代 MoneyFlowEngine。它負責交易明細匯入、欄位確認、正規化、白話引導及結果呈現；MoneyFlowEngine 負責經核准擴充後的金流階段／模式線索分析。原始交易資料、使用者陳述、模型線索、官方查證與人工確認必須分層保存。

新增交易明細能力尚未在目前 MoneyFlowEngine 原始碼中證實，故不得把 UAP 規格寫成已實作功能。後續須先定義 TransactionRecord 契約、幣別／時區／退款／轉帳語義，再補獨立單元與整合測試。

參照：[UAP 架構與服務規格 V1.0](../architecture/PDS_USER_ASSISTANCE_PACK_SPEC_V1.0.md)。
