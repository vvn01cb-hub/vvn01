# VVN01 系統操作、服務與維修手冊 V1.0

- 文件 ID：VVN01-OPS-MANUAL-001
- 版本：1.0.0
- 狀態：SOURCE-VERIFIED DRAFT / NOT PRODUCTION RUNBOOK
- 原始碼分支：work/pds-vvn01-parallel-remediation-2026-12-20
- 原始碼基準：36f8bed031f94f9032d2a54a25eded32bef3be92
- 架構索引：[全系統架構確認與來源追溯](../architecture/PDS_ARCHITECTURE_CONFIRMATION_SOURCE_TRACE_V1.0.md)
- 治理依據：[TECGC V1.0.1](../governance/TECGC_TERMINAL_ETHICS_CREATOR_GOVERNANCE_CHARTER_V1.0.md)

> 本文件根據實際 Controller、Service、Repository、Pipeline 與測試原始碼編寫。未發現的 UI、部署 URL、操作帳號、正式環境命令、備份排程及維修腳本不作推測。

## 1. 系統定位

VVN01 是反詐分析與案件處理系統。主要責任是接收案件輸入、整理證據與未知資訊、執行分析流程、產生系統內部判斷與報告、保存案件及相關稽核／整合事件。

VVN01 不得把關鍵字、風險分數、模型輸出或來源自述直接當成已驗證證據；RiskEngine 與 RoutingEngine 是獨立系統級責任邊界，但目前 Java 類別仍在本 repository。

## 2. 架構與主要呼叫路徑

```text
ScamInputController / TerminalController
                  │
              InputCenter
                  │
          IntegrationIntegrityEngine
                  │
          IntegrationLedgerService
                  │
           JudgmentPipeline
                  │
   CoreOptimization / FiveEvidence / CounterEvidence
   ThreeLens / ScamDNA / FactExtraction / Keyword
   Unknown / VerificationAction / ReferenceCheck
   AttackChain / MoneyFlow / ScamType / EvidenceCollector
                  │
       Confidence / Risk / Routing / Judge
                  │
             ResultGenerator
                  │
       CaseRepository + AuditRepository
```

實際呼叫順序與責任須以同一 commit 的 JudgmentPipeline 原始碼為準；此圖是模組關係摘要，不是獨立微服務拓樸。

## 3. 已核實 API 服務細項

| Method | Path | 用途 | 請求／回應 | 原始碼證據 | 注意事項 |
|---|---|---|---|---|---|
| POST | /api/scam/analyze | 建立或取得案件分析 | ScamRequest：caseId（非空、最多128字元）、text（非空、最多10000字元）；回傳 AnalysisResult | ScamInputController | InputCenter 若案件已存在會回傳既有結果，不等於重新分析 |
| GET | /api/scam/{caseId} | 讀取案件分析 | 路徑參數 caseId；回傳 AnalysisResult | ScamInputController / CaseRepository | 目前 repository 介面未綁定 tenant/owner |
| GET | /api/scam/{caseId}/events | 讀取案件整合事件 | 路徑參數 caseId；回傳 IntegrationEvent 清單 | ScamInputController / IntegrationLedgerService | 目前依 caseId 查詢，資源層級授權缺口待補 |
| POST | /api/terminals/{channel}/analyze | 指定 terminal channel 輸入分析 | TerminalRequest：caseId 最多128字元、text最多10000字元；回傳 AnalysisResult | TerminalController / TerminalIngressService | channel enum 不等於已驗證 terminal 身分 |
| GET | /api/health | 基本健康回應 | status、system、version、time | HealthController | 只回傳應用程式基本狀態，不代表 DB、外部服務或所有引擎健康 |

本分支未找到可供使用者直接操作的完整 Web UI、正式部署網域或外部 API base URL。不得自行猜測主機位址或對正式端點發送資料。

## 4. 使用者／整合呼叫方操作說明

1. 先確認目前使用的環境、分支、版本及是否為核准的測試環境。
2. 使用前確認呼叫方身份、案件資料用途、資料分類與授權範圍。
3. 提交前確認 caseId 唯一性、text 非空且不超過 API 限制；勿提交密碼、OTP、存取 token 或非必要敏感資料。
4. 呼叫 analyze 後，保存回應中的案件識別與追蹤資訊（若回應有提供）；不要自行把結果提升為司法判斷或官方查證結論。
5. 讀取既有案件或事件前，必須先確認目前資源授權缺口已在目標環境修補並驗收；目前原始碼盤點未證實 owner/tenant object-level authorization。
6. 若來源未驗證、資料衝突、未知資訊或信心不足，應保留警示並進入人工審查，不得自行把未知標成安全。
7. 若服務回應異常或結果不確定，不要以重複請求方式盲目建立外部副作用；先核對案件狀態與稽核事件。

## 5. 安全與資料限制

- ApiSecurityConfig 對 /api/** 要求 HTTP Basic authenticated；使用 stateless session。
- 同一設定對其他路徑使用 permitAll；需逐路由檢查，不得假設全站皆受保護。
- CaseRepository.findById(caseId)、save(caseId,result) 未帶 principal／tenant／owner。
- JdbcCaseRepository 依 case_id 查詢／寫入；現有 schema ownership 欄位未獲證實。
- TLS termination、資料庫靜態加密、備份加密、KMS/HSM、憑證輪替、外部身份提供者與正式金鑰管理尚未有 runtime 證據。
- 以上是已確認的設計缺口，不代表已證實遭到入侵。

## 6. 維修與故障排除

### 6.1 維修前
- 確認工單、系統 owner、目標分支、commit、測試環境與變更核准。
- 記錄受影響案件、請求、事件、trace 及時間範圍；敏感資料先遮罩。
- 確認備份及還原證據；目前不可假設正式備份已設定。
- 高影響政策、身份、金鑰、稽核或資料刪除變更須走創造者／憲章核准。

### 6.2 診斷對照

| 現象 | 核對位置 | 安全檢查 | 不可直接推定 |
|---|---|---|---|
| 分析請求失敗 | ScamInputController、InputCenter、JudgmentPipeline | 請求驗證、例外記錄、CI 同 commit 結果 | 不可直接歸因於某一引擎 |
| 案件讀取不到 | CaseRepository、JdbcCaseRepository、schema | caseId、資料庫連線、查詢結果與授權範圍 | 不可直接建立重複案件或手動改 DB |
| 事件缺漏 | IntegrationLedgerService、IntegrationEventRepository、AuditRepository | 事件寫入路徑、交易一致性、時間與 trace | 不可手動補造稽核紀錄 |
| API 401/403 | ApiSecurityConfig、部署身份設定 | 驗證憑證來源、角色與路由規則 | 不可停用認證來排障 |
| 健康端點 UP 但功能失敗 | HealthController 與各依賴服務 | 分別檢查 DB、引擎、整合依賴 | /api/health 的 UP 不等於整體健康 |

### 6.3 修復與恢復
- 先在隔離修正分支重現；不可直接改原始分支。
- 一次只修正最小故障範圍，保留原始案件、事件、audit 與版本證據。
- 不得繞過身份、授權、簽章、稽核、憲章或安全閘道。
- 修復後執行相關單元、pipeline、API、安全及回歸測試。
- 由非實作者覆核差異與測試結果。
- 恢復主要任務前核對案件讀寫、事件完整性、輸入流程、輸出狀態及未結工作。
- 未有實際備份／還原演練證據前，不得宣稱災難復原已驗收。

## 7. 已有測試與尚缺測試

已有測試檔：ConfidenceEngineTests、DecisionIntegrityAcceptanceTests、FactExtractionEngineTests、InputCenterTests、JudgmentPipelineTests、KeywordEngineTests、RiskEngineTests、RoutingEngineTests、ScamTruthApplicationTests、EvidenceFirstBenchmarkTests、IntegrationLedgerServiceTests、ApiSecurityConfigTests、RateLimitFilterTests、TerminalIngressServiceTests。

核對基準共有 39 個 @Test 標記，其中 4 個 Disabled；不能將全部標記視為已執行。VVN01 CI run 50611103049 對 commit 36f8bed031f94f9032d2a54a25eded32bef3be92 成功，涵蓋 Maven、Gradle、BootJar、Docker build。

仍需補：每個引擎獨立測試、V-24/V-26政策驗收、跨租戶／資源授權、並發冪等、交易一致性、terminal identity binding、多節點 rate limit、備份還原、外部 connector 與端到端測試。

## 8. 維修交接紀錄欄位

每次維修必須記錄：工單 ID、系統／引擎 ID、來源 branch/commit、受影響範圍、操作者、核准者、開始／結束時間、原始證據位置、變更檔案、測試 run、獨立 QA、回復點、未解風險、主要任務恢復證據。

## 9. 狀態聲明

- 需求：APPROVED
- 架構：SOURCE-TRACED
- 原始碼：PARTIAL / IMPLEMENTED（依模組而異）
- 驗證：CI 已對指定基準 commit 通過；全系統驗收未完成
- 部署：本文件不證明正式部署
- Runtime：UNKNOWN（除非另附目標環境健康與整合證據）

## 10. 修訂紀錄

| 版本 | 日期 | 內容 | 狀態 |
|---|---|---|---|
| 1.0.0 | 2026-12-20 | 依 Controller、InputCenter、Pipeline、Repository、安全設定及測試檔建立 API 操作、服務、維修與缺口說明 | SOURCE-VERIFIED DRAFT |
