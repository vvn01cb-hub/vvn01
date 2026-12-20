# PDS 全系統架構確認與原始資料追溯 V1.0.1

- 文件 ID：PDS-ARCH-SOURCE-TRACE-001
- 版本：1.0.1
- 建立日期：2026-12-20
- 狀態：SOURCE-TRACE BASELINE / 持續補正
- 主核對分支：work/pds-vvn01-parallel-remediation-2026-12-20
- VVN01 程式碼核對基準：36f8bed031f94f9032d2a54a25eded32bef3be92
- UDE 程式碼核對基準：18f0f641d219be850835be3cea3cc25fcdda7bd8
- 治理依據：[TECGC 權威全文 V1.0.1](../governance/TECGC_TERMINAL_ETHICS_CREATOR_GOVERNANCE_CHARTER_V1.0.md)
- PDS 模組來源：[PDS Universal-Plus 核心模組目錄 V1.0](PDS_UNIVERSAL_PLUS_CORE_MODULE_CATALOG_V1.0.md)

> 本文件只記錄已核對證據。未找到不等於使用者從未提出；架構文件存在不等於程式實作；Java 類別存在不等於獨立系統部署；CI 通過不等於外部系統或正式環境驗收。

## 1. 分支與版本基線

| 項目 | 分支／版本 | HEAD／基線 | 狀態 |
|---|---|---|---|
| VVN01 原始分支 | recovery/v4.5-evidence-first | 2ba9f4b29038d030901d3b821caa9a568f501033 | 保留，未合併 |
| VVN01 修正分支 | work/pds-vvn01-parallel-remediation-2026-12-20 | 36f8bed031f94f9032d2a54a25eded32bef3be92 | 隔離修正分支；後續文件提交另有新 HEAD |
| UDE 原始分支 | ude/core-domain-v1.0 | 6afc0c2d6ab2b7e00f5e93c70ff28e3fc618febe | 保留，未合併 |
| UDE 修正分支 | work/pds-ude-parallel-remediation-2026-12-20 | 18f0f641d219be850835be3cea3cc25fcdda7bd8 | 隔離修正分支 |
| GitHub 預設分支 | main | e3fee62040b73c32a0072358c569922f9af5acef | 保留歷史架構文件來源 |

VVN01 與 UDE 目前仍在同一 GitHub repository 的不同分支；分支隔離不是 repository、帳號、資料庫、憑證或執行環境的完全隔離。

## 2. 全系統責任架構

```text
人類倫理／基本人權／適用法律（不可逾越）
                  │
       TECGC 創造者治理憲章
                  │
       PDS 治理、登錄、整合協調
                  │
     ┌────────────┼────────────────┐
     │            │                │
   NIRA         UDE              獨立治理／安全／維運
意圖與任務分解  契約、驗證、交換     Guardian / Sentinel
能力匹配        受控交接             DESTROYER / Maintenance
     │            │                Recovery / Monitoring
     │            │                Incident Response / QA
     └────── VVN01 反詐分析系統 ────┘
                 │
 Input / InputCenter / JudgmentPipeline
                 │
  五證、三鏡、DNA、事實、反證、未知、
  信心、金流、攻擊鏈、類型、來源查核等
                 │
     RiskEngine（獨立系統邊界）
                 │
     RoutingEngine（獨立系統邊界）
                 │
      JudgeEngine → ResultGenerator
                 │
          CaseRepository

旁接獨立資料域：UKRD
旁接研究域：腳本藝術學院
旁接專項域：CIDS / CIAPS / SLS
旁接學習品質：Learning / Simulation / Evaluation / QA
```

標準資料治理方向明確為 **PDS → UDE → VVN01**：PDS 負責發現／解析／指紋／正規化／來源追溯；UDE 負責契約、來源、完整性、授權與受控交接；VVN01 只依自身專業政策處理經核准的輸入。NIRA 可協調，不得授權高風險操作或繞過 UDE／人工核准。

此圖是責任與資料流架構，不代表所有連線已在執行環境建立。

## 3. PDS：已確認的 Universal-Plus 核心模組

PDS 1.0 是 Universal-Plus，來源範圍 Files／Database／API／Code／Cloud，採 Java 17+、Spring Boot、Gradle、PostgreSQL 目標、Modular Monolith、Adapter + Domain Pack、唯讀來源盤點。16 個模組為 Core、Discovery、Connectors、Ingestion、Parser、Fingerprint、Normalizer、Classifier、Relationship、Conflict、Version、Provenance、Integration、Security、Reporting、Anti-Scam Domain Pack。

完整 package 與責任：[PDS Universal-Plus Core Module Catalog V1.0](PDS_UNIVERSAL_PLUS_CORE_MODULE_CATALOG_V1.0.md)。本分支未找到 PDS Java module source tree，故狀態為架構已確認、實作未驗證。

## 4. VVN01：18 引擎與輸出模組分類

以下 15 個內部分析／判斷引擎，以及 ResultGenerator 輸出模組，均列入 VVN01 架構登錄表並在核對分支 Java 原始碼樹找到相應類別。RiskEngine、RoutingEngine 為獨立系統級邊界；IntegrationIntegrityEngine 為 VVN01-local integration engine/adapter。歷史 18 引擎計數 = 15 internal + Risk + Routing + IntegrationIntegrity；ResultGenerator 不計入引擎數。

| # | 引擎／模組 | 原始碼位置 | 測試證據 | 判定 |
|---:|---|---|---|---|
| 1 | FiveEvidenceEngine | src/main/java/com/scamtruth/evidence/FiveEvidenceEngine.java | JudgmentPipelineTests 間接涵蓋；缺獨立專項測試 | 程式碼存在 |
| 2 | ThreeLensEngine | src/main/java/com/scamtruth/lens/ThreeLensEngine.java | JudgmentPipelineTests／RiskEngineTests 涵蓋部分路徑 | 程式碼存在 |
| 3 | ScamDnaEngine | src/main/java/com/scamtruth/dna/ScamDnaEngine.java | JudgmentPipelineTests／RiskEngineTests 涵蓋部分路徑 | 程式碼存在 |
| 4 | FactExtractionEngine | src/main/java/com/scamtruth/fact/FactExtractionEngine.java | FactExtractionEngineTests | 程式碼與專項測試存在 |
| 5 | CounterEvidenceEngine | src/main/java/com/scamtruth/evidence/CounterEvidenceEngine.java | Pipeline 涵蓋；V-24 三項驗收測試目前 Disabled | 程式碼存在；驗收未完成 |
| 6 | UnknownEngine | src/main/java/com/scamtruth/unknown/UnknownEngine.java | Pipeline 涵蓋；V-24 三項驗收測試目前 Disabled | 程式碼存在；驗收未完成 |
| 7 | ConfidenceEngine | src/main/java/com/scamtruth/confidence/ConfidenceEngine.java | ConfidenceEngineTests：4 項，其中 1 項 Disabled | 程式碼與測試存在 |
| 8 | JudgeEngine | src/main/java/com/scamtruth/judge/JudgeEngine.java | JudgmentPipelineTests | 程式碼存在 |
| 9 | ResultGenerator | src/main/java/com/scamtruth/result/ResultGenerator.java | JudgmentPipelineTests | 程式碼存在 |
| 10 | AttackChainEngine | src/main/java/com/scamtruth/attackchain/AttackChainEngine.java | JudgmentPipelineTests | 程式碼存在 |
| 11 | MoneyFlowEngine | src/main/java/com/scamtruth/moneyflow/MoneyFlowEngine.java | JudgmentPipelineTests | 程式碼存在 |
| 12 | ScamTypeEngine | src/main/java/com/scamtruth/scamtype/ScamTypeEngine.java | JudgmentPipelineTests | 程式碼存在 |
| 13 | KeywordEngine | src/main/java/com/scamtruth/keyword/KeywordEngine.java | KeywordEngineTests | 程式碼與專項測試存在 |
| 14 | ReferenceCheckEngine | src/main/java/com/scamtruth/reference/ReferenceCheckEngine.java | JudgmentPipelineTests | 程式碼存在 |
| 15 | VerificationActionEngine | src/main/java/com/scamtruth/verification/VerificationActionEngine.java | JudgmentPipelineTests；缺獨立專項測試 | 程式碼存在 |
| 16 | CoreOptimizationEngine | src/main/java/com/scamtruth/core/CoreOptimizationEngine.java | JudgmentPipelineTests | 已找到 @Service 並由 pipeline 使用 |

### 4.1 VVN01 獨立系統級邊界（目前仍有同 repository Java 實作）

| 引擎 | 原始碼 | 專項測試 | 架構狀態 |
|---|---|---|---|
| RiskEngine | src/main/java/com/scamtruth/risk/RiskEngine.java | RiskEngineTests（3 項） | 已核准獨立系統邊界；尚未獨立 repository／服務部署 |
| RoutingEngine | src/main/java/com/scamtruth/routing/RoutingEngine.java | RoutingEngineTests（4 項） | 已核准獨立系統邊界；尚未獨立 repository／服務部署 |

### 4.2 VVN01 其他可見程式模組

- 輸入與控制：ScamInputController、InputCenter、JudgmentPipeline、TerminalController、TerminalIngressService。
- 證據與案件：EvidenceCollector、EvidenceItem、EvidenceMatrix、CaseRepository、JdbcCaseRepository。
- 整合與追蹤：IntegrationIntegrityEngine、IntegrationLedgerService、JdbcIntegrationEventRepository、DecisionTrace、AuditRepository、JdbcAuditRepository。
- 安全：ApiSecurityConfig、RateLimitFilter、SecurityHeadersFilter、SafetyGateway。
- Cargo AI：CargoAiGateway、CargoLearningPolicy、NoopCargoAiGateway。這些是 gateway／policy 元件，不等於已完成外部 AI 服務整合。

## 5. UDE：獨立交換核心與 JSON adapter

UDE 在獨立 remediation branch 中已有 Java 17 core 與 JSON adapter 原始碼、契約文件及測試。已追溯的 14 個 ports：

1. AuthorizationPolicyPort
2. ContractRegistry
3. CanonicalizationPort
4. PayloadBytesResolverPort
5. PayloadIntegrityVerificationPort
6. ProvenanceAssessmentPort
7. ProvenanceMetadataResolverPort
8. SchemaValidationPort
9. ExchangeAuditPort
10. AuditCheckpointStore
11. AuditCheckpointSignatureVerifier
12. HandoffGateway
13. HandoffIdempotencyStore
14. QuarantineRepository

已找到部分核心實作／adapter，例如 DenyAllAuthorizationPolicyAdapter、RFC8785 canonicalization adapter、JSON Schema validator、結構性 provenance assessment、payload digest verifier、handoff 狀態與冪等協調服務。

尚未找到 production-grade 的持久化 audit/checkpoint、checkpoint signing verifier、durable idempotency store、authenticated transport gateway、durable quarantine repository 等完整 adapter。介面與 service orchestration 不等於 production adapter。

主要來源：
- ude-core/docs/UDE_PORT_IMPLEMENTATION_STATUS_MATRIX_V1.0.md
- ude-core/docs/UDE_P0_DURABLE_ADAPTER_DELIVERY_PLAN_V1.1.md
- ude-core/docs/UDE_PRODUCTION_ADAPTER_IMPLEMENTATION_CONTRACTS_V1.0.md
- ude-core/src/main/java/com/vvn01/ude/port/
- ude-adapter-json/src/main/java/com/vvn01/ude/adapter/json/

## 6. 已列入 PDS 架構登錄、但本次分支未證實獨立實作／部署的系統

下列項目是架構登錄與需求範圍，不得因為本次找不到獨立服務原始碼就刪除需求。除非另有指定來源證據，狀態統一記為「架構已登錄；本次分支未找到可證實的獨立執行實作；部署與 runtime 未驗證」。

### 6.1 核心獨立責任域
- PDS Governance & Orchestration
- Guardian Engine
- Lifecycle Engine（LCE）
- Identity & Approval（I&A）
- Key Management & Secure Vault（KMS/KV）
- Language & Context Engine（LCExt）
- Provenance & Source Verification（PSV）
- Audit & Compliance（A&C）
- Quarantine Vault（QV）
- UKRD — Universal Knowledge & Reference Database

### 6.2 安全、維修、復原與營運
- DESTROYER／破壞者引擎
- Maintenance Engine／維修引擎
- Recovery Engine
- System Health／Monitoring
- Incident Response
- Sentinel
- Guardian Hound
- PIA
- EIPD
- CIDS
- EIN
- BIMS
- ANPAE／EPDE
- Independent QA

### 6.3 監督、教育、研究與法務
- NOD
- IRRS
- SOE
- SEB
- Instructor AI／教官系統
- SLO／系統法務官
- IADG
- SADO／human decision owner
- Human Ethics Governance
- TECGC governance components：GovernanceConstitution、FounderIntentRegistry、ImmutablePolicyRegistry、ConstitutionalVersionRegistry、IntegrityVerification、SignatureVerification、AntiTampering、RecoveryProtection、PolicyEnforcement、AuthorityBoundaryGuard、CrossPlatformGovernanceGuard、ImmutableAuditLedger、GovernanceChangeHistory。

### 6.4 學院與專項領域
- 腳本藝術學院：正式名稱及獨立系統身分已確認；歷史命名 SIES → 腳本情報部 → 腳本藝術學院。已確認職責：新聞／文獻／案例研究、詐騙心理、原創邏輯腳本、情境分析、模擬驗證、知識典藏。詳細部門、來源文件及服務介面仍須追溯。
- CIAPS：兒童安全與私密影像濫用防護專項域；高度限制資料處理。
- SLS：高齡生活與長照支援專項域。
- CIDS、CIAPS、SLS 均為 PDS 下獨立領域，不是 VVN01 內部模組。

名稱更正：「情報藝術學院」是先前誤植，不是已確認的使用者需求，不得再作為獨立核准系統，也不得與腳本藝術學院互相改名或合併。

### 6.5 學習、模擬、品質與效能
- AdaptiveLearningEngine
- SimulationEngine / SimulationOrchestrator
- EvaluationEngine
- FeedbackEngine
- KnowledgeManagementEngine
- RuleVersionEngine
- ModelRegistry
- RegressionEngine
- ScenarioLibrary
- AuditEngine
- ExplainabilityEngine
- LearningGovernanceEngine
- AIMG
- SRTD
- BCDR
- DLG
- ZTIA
- IAG
- ADR
- SRA
- EAE
- EUVL
- POE — Performance & Optimization Engine：已核准為獨立系統級效能領域；與 VVN01 內部 CoreOptimizationEngine 不同。POE 實作未找到，未測試、未部署。

## 7. NIRA 與歷史架構文件的跨分支追溯

在 GitHub 預設 main 分支基線 e3fee62040b73c32a0072358c569922f9af5acef 已找到下列架構文件；它們不是本次 VVN01 remediation 分支的同一份文件，不得假裝已經合併：

- docs/architecture/NIRA_ENGINE_CONTRACTS_V1.0.md
- docs/architecture/NIRA_JAVA_IMPLEMENTATION_BLUEPRINT_V1.0.md
- docs/architecture/PDS_UNIVERSAL_ENGINE_MASTER_REGISTRY_V1.0.md
- docs/architecture/UDE_CORE_DOMAIN_MODEL_SPECIFICATION_V1.0.md
- docs/architecture/UDE_INDEPENDENT_EXCHANGE_CONTRACT_BLUEPRINT_V1.0.md
- docs/architecture/UDE_JAVA17_MODULE_AND_TEST_BLUEPRINT_V1.0.md
- docs/integration/THREE_PROJECT_INVENTORY_AND_PLAN_V1.0.md

這些文件是重要的歷史／跨分支來源。後續要逐段差異比對、版本追溯與適用性標註，不直接覆蓋原始文件或把它們視為已在 remediation branch 整合。

## 8. VVN01 測試現況與 CI 證據

本次檢查到 14 個測試檔案，合計 39 個 @Test 標記，其中 4 個標記為 @Disabled，因此不能把 39 全部報成已執行通過。

- 3 個 Disabled：V-24 官方來源文字聲稱不得清除來源未知／不得視為獨立反證；等待可信來源驗證契約與核准政策。
- 1 個 Disabled：V-26 未驗證證據不得直接影響信心計算；等待政策核准。
- 已啟用測試涵蓋 pipeline、輸入、事實擷取、關鍵字、風險、路由、信心、整合 ledger、安全設定、rate limit、terminal ingress、benchmark 與 Spring context。

VVN01 CI：
- Commit：36f8bed031f94f9032d2a54a25eded32bef3be92
- Workflow run：[VVN01 CI #92 / 50611103049](https://github.com/vvn01cb-hub/vvn01/actions/runs/50611103049)
- 結果：completed / success
- 已完成步驟：Maven tests、Gradle tests、BootJar、Docker build。
- 範圍限制：只證明該 commit 的 CI workflow 成功，不證明外部服務、跨系統 handoff、加密 runtime、正式部署或使用者端到端驗收。

## 9. UDE 測試與 CI 證據

UDE remediation branch：
- Commit：18f0f641d219be850835be3cea3cc25fcdda7bd8
- Workflow run：[UDE CI #206 / 50609790592](https://github.com/vvn01cb-hub/vvn01/actions/runs/50609790592)
- 結果：completed / success
- 已完成步驟：Java 17 core test/install、JSON adapter tests。
- 範圍限制：不證明 durable production adapters、資料庫持久化、跨程序併發、真實傳輸、簽章金鑰生命週期或 production handoff 已完成。

## 10. 架構缺口與測試補正優先序

### P0 — 決策安全與身份／授權
1. V-24：官方網站／App 字串可能壓掉來源未知，反證充分性可能被自述內容影響。
2. V-26：ConfidenceEngine 尚未把 EvidenceItem 的 status/sourceType/independentlyVerified 納入計算資格。
3. RoutingEngine 只依 risk level 路由；低風險搭配低信心／高未知仍可能 AUTO。修改政策前必須先取得明確核准。
4. CaseRepository、JdbcCaseRepository、IntegrationLedger 查詢以 caseId 為主，尚未證實 user/tenant ownership 與 object-level authorization。
5. Terminal ingress 的 claimed channel 與可信 terminal identity 綁定未完成。
6. Creator 身分、憲章簽核金鑰、金鑰託管與高權限變更的密碼學核准尚未證實實作。

### P0 — UDE 耐久性與交換
7. Durable audit/checkpoint/signature verifier 尚缺 production adapter。
8. Durable idempotency store、真實 HandoffGateway transport/receipt 尚缺。
9. QuarantineRepository durable custody／retention／legal hold 尚缺。
10. Timeout／unknown outcome reconciliation、duplicate/concurrent/restart/replay 等 integration tests 尚待完成。

### P1 — 系統安全與營運
11. TLS、DB／backup encryption、KMS/HSM、憑證輪替、秘密管理、queue security、log protection 的部署證據未建立。
12. 多節點 rate limit、proxy trust、Compose production profile、交易一致性及備份還原演練待驗收。
13. Guardian、DESTROYER、Maintenance、Recovery、Monitoring、Incident Response、Independent QA 的獨立性與互相制衡測試待建立。

### P1/P2 — 外部與跨平台
14. PDS/VVN01/UDE/UKRD 真正端到端交換尚未驗收。
15. 外部來源查證、UKRD schema／connectors／refresh worker 尚未實作驗收。
16. macOS、Windows、Linux、Android、iOS、Cloud 的跨平台安全與相容性矩陣尚未執行。
17. 腳本藝術學院逐部門／逐服務來源追溯與文件包待完成。

## 11. 歷史原始封存檔追溯

Library archive inventory 已找到 39 筆 VVN01 歷史 ZIP，完整檔名、size、SHA-256、entry count 與 testzip 狀態見 [VVN01 歷史原始封存檔與來源追溯登錄 V1.0](../source-trace/VVN01_ARCHIVE_PROVENANCE_REGISTER_V1.0.md)。TEXT_SOURCE_EXPORT.md 有 2,255 個來源檔案區段，覆蓋 39 個 archive 名稱；它是抽取文字，不是原始 ZIP。V4.5 benchmark archive 的 57 main Java／8 test Java 與 GitHub 原始分支的 58 main Java／10 test Java 不一致，須待 raw ZIP 做逐檔 SHA-256 reconciliation。

## 12. 文件與維修交付規則

每個系統／引擎逐一建立文件包，至少包括：
- 系統總覽、唯一 ID、所有權與權限邊界；
- 引擎分類、架構分布、依賴圖、輸入輸出；
- 每個服務的介面、資料格式、身份授權、錯誤、重試、稽核與安全要求；
- 使用者操作說明、常見錯誤、安全停止與人工求助路徑；
- 維修手冊、診斷證據、修復步驟、回復方案、獨立驗收；
- API／事件／資料契約；
- 單元、整合、安全、外部系統與跨平台測試；
- 來源路徑、分支、commit、CI run、人工核對者、文件版本與修訂紀錄。

維修恢復順序固定為：
定位 → 最小隔離 → 保全資料／稽核 → 核准修復 → 測試 → 獨立驗收 → 恢復 → 任務狀態核對 → 關閉工單。

任何尚未由來源驗證的操作命令、資料庫變更、金鑰操作、服務端點或部署步驟，必須標記 NOT_VERIFIED / NOT_APPROVED_FOR_EXECUTION。

## 13. 修訂紀錄

| 版本 | 日期 | 修訂內容 | 證據 |
|---|---|---|---|
| 1.0.0 | 2026-12-20 | 初始建立全系統架構確認、分支基線、PDS 16 核心模組、VVN01 18 具名引擎、UDE 14 ports、獨立系統需求清單、測試與 CI 證據及缺口優先序 | GitHub tree、架構登錄表、程式碼、測試檔及 workflow run |\n| 1.0.1 | 2026-12-20 | 加入 Library archive provenance、PDS→UDE→VVN01 資料流、來源差異與回收缺口；修正 18 引擎計數與章節 | GitHub、Library archive_inventory、TEXT_SOURCE_EXPORT |
