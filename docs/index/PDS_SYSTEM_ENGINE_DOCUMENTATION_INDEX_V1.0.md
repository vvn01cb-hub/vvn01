# PDS System & Engine Documentation Index V1.0.1

- 文件識別碼：PDS-DOC-INDEX-001
- 版本：1.0.1
- 狀態：正式文件治理要求／索引基線；逐引擎文件完成度待盤點
- 憲章依據：[TECGC 權威全文 V1.0.1](../governance/TECGC_TERMINAL_ETHICS_CREATOR_GOVERNANCE_CHARTER_V1.0.md)
- 適用：PDS、VVN01、UDE 及所有登錄的獨立系統、部門、引擎、介面與服務

## 1. 目的

本索引是整個 Project Data 生態系統的文件入口。目標是讓使用者知道如何正確操作，讓維修、營運、資安、QA 與接手人員能快速確認：
- 系統在哪一個上層系統／部門、包含哪些引擎與服務；
- 哪些是獨立系統、內部引擎、子模組、API、介面或外部依賴；
- 每個元件的用途、責任、輸入／輸出、權限及禁止事項；
- 故障時應由誰處理、如何隔離、如何修復、如何驗收及如何恢復主要任務；
- 哪些資訊已由原始碼／測試／部署證據確認，哪些仍只是需求或架構規劃。

本索引不把文件存在視為實作完成。未知內容必須標記 UNKNOWN／NEEDS_SOURCE_RECOVERY，不得猜測。

## 2. 文件治理規則

每一份文件必須具備：
- 文件 ID、標題、版本、狀態、擁有系統、負責角色、最後查核日期；
- 適用系統 ID、引擎 ID、程式碼路徑／分支／commit 或規格來源；
- 讀者角色、前置條件、權限需求、風險等級；
- 相關介面、資料分類、依賴及安全控制；
- 驗證方法、測試證據、限制與未解事項；
- 修訂紀錄、修訂理由、審查及核准依據。

文件狀態：
- REQUIRED：憲章要求必須有。
- DRAFT：草稿，尚未核准。
- APPROVED：內容已核准；不代表實作完成。
- VERIFIED：與指定程式碼／部署版本及測試證據完成核對。
- STALE：內容可能與目前版本不一致，禁止當成最新操作程序。
- NOT_APPLICABLE：有明確理由不適用。
- NEEDS_SOURCE_RECOVERY：原始需求或歷史資料尚待找回。

實作狀態必須獨立標記：
- Requirement: REQUESTED / APPROVED / NEEDS_DEFINITION
- Implementation: NOT_FOUND / INTERFACE_ONLY / PARTIAL / IMPLEMENTED
- Verification: NOT_TESTED / TESTED / VERIFIED / FAILED
- Deployment: NOT_DEPLOYED / STAGING / DEPLOYED / SUSPENDED / QUARANTINED
- Runtime: UNKNOWN / HEALTHY / DEGRADED / UNAVAILABLE

## 3. 每個系統／引擎的標準文件包

| 文件代碼 | 必備文件 | 主要讀者 | 必須回答的問題 |
|---|---|---|---|
| DOC-01 | 系統總覽與定位 | 全體 | 為何存在、責任邊界、擁有者、禁止事項 |
| DOC-02 | 系統／引擎大綱與索引分類 | 維修、架構、使用者 | 位於哪個系統、包含哪些元件、ID與狀態 |
| DOC-03 | 架構與分布圖 | 架構、維修、資安 | 元件位置、資料流、信任邊界、依賴關係 |
| DOC-04 | 功能／服務細項手冊 | 使用者、營運 | 每項功能做什麼、輸入、輸出、限制及錯誤 |
| DOC-05 | 使用者操作說明 | 使用者 | 如何開始、完成主要任務、查詢結果、求助 |
| DOC-06 | 管理與營運手冊 | 管理者、值班人員 | 健康檢查、權限、排程、監控、日常維護 |
| DOC-07 | 維修與故障排除手冊 | 維修人員 | 症狀、診斷、定位、修復、驗收、回復 |
| DOC-08 | 安全與隱私手冊 | 資安、隱私、稽核 | 身份、授權、加密、金鑰、稽核、資料保存 |
| DOC-09 | 備份、復原與持續營運手冊 | 維運、復原 | 備份、還原、RTO/RPO、故障切換、回復驗證 |
| DOC-10 | API／事件／資料契約 | 開發、整合 | Schema、版本、身份、授權、錯誤、冪等 |
| DOC-11 | 測試與驗收手冊 | QA、維修、發布負責人 | 測試範圍、案例、預期結果、證據與門檻 |
| DOC-12 | 版本與變更紀錄 | 全體 | 何時改、改了什麼、原因、核准、回復點 |

不得以單一總覽取代維修手冊，也不得以開發者 README 取代使用者說明。危險、不可逆或高影響操作必須標示警告、前置核准、回復程序及禁止事項。

## 4. 生態系統總覽與責任分布

以下是目前已登錄的架構責任分布，不等於所有系統已獨立部署。

### 4.1 核心治理與整合層
- **TECGC**：倫理、憲章、創造者專屬治理權及修訂控制。
- **PDS**：系統資料索引、引擎目錄、來源／版本／依賴追溯、整合協調及驗收紀錄。
- **NIRA**：自然語言意圖理解、任務拆解、能力匹配、授權前置檢查與狀態回報；不自行授權。
- **UDE**：跨系統契約、資料驗證、來源資訊、受控交換、交接與稽核邊界。
- **EUVL**：引擎使用價值、目的、輸入輸出、權限與限制描述標準。

### 4.2 VVN01 專業分析系統
保留主流程：
`ScamInputController → InputCenter → FiveEvidence / ThreeLens / ScamDNA / Risk / Routing → JudgeEngine → ResultGenerator → CaseRepository`

內部引擎／模組索引：
1. FiveEvidenceEngine
2. ThreeLensEngine
3. ScamDnaEngine
4. FactExtractionEngine
5. CounterEvidenceEngine
6. UnknownEngine
7. ConfidenceEngine
8. JudgeEngine
9. ResultGenerator
10. AttackChainEngine
11. MoneyFlowEngine
12. ScamTypeEngine
13. KeywordEngine
14. ReferenceCheckEngine
15. VerificationActionEngine
16. CoreOptimizationEngine

獨立系統級邊界：
- RiskEngine
- RoutingEngine

說明：RiskEngine、RoutingEngine 已獲准作為獨立系統級責任邊界，但目前仍須以實際程式碼、部署與介面證據判斷是否完成抽離。CoreOptimizationEngine 是 VVN01 內部輸入前置／正規化／訊號擷取引擎，不等於生態系統級 POE。

### 4.3 其他獨立系統／責任域索引

| 系統／責任域 | 文件索引分類 | 職責摘要 | 目前文件或實作狀態 |
|---|---|---|---|
| Guardian | SEC-GUARD | 獨立安全保護與授權範圍內的防護 | 架構需求；執行狀態待驗證 |
| Sentinel | SEC-MON | AI、工具、輸入輸出與權限邊界監測 | 架構需求；執行狀態待驗證 |
| DESTROYER | SEC-CONTAIN | 最小範圍緊急隔離與證據保全 | 架構需求；執行狀態待驗證 |
| Guardian Hound | SEC-SUPPLY | 套件來源、相依性與供應鏈完整性 | 架構需求；執行狀態待驗證 |
| CIDS | SEC-CYBER | 網路、網頁/API、帳號、惡意程式及供應鏈防護 | 獨立領域需求；執行狀態待驗證 |
| NOD | OVERSIGHT | 獨立網路、安全與資料調查監督 | 架構需求；執行狀態待驗證 |
| IRRS | QA-REVIEW | 獨立／盲式審查、證據挑戰 | 架構需求；執行狀態待驗證 |
| SOE | ARCH-OBS | 全局觀察、盲點、衝突與根因分析 | 架構需求；執行狀態待驗證 |
| SEB | ARCH-BAL | 權限、資源、工作負載與引擎平衡建議 | 架構需求；執行狀態待驗證 |
| Instructor AI | QA-INSTRUCT | 六階段檢查與審查 | 架構需求；執行狀態待驗證 |
| Maintenance | OPS-MAINT | 維護與修理；不得自行核准自己的修復 | 原始細項待追溯 |
| Recovery / BCDR | OPS-RECOVERY | 備份、還原、持續營運與災難復原 | 架構需求；執行狀態待驗證 |
| Monitoring | OPS-MON | 健康、效能、告警與監測 | 架構需求；執行狀態待驗證 |
| Incident Response | OPS-IR | 事件分級、處理、通報與結案 | 架構需求；執行狀態待驗證 |
| Independent QA | QA-INDEPENDENT | 獨立測試、驗收與發布把關 | 架構需求；執行狀態待驗證 |
| POE | PERF | 生態系統級效能、容量、排程與效能回歸 | 已核准需求；未找到實作 |
| UKRD | DATA-REF | 官方來源、公開電話、商家與參照資料生命週期 | 架構需求；資料庫／連接器未驗證 |
| 腳本藝術學院 | RESEARCH-SCRIPT | 新聞、文獻、案例、詐騙心理、原創腳本、模擬與知識典藏 | 使用者確認的獨立系統；未找到實作 |
| CIAPS | SAFETY-CHILD | 兒童安全與高度受限內容保護 | 獨立領域需求；執行狀態待驗證 |
| SLS | DOMAIN-CARE | 高齡與長照支援 | 獨立領域需求；執行狀態待驗證 |
| Lifecycle Engine | GOV-LIFECYCLE | 建立、版本、保存、封存、復原與刪除生命週期 | 架構需求；執行狀態待驗證 |
| Identity & Approval | GOV-IDENTITY | 身份、角色、授權、核准、撤銷與職責分離 | P0 缺口；執行狀態待驗證 |
| KMS / Secure Vault | GOV-KEYS | 金鑰、憑證與秘密生命週期 | 架構需求；未建立實際金鑰服務 |
| Audit & Provenance | GOV-AUDIT | 稽核、來源、證據鏈與完整性 | 部分介面／文件；耐久化與獨立檢查點待實作 |
| Quarantine Vault | GOV-QUARANTINE | 隔離、保全、修復驗證與受控釋放 | 介面／架構需求；耐久化待實作 |

系統總數、子引擎數與獨立服務數必須由最新登錄表及原始碼盤點計算，不得以此表格的列數冒充執行單元數。

## 5. 主要任務不中斷的維修與恢復流程

所有系統維修採取「先定位、再隔離、最小修復、獨立驗收、受控恢復」：
1. 讀取本索引，確認系統 ID、引擎 ID、版本、責任人及相依圖。
2. 確認故障影響範圍、主要任務、資料分類、目前健康狀態及使用者影響。
3. 查閱維修手冊、最近變更、稽核事件、測試與備份證據。
4. 建立維修工單，記錄核准人、操作者、隔離範圍、預期結果及回復點。
5. 只隔離故障元件或最小必要範圍；不得停止無關引擎。
6. 保留原始資料、事件、日誌摘要、版本與證據鏈。
7. 在隔離環境修復；不得直接把未驗證變更推入正式環境。
8. 執行單元、契約、整合、安全、回歸與故障注入測試。
9. 由非原修復執行者完成獨立驗收；高影響變更依 TECGC 取得創造者核准。
10. 依序恢復服務，檢查主要任務佇列、狀態、資料完整性與跨系統交接。
11. 記錄修復前後差異、測試證據、未解問題、回復方式及恢復時間。
12. 更新本索引及所有受影響手冊；未更新者標記 STALE。

若系統不支援安全的局部隔離，必須先設計並驗證隔離／降級模式，不得假設可以無中斷維修。

## 6. 引擎文件的詳細內容要求

### 6.1 使用者說明
- 適用對象、使用目的、必要權限及資料注意事項。
- 逐步操作流程與畫面／API 欄位說明。
- 正常結果、警告、錯誤訊息及下一步。
- 如何查看案件／任務狀態、來源與不確定性。
- 如何回報問題、撤回操作或請求人工協助。
- 不提供未經驗證的安全承諾。

### 6.2 維修手冊
- 元件唯一 ID、原始碼路徑、版本、執行方式與依賴。
- 健康檢查、日誌位置、指標、告警與診斷命令。
- 故障症狀、可能原因、判別方法及證據要求。
- 允許與禁止的維修操作、所需權限與核准。
- 備份、隔離、修復、測試、回復與驗收程序。
- 與其他引擎的呼叫關係及故障傳播影響。
- 主要任務暫停、排空、恢復與資料對帳程序。
- 修復後責任人、QA 證據及手冊更新記錄。

### 6.3 服務細項手冊
每項服務至少列出：Service ID、所屬系統、負責引擎、目的、呼叫者、端點／事件、輸入 Schema、輸出 Schema、身份與權限、資料分類、加密／簽章、逾時、重試、冪等、錯誤碼、稽核事件、相依服務、SLO、降級方式及測試案例。

## 7. 文件儲存與索引結構

建議文件目錄（建立前仍須依現有 repo 目錄慣例檢查，禁止重複建檔）：

```text
docs/
  governance/
    TECGC_TERMINAL_ETHICS_GOVERNANCE_CHARTER_V1.0.md
  index/
    PDS_SYSTEM_ENGINE_DOCUMENTATION_INDEX_V1.0.md
  systems/
    <SYSTEM_ID>/
      overview/
      architecture/
      catalog/
      services/
      user-guide/
      operations/
      maintenance/
      security/
      recovery/
      api-contracts/
      testing/
      changelog/
```

此目錄是文件分類規範，不表示所有子目錄或手冊已建立。

## 8. 文件完成度追蹤

每個系統應有文件矩陣，欄位如下：
`systemId, engineId, docId, docType, version, sourceCommit, owner, reviewer, status, lastVerifiedAt, nextReviewAt, evidenceRefs, openGaps`。

最低完成門檻：
- 使用者可依操作指南完成主要任務並知道限制；
- 維修人員可由索引定位引擎、依賴與責任邊界；
- 維修人員可在不猜測的情況下執行診斷、隔離、修復、測試與回復；
- QA 可獨立重現驗收步驟；
- 文件版本可追溯到確切原始碼與部署版本；
- 未完成／未驗證資訊有明確標示，不會誤導使用者。

## 9. 架構確認與原始資料追溯

- [全系統架構確認與來源追溯 V1.0](../architecture/PDS_ARCHITECTURE_CONFIRMATION_SOURCE_TRACE_V1.0.md)：列出目前 GitHub remediation 分支中可驗證的系統、引擎、Java 類別、UDE 模組、測試與 CI 證據，並分開標示僅有需求／架構文件的系統。
- [全系統測試補正與外部整合驗收計畫 V1.0](../testing/PDS_SYSTEMWIDE_TEST_AND_ACCEPTANCE_PLAN_V1.0.md)：涵蓋 VVN01、UDE、PDS、UKRD、外部系統、跨平台及獨立驗收。
- TECGC 權威全文：[TECGC V1.0.1](../governance/TECGC_TERMINAL_ETHICS_CREATOR_GOVERNANCE_CHARTER_V1.0.md)；其他同名摘要或舊 TCGC 草案均須標示非權威／歷史版本。

## 10. 文件包範本與逐系統交付規劃

- [系統／引擎文件包範本](../templates/PDS_SYSTEM_ENGINE_DOCUMENTATION_PACK_TEMPLATE_V1.0.md)：包含系統總覽、引擎索引分類、架構分布、服務細項、使用者指南、維修與故障排除、安全隱私、備份復原、API契約、測試驗收及修訂紀錄。
- 每個系統／引擎必須依此範本建立獨立文件包；不得以一份全域索引取代逐系統手冊。
- 文件建立順序：先核對原始 Project Data／程式碼／版本 → 確認責任與依賴 → 建立系統及引擎分布 → 寫服務細項 → 寫使用者操作 → 寫維修與恢復程序 → 由獨立 QA 核對。
- 未有可執行證據的操作命令、端點、修復步驟、金鑰操作或部署流程，必須標記 NOT_VERIFIED / NOT_APPROVED_FOR_EXECUTION。
- 文件交付狀態按系統逐項追蹤：REQUIRED、DRAFT、APPROVED、VERIFIED、STALE、NEEDS_SOURCE_RECOVERY；不得因模板存在而標記完成。
- 目前本索引及範本已納入 GitHub；逐系統使用者手冊、服務手冊及維修手冊仍須依原始資料逐項盤點與撰寫。

## 11. 創造者接任規劃與權限保全

- 接任規則以 [TECGC 第十一章](../governance/TECGC_TERMINAL_ETHICS_GOVERNANCE_CHARTER_V1.0.md) 為準。
- 指定的未成年子女僅為未來接任意向人選；目前不取得代理、管理、存取、金鑰或憲章修訂權。
- 接任須待成年、本人同意、能力與安全訓練、正式法律文件、獨立法律審查、身份驗證及完整交接程序完成。
- 創造者失能／失聯／死亡而接任未依法確認時，只允許必要保全、唯讀查閱與安全維護；不得自動移轉最高權限。

## 12. 版本與修訂紀錄

| 版本 | 日期 | 變更 | 狀態 |
|---|---|---|---|
| 1.0.0 | 2026-12-20 | 建立全生態系統文件分類、系統／引擎索引、服務手冊、使用者指南、維修手冊、恢復流程與文件驗收標準 | 已建立索引基線；逐引擎文件仍待盤點及撰寫 |
| 1.0.1 | 2026-12-20 | 加入標準文件包範本、逐系統交付規劃及創造者接任文件索引；明確區分模板存在與逐系統手冊完成 | 已提交 GitHub；逐系統手冊待盤點 |



## 13. 首批已建立的系統操作與維修手冊

- [VVN01 系統操作、服務與維修手冊 V1.0](../manuals/VVN01_SYSTEM_USER_AND_MAINTENANCE_MANUAL_V1.0.md)：以 ScamInputController、TerminalController、InputCenter、JudgmentPipeline、Repository、安全設定與測試檔為來源。
- [UDE 獨立交換核心操作、服務與維修手冊 V1.0](../../ude-core/docs/UDE_USER_AND_MAINTENANCE_MANUAL_V1.0.md)：位於 UDE remediation branch，依 core、JSON adapter、14 ports、status matrix 與 durable adapter plan 建立。
- 以上是首批 SOURCE-VERIFIED DRAFT；並非完整 GUI 使用者手冊或 production runbook。未經來源證實的端點、命令、資料庫操作及部署步驟不提供為可執行指令。
- 下一批文件順序：PDS/NIRA、UKRD、Guardian/Sentinel/DESTROYER、Maintenance/Recovery/Monitoring/Incident Response、CIDS/CIAPS/SLS、腳本藝術學院、學習與模擬系統、POE；逐一依原始 Project Data 追溯。

## 14. 第二批架構／系統指南

- [PDS 治理與整合操作指南 V1.0](../manuals/PDS_GOVERNANCE_AND_INTEGRATION_GUIDE_V1.0.md)：治理協調責任、整合流程與權限邊界；實作未驗證。
- [NIRA 意圖辨識與協作規劃設計指南 V1.0](../manuals/NIRA_DESIGN_AND_OPERATIONS_GUIDE_V1.0.md)：依 main 分支契約與 Java blueprint 建立；remediation branch 未找到 NIRA 執行碼。
- [UKRD 多功能知識與參考資料庫指南 V1.0](../manuals/UKRD_DATA_GOVERNANCE_AND_OPERATIONS_GUIDE_V1.0.md)：來源核實、資料生命週期與更新要求；資料庫及 connectors 未建立。
- [腳本藝術學院系統指南 V1.0](../manuals/SCRIPT_ARTS_ACADEMY_SYSTEM_GUIDE_V1.0.md)：正式名稱、歷史命名與已確認職責；詳細部門與原始資料追溯仍待完成。
- 上述文件依證據分為 SOURCE-VERIFIED、ARCHITECTURE-ONLY 或 REQUIREMENT-VERIFIED；不得把指南存在當成系統已部署。

## 15. VVN01 引擎服務細項

- [VVN01 內部引擎服務細項目錄 V1.0](../manuals/VVN01_ENGINE_SERVICE_CATALOG_V1.0.md)：逐一列出 16 個內部模組與 Risk/Routing 獨立系統級邊界的公開入口、輸入輸出型別、來源檔案及測試狀態。
- 該目錄不代表每個引擎已拆成獨立服務；使用者透過 VVN01 系統入口使用分析流程，內部模組不應被當作獨立 API。

## 16. PDS Universal-Plus 核心模組

- [PDS Universal-Plus 核心模組目錄 V1.0](../architecture/PDS_UNIVERSAL_PLUS_CORE_MODULE_CATALOG_V1.0.md)：包含 16 個 PDS 核心模組、package baseline、具體能力索引、唯讀與 PDS → UDE → VVN01 整合方向。

## 17. 全系統引擎分布圖

- [PDS 全系統引擎分布圖 V1.0](../architecture/PDS_ENGINE_DISTRIBUTION_MAP_V1.0.md)：整合 PDS 16 核心模組、VVN01 18 具名引擎、UDE 14 Ports、NIRA 10 協調能力及獨立治理／安全／營運／監督／專項／學習系統。
- 分布圖區分「獨立系統責任邊界」與「已獨立部署服務」，不得將架構分組誤認為已完成部署。

## 18. 歷史原始封存檔追溯

- [VVN01 歷史原始封存檔與來源追溯登錄 V1.0](../source-trace/VVN01_ARCHIVE_PROVENANCE_REGISTER_V1.0.md)：登錄 Library 中 39 筆歷史 ZIP 的檔名、大小、SHA-256、entry count 與 testzip 結果，並記錄 V4.5 benchmark archive 與 GitHub 原始分支之檔案數差異。
- 原始 ZIP raw bytes 尚未全部取得；此登錄表及 TEXT_SOURCE_EXPORT 不取代原始 ZIP，也不證明位元一致。

## 19. VVN01 原有使用者／建置／部署文件（歷史基線）

- [CARGO_CLI_ROBOT_MANUAL.md](../../CARGO_CLI_ROBOT_MANUAL.md)：Cargo CLI 學習、模擬及安全邊界簡要說明；需擴充成完整操作手冊。
- [165_REPORT_LOOP_MANUAL.md](../165_REPORT_LOOP_MANUAL.md)：165 證據整理與通報準備迴路；維持使用者確認，不自動送出。
- [README.md](../../README.md)：VVN01 架構、API security baseline、build 與 recovery note。
- [BUILD.md](../../BUILD.md)：Gradle／Maven dual-build contract；屬 V4.3.1 文件版本，需與最新 CI 同步追蹤。
- [DEPLOYMENT.md](../../DEPLOYMENT.md)：原始 V4.2 Gradle-only 部署說明；與 BUILD.md／README 的 dual-build 說明有版本差異，已列為文件一致性補正項。
- 這些文件已存在於 remediation branch；內容長度與版本不同，仍須逐份補齊使用者操作、維修、回復、環境差異與驗收證據。

## 20. 原始資料回收缺口

- [PDS 原始資料來源回收與缺口登錄 V1.0](../source-trace/PDS_SOURCE_RECOVERY_GAP_REGISTER_V1.0.md)：明確區分 VVN01 archive inventory、TEXT_SOURCE_EXPORT、PDS 原始 source archive、NIRA blueprint、UDE source 與尚未找到的獨立系統原始資料。

## 21. 索引修訂紀錄

| 版本 | 日期 | 內容 |
|---|---|---|
| 1.0.0 | 2026-12-20 | 初始系統／引擎文件索引、文件包規範與狀態要求 |
| 1.0.1 | 2026-12-20 | 加入架構追溯、PDS Universal-Plus 模組、VVN01/UDE 手冊、全系統分布圖、外部測試計畫、歷史 archive provenance 與原始資料回收缺口 |

## 22. 使用者輔助配件包（UAP）

- [UAP 架構與服務規格 V1.0](../architecture/PDS_USER_ASSISTANCE_PACK_SPEC_V1.0.md)：包含一鍵異常金流線索掃描、一鍵資料整理、一鍵安全優化、白話逐步引導、無障礙操作、安全確認及維修交接。
- [UAP 使用者操作指南 V1.0](../manuals/PDS_USER_ASSISTANCE_PACK_USER_GUIDE_V1.0.md)：預定操作流程；UAP UI 尚未實作，不能視為已上線畫面說明。
- UAP 是使用者體驗／任務輔助層，不是裁決引擎或銀行服務；一鍵掃描結果只提供待查證線索。
- 狀態：Requirement REQUESTED；Implementation NOT_FOUND；Verification NOT_TESTED；Deployment NOT_DEPLOYED；Runtime UNKNOWN。

## 23. 索引修訂紀錄

| 版本 | 日期 | 內容 |
|---|---|---|
| 1.0.2 | 2026-12-20 | 新增 UAP 使用者輔助配件包架構規格及使用者指南索引 |

## 24. Language & Context 語言語境資料庫

- [PDS 語言語境資料庫與詞彙詞句治理架構 V1.0](../architecture/PDS_LANGUAGE_CONTEXT_DATABASE_ARCHITECTURE_V1.0.md)：登錄獨立 Language & Context Engine、案件來源語料權利與去識別化、語境／語調／說話者／否定／引用標註、習慣用語、標準詞彙、白話解釋及受控句型。
- 與 UAP 整合：提供經審查的白話解釋、專業詞彙切換、提示句型及語境說明；不得依使用者方言、錯字或表達習慣降低可信度。
- 與 VVN01 整合：僅提供可追溯 Context Package，不得直接新增證據、改變 Confidence／Risk／Routing 或 JudgeEngine。
- 狀態：Requirement REQUESTED；Implementation NOT_FOUND；Verification NOT_TESTED；Deployment NOT_DEPLOYED；Runtime UNKNOWN。

## 25. 索引修訂紀錄

| 版本 | 日期 | 內容 |
|---|---|---|
| 1.0.3 | 2026-12-20 | 新增 Language & Context 資料庫、語料治理與詞彙／句型制定架構索引 |
## 26. Language & Context V1.1 — 全案上下文與自動語言更新

- [PDS Language & Context Database Architecture V1.1](../architecture/PDS_LANGUAGE_CONTEXT_DATABASE_ARCHITECTURE_V1.1.md)：統一關鍵詞／語錄、全案上下文推理、案件邏輯圖、未知表達探索、自動搜尋候選更新及人工審查。
- UAP 使用者輔助規格已補充上下文驅動的案件呈現、一鍵金流與對話交叉檢查、詞庫新鮮度及候選審查狀態。
- Requirement APPROVED；Implementation NOT_FOUND；Verification NOT_TESTED；Deployment NOT_DEPLOYED；Runtime UNKNOWN。

| 版本 | 日期 | 內容 |
|---|---|---|
| 1.0.4 | 2026-12-20 | 登錄 LCExt V1.1 全案上下文分析及自動語言更新架構 |

## 27. 引擎壓力與整合驗證系統（ESIVS）

- [ESIVS 引擎壓力與整合驗證系統 V1.0.1](../testing/ESIVS_ENGINE_STRESS_INTEGRATION_VERIFICATION_SYSTEM_V1.0.md)：單引擎、18 引擎測試映射、26 個 Spring 元件檢查、250 次單引擎重複、100 次完整管線重複、全量 CI 與安全驗收。
- CLI 入口：`bash scripts/verify-engine.sh --help`；可執行單引擎、目錄、鏈路及全量測試。
- 狀態：測試範圍已實作；VVN01 精確 commit CI 已通過；尚非正式部署服務或前端儀表板。

## 28. PDS 缺失補正代辦與驗收追蹤系統（PRTS）

- [PRTS 缺失補正代辦與驗收追蹤系統 V1.0](../testing/PDS_REMEDIATION_TASK_SYSTEM_V1.0.md)：以 GitHub Issues 作為持久工單佇列，記錄來源、分支、commit、缺失、依賴、核准、修正、複驗及獨立結案證據。
- ESIVS 負責測試與產生缺口；PRTS 負責追蹤修正；PDS 負責跨系統登錄與整合治理。
- 狀態：Issue-backed queue 已建立；專用 App UI、REST task API、自動派工及跨 repo board 尚未實作。

## 29. 索引修訂紀錄

| 版本 | 日期 | 內容 |
|---|---|---|
| 1.0.5 | 2026-12-20 | 登錄 ESIVS 測試驗收系統與 PRTS 缺失補正追蹤系統，明確區分測試、修復與治理責任 |


## 20. 全域引擎缺口與新增引擎登錄

- [PDS 全域引擎缺口與新增引擎登錄 V1.0](../architecture/PDS_ENGINE_GAP_AND_NEW_ENGINE_REGISTER_V1.0.md)：依原始 Master Registry、VVN01 原始碼、UAP／LCExt 架構與安全缺口，登錄 TACE、DPEE、TGAE 三個獨立責任引擎及 LCExt-SDLU 子引擎。
- 同文件列明不新增重複引擎的歸屬（Case Context Graph／詞庫歸 LCExt；驗證歸 ESIVS；生命週期歸 LCE；身份／金鑰歸 I&A／KMS-KV），並保留 AIMG、SRTD、BCDR、DLG、ZTIA、IAG、ADR、SRA、EAE 等原始 Master Registry 名稱。
- 新增登錄僅代表責任與架構基線；四項新增引擎均未宣稱已實作、測試、部署或運行。全域總數仍待 Project Data 原始資料與各系統原始碼完成去重。
