# PDS 全系統引擎分布圖 V1.0

- 文件 ID：PDS-ENGINE-DISTRIBUTION-MAP-001
- 版本：1.0.0
- 狀態：ARCHITECTURE-BASELINE / SOURCE-TRACE LINKED
- 主來源：[PDS Unified System & Engine Register V1.2](PDS_UNIFIED_SYSTEM_ENGINE_REGISTER_V1.2.md)
- PDS 核心：[PDS Universal-Plus Core Module Catalog V1.0](PDS_UNIVERSAL_PLUS_CORE_MODULE_CATALOG_V1.0.md)
- 程式追溯：[PDS Architecture Confirmation & Source Trace V1.0](PDS_ARCHITECTURE_CONFIRMATION_SOURCE_TRACE_V1.0.md)
- 治理依據：[TECGC V1.0.1](../governance/TECGC_TERMINAL_ETHICS_CREATOR_GOVERNANCE_CHARTER_V1.0.md)

## 1. 全系統分布圖

```mermaid
flowchart TB
  HUMAN["Human Ethics / Human Rights / Applicable Law"]
  CHARTER["TECGC Creator Governance Charter"]
  PDS["PDS Governance & Universal-Plus Core"]
  NIRA["NIRA Intent / Task / Capability Coordination"]
  UDE["UDE Contract / Provenance / Validation / Handoff"]
  VVN["VVN01 Anti-Scam Specialist Core"]
  UKRD["UKRD Reference Data Domain"]

  HUMAN --> CHARTER --> PDS
  PDS --> NIRA
  PDS -->|"Discover / preserve / trace"| UDE
  UDE -->|"Validated, scoped, authorized exchange"| VVN
  PDS --> UKRD

  subgraph PDSCORE["PDS Universal-Plus Core Modules"]
    P1["Core"]
    P2["Discovery"]
    P3["Connectors"]
    P4["Ingestion"]
    P5["Parser"]
    P6["Fingerprint / SHA-256"]
    P7["Normalizer"]
    P8["Classifier"]
    P9["Relationship"]
    P10["Conflict"]
    P11["Version"]
    P12["Provenance"]
    P13["Integration"]
    P14["Security"]
    P15["Reporting"]
    P16["Anti-Scam Domain Pack"]
  end
  PDS --> PDSCORE

  subgraph VVNENG["VVN01 18 Named Engines"]
    V1["FiveEvidenceEngine"]
    V2["ThreeLensEngine"]
    V3["ScamDnaEngine"]
    V4["FactExtractionEngine"]
    V5["CounterEvidenceEngine"]
    V6["UnknownEngine"]
    V7["ConfidenceEngine"]
    V8["JudgeEngine"]
    V9["AttackChainEngine"]
    V10["MoneyFlowEngine"]
    V11["ScamTypeEngine"]
    V12["KeywordEngine"]
    V13["ReferenceCheckEngine"]
    V14["VerificationActionEngine"]
    V15["CoreOptimizationEngine"]
    V16["RiskEngine - independent boundary"]
    V17["RoutingEngine - independent boundary"]
    V18["IntegrationIntegrityEngine - local integration engine"]
  end
  VVN --> VVNENG
  VVN --> OUT["ResultGenerator - output module, not counted in 18"]

  subgraph UDEPORTS["UDE 14 Ports"]
    U1["AuthorizationPolicyPort"]
    U2["ContractRegistry"]
    U3["CanonicalizationPort"]
    U4["PayloadBytesResolverPort"]
    U5["PayloadIntegrityVerificationPort"]
    U6["ProvenanceAssessmentPort"]
    U7["ProvenanceMetadataResolverPort"]
    U8["SchemaValidationPort"]
    U9["ExchangeAuditPort"]
    U10["AuditCheckpointStore"]
    U11["AuditCheckpointSignatureVerifier"]
    U12["HandoffGateway"]
    U13["HandoffIdempotencyStore"]
    U14["QuarantineRepository"]
  end
  UDE --> UDEPORTS

  subgraph INDEPENDENT["Independent Governance / Safety / Operations"]
    G1["Guardian"]
    G2["Lifecycle Engine"]
    G3["Identity & Approval"]
    G4["Key Management & Secure Vault"]
    G5["Language & Context"]
    G6["Provenance & Source Verification"]
    G7["Audit & Compliance"]
    G8["Quarantine Vault"]
    G9["DESTROYER"]
    G10["Maintenance"]
    G11["Recovery"]
    G12["Monitoring / System Health"]
    G13["Incident Response"]
    G14["Sentinel"]
    G15["Guardian Hound"]
    G16["PIA / EIPD / CIDS / EIN / BIMS / ANPAE / EPDE"]
    G17["Independent QA"]
  end
  PDS --> INDEPENDENT

  subgraph OVERSIGHT["Oversight / Education / Legal"]
    O1["NOD"]
    O2["IRRS"]
    O3["SOE"]
    O4["SEB"]
    O5["Instructor AI"]
    O6["SLO"]
    O7["IADG"]
    O8["SADO / Human Decision Owner"]
    O9["Human Ethics Governance"]
  end
  CHARTER --> OVERSIGHT

  subgraph SPECIAL["Independent Domain Packs / Research"]
    S1["Script Arts Academy"]
    S2["CIAPS"]
    S3["SLS"]
  end
  PDS --> SPECIAL

  subgraph LEARNING["Learning / Simulation / Quality / Performance"]
    L1["AdaptiveLearningEngine"]
    L2["SimulationEngine / Orchestrator"]
    L3["EvaluationEngine / RegressionEngine"]
    L4["FeedbackEngine"]
    L5["KnowledgeManagementEngine"]
    L6["RuleVersionEngine / ModelRegistry"]
    L7["AuditEngine / ExplainabilityEngine / LearningGovernanceEngine"]
    L8["POE Performance & Optimization Engine"]
  end
  PDS --> LEARNING
```

## 2. 計數與分類規則

### PDS Universal-Plus
16 個核心模組：Core、Discovery、Connectors、Ingestion、Parser、Fingerprint、Normalizer、Classifier、Relationship、Conflict、Version、Provenance、Integration、Security、Reporting、Anti-Scam Domain Pack。

### VVN01
歷史確認的 18 個具名引擎：
- 15 個內部專業／判斷引擎：FiveEvidence、ThreeLens、ScamDna、FactExtraction、CounterEvidence、Unknown、Confidence、Judge、AttackChain、MoneyFlow、ScamType、Keyword、ReferenceCheck、VerificationAction、CoreOptimization。
- 2 個獨立系統級邊界：RiskEngine、RoutingEngine。
- 1 個 VVN01-local 整合完整性引擎：IntegrationIntegrityEngine。
- ResultGenerator 是輸出模組，不計入 18 引擎。

### UDE
14 個 Ports 是交換核心的契約邊界，不等於 14 個 production adapters。多個 port 目前仍為 INTERFACE_ONLY。

### NIRA
10 項協調能力：IntentUnderstandingEngine、ContextAnalysisEngine、RequirementDecompositionEngine、EngineCapabilityRegistry、EngineMatchingEngine、CollaborationPlanner、AuthorityPrecheckEngine、ExecutionStateMonitor、UnifiedResponseEngine、UnfulfilledRequirementDetector。EDR 是 registry discovery 功能，不另列使用者直接呼叫引擎。

## 3. 獨立性判定

「獨立系統」表示有獨立責任、權限、資料與版本邊界要求；不代表目前已拆成獨立 repository、服務、資料庫或 runtime。

RiskEngine／RoutingEngine：已核准獨立系統級邊界，現有 Java 類別仍在 VVN01 repository。
IntegrationIntegrityEngine：保留在 VVN01 作為整合完整性引擎／adapter，待 UDE/Audit contract mapping。
CoreOptimizationEngine：VVN01 內部輸入前置與訊號擷取；不可與 POE 混淆。
POE：獨立生態系統效能優化領域，實作未找到。
Script Arts Academy：獨立研究系統，不併入 EIN 或 CIDS。
CIDS、CIAPS、SLS：PDS 下獨立領域包，不是 VVN01 子模組。

## 4. 實作狀態摘要

| 範圍 | 架構文件 | 本次分支程式碼 | 測試／CI | 部署／Runtime |
|---|---|---|---|---|
| PDS core modules | 已登錄 | 未找到 PDS Java source tree | NOT_TESTED | NOT_DEPLOYED / UNKNOWN |
| VVN01 engines | 已登錄 | 18 named engines / output module source found as listed | 39 @Test markers; 4 Disabled; CI baseline success | production deployment not proven |
| UDE | 已登錄 | Java17 core + JSON adapter; production adapter gaps remain | CI run #208 success for exact UDE head | production exchange not proven |
| NIRA | contracts and blueprint exist on main; guide in remediation | not found in remediation source tree | NOT_TESTED | NOT_DEPLOYED / UNKNOWN |
| Guardian / DESTROYER / Maintenance / Recovery etc. | registered requirements | no independent runtime source verified in this branch | NOT_TESTED | NOT_DEPLOYED / UNKNOWN |
| UKRD | architecture requirements | no DB/schema/connectors/refresh worker verified | NOT_TESTED | NOT_DEPLOYED / UNKNOWN |
| Script Arts Academy / CIAPS / SLS | registered domain requirements | no independent runtime source verified | NOT_TESTED | NOT_DEPLOYED / UNKNOWN |

## 5. 修訂紀錄

| 版本 | 日期 | 內容 | 狀態 |
|---|---|---|---|
| 1.0.0 | 2026-12-20 | 建立 PDS、NIRA、UDE、VVN01、獨立治理／安全／營運、監督、學院、專項領域及學習／效能系統分布圖 | ARCHITECTURE-BASELINE |

## 6. 使用者輔助配件包（UAP）分布

```mermaid
flowchart TB
  USER[使用者] --> UAP[UAP 使用者輔助配件包]
  UAP --> NIRA[NIRA 意圖理解／任務引導]
  UAP --> PDS[PDS 文件索引／來源追溯]
  UAP --> UDE[UDE 受控資料契約／交換]
  UAP --> MF[VVN01 MoneyFlowEngine]
  UAP --> EVIDENCE[FiveEvidence／CounterEvidence／Unknown]
  UAP --> UKRD[UKRD 官方來源參照]
  UAP --> GUARD[TECGC／Guardian 安全治理]
```

UAP 的主要能力：一鍵異常金流線索掃描、一鍵資料整理、一鍵安全操作優化、白話逐步引導、無障礙／多語言輔助、可撤銷修正、服務狀態與維修交接。它是使用者輔助層，不是獨立裁決者；Implementation NOT_FOUND、Verification NOT_TESTED、Deployment NOT_DEPLOYED、Runtime UNKNOWN。

## 7. 修訂紀錄補充

| 版本 | 日期 | 內容 | 狀態 |
|---|---|---|---|
| 1.0.1 | 2026-12-20 | 新增 UAP 使用者輔助配件包及與 MoneyFlowEngine／UKRD／UDE／NIRA 的整合邊界 | ARCHITECTURE-BASELINE |

## 8. Language & Context 與 UAP 語言服務整合

~~~mermaid
flowchart LR
  CASE[案件來源／合法語料] --> RIGHTS[來源權利／個資／用途檢查]
  RIGHTS --> RAW[原文唯讀與來源追溯]
  RAW --> LCE[獨立 Language & Context Engine]
  LCE --> LEX[詞彙／語境／句型治理庫]
  LEX --> UDE[UDE 版本化契約與權限稽核]
  UDE --> UAP[UAP 白話操作／專業詞彙／提示]
  UDE --> VVN[VVN01 可追溯語境註記]
  VVN --> JUDGE[既有五證／三鏡／風險／裁決權限不變]
~~~

- LCExt 獨立管理原文、語境標註、習慣用語、詞彙及句型版本。
- UAP 只使用經審查的白話解釋與受控句型。
- VVN01 只接收附來源、版本、不確定性與用途限制的 Context Package；語境不是證據，也不直接改判。
- 案件語料與個人語言偏好分區保存；來源／授權不明資料隔離。
- 實作狀態：NOT_FOUND；驗證：NOT_TESTED；部署：NOT_DEPLOYED；Runtime：UNKNOWN。

| 版本 | 日期 | 內容 |
|---|---|---|
| 1.0.2 | 2026-12-20 | 新增獨立 Language & Context、語境資料庫及 UAP 詞彙／句型整合分布 |
## 9. 全案上下文、統一詞庫及自動語言更新

~~~mermaid
flowchart LR
  SOURCES[核准公開來源／授權案件資料] --> DISC[自動搜尋與差異偵測]
  DISC --> RIGHTS[權利／隱私／來源驗證]
  RIGHTS --> CAND[新詞／語錄／變體候選]
  CAND --> REVIEW[人工審查與反例回歸]
  REVIEW --> LEX[統一 LCExt 詞彙語錄庫]
  CASE[案件對話／交易紀錄] --> CTX[上下文與事件抽取]
  LEX --> CTX
  CTX --> GRAPH[時間線／角色／金流／矛盾／未知關係圖]
  GRAPH --> UDE[UDE 版本化 Context Package]
  UDE --> UAP[UAP 白話摘要／時間線／專業檢視]
  UDE --> VVN[VVN01 五證／三鏡等受控分析]
~~~

- 所有正式關鍵詞、關鍵詞語錄、俗語、變體及暗語候選統一由 LCExt 管理。
- 全案分析須檢視上下文、時間順序、角色、承諾、付款條件、金流及矛盾，不可只憑單一關鍵字。
- 自動搜尋可建立候選與提醒；正式詞庫發布須權利檢查、來源驗證、反例測試及人工核准。
- 推論不得偽裝成原始事實；所有關係須有來源定位與不確定性。
- Implementation NOT_FOUND；Verification NOT_TESTED；Deployment NOT_DEPLOYED；Runtime UNKNOWN。

| 版本 | 日期 | 內容 |
|---|---|---|
| 1.0.3 | 2026-12-20 | 加入全案上下文圖、統一詞庫與自動語言更新流程 |

## 10. 新增引擎責任邊界（V1.0 addendum）

| Engine ID | 引擎 | 所屬系統 | 責任 | 實作狀態 |
|---|---|---|---|---|
| I&A-TACE-001 | Tenant Access Control Engine（TACE） | I&A | 租戶、成員、案件所有權與 tenant-scoped authorization | NOT_FOUND |
| SEC-DPEE-001 | Data Protection & Egress Enforcement Engine（DPEE） | Data Protection / Guardian | 資料分類、最小化、遮罩、端點／目的／附件外送管制 | PARTIAL（元件存在，完整引擎 NOT_FOUND） |
| VVN01-TGAE-001 | Transaction Graph & Anomaly Engine（TGAE） | VVN01 | 正規化交易資料、交易關係圖、異常候選與對話交叉比對 | NOT_FOUND |
| LCExt-SDLU-001 | Semantic Discovery & Lexicon Update Engine（SDLU） | LCExt 子引擎 | 合法來源搜尋、新詞／變體候選、語義漂移、人工審查與詞庫版本更新 | NOT_FOUND |

以上為新增登錄，不計入 VVN01 原有 18 個歷史具名引擎。TGAE、TACE、DPEE 是新增獨立責任引擎；SDLU 是 LCExt 子引擎。全生態系統引擎總數仍為 UNKNOWN，需待原始 Project Data／歷史封存與各系統 source repository 完成去重。

Case Context Graph、Case Narrative、統一詞彙語錄仍歸 LCExt，不另建重複引擎；ESIVS 已是獨立驗證系統，不另造驗證引擎。詳細理由、介面邊界及驗收要求見 [PDS 全域引擎缺口與新增引擎登錄 V1.0](PDS_ENGINE_GAP_AND_NEW_ENGINE_REGISTER_V1.0.md)。

| 版本 | 日期 | 內容 | 狀態 |
|---|---|---|---|
| 1.0.1 | 2026-12-20 | 登錄 TACE、DPEE、TGAE 三個獨立責任引擎及 LCExt-SDLU 子引擎；補充不重複新增的責任歸屬 | ARCHITECTURE-BASELINE |
