# NPA 165 詐騙手法每日匯入與腳本藝術學院整合計畫 V1.0

- 文件 ID：VVN01-NPA165-INGEST-SCRIPT-001
- 日期：2026-12-21
- Repository：vvn01cb-hub/vvn01
- 基準分支：work/pds-vvn01-parallel-remediation-2026-12-20
- 基準 commit：cc221fbf1a6e11faab14e53501e527bfb7461f75
- 本文件分支：feature/npa-165-daily-ingestion-script-academy-2026-12-21
- 狀態：DESIGN / SOURCE-CONNECTOR-AND-IMPLEMENTATION-PENDING

## 1. 需求範圍

1. 將官方入口 https://165dashboard.tw/fraud-method 納入資料來源。
2. 每日檢查來源更新，將新增或變更內容寫入 VVN01 自有資料庫，保留來源、版本、擷取時間、內容雜湊及歷史版本。
3. 建立獨立的「全域已知詐騙案例」知識資料集，讓授權的 VVN01 引擎透過唯讀查詢介面檢索。
4. 將已驗證案例及防詐知識轉換為腳本藝術學院的研究素材，建立防禦性情境腳本、隔離模擬與回歸測試。
5. 不得把官方案例、統計訊號、模型推論或模擬結果直接當成個案犯罪認定或裁決結果。

## 2. 原始碼查核基線

本功能分支由 remediation branch HEAD cc221fbf1a6e11faab14e53501e527bfb7461f75 建立。

已查得：
- 專案已有 Flyway migration：V1__create_cases.sql、V2__create_audit.sql、V3__create_unified_event_ledger.sql。
- 已有 JDBC repository 模式：CaseRepository、JdbcCaseRepository、AuditRepository、JdbcAuditRepository、IntegrationEventRepository、JdbcIntegrationEventRepository。
- 已有 docs/165_REPORT_LOOP_MANUAL.md；其定位是證據整理與官方查證／通報準備，不是自動報案機器。
- 已有 docs/manuals/SCRIPT_ARTS_ACADEMY_SYSTEM_GUIDE_V1.0.md。該文件標示學院實作 NOT_FOUND、驗證 NOT_TESTED、部署 NOT_DEPLOYED、Runtime UNKNOWN。
- 已有 ScamTypeEngine、ScamDnaEngine、ReferenceCheckEngine、UnknownEngine、FiveEvidenceEngine、ThreeLensEngine、RiskEngine、RoutingEngine 等既有引擎。
- 尚未確認 165 fraud-method 頁面的穩定 API、資料格式、分頁、更新標記、使用條款或允許的自動擷取方式；不得猜測 endpoint 或繞過存取限制。

## 3. 系統責任與資料流

165 官方詐騙手法頁
→ NPA165 Source Adapter（唯讀）
→ Fetch / Parse / Validate / Fingerprint
→ Source Snapshot + Version History
→ PDS Provenance / Version / Conflict Governance
→ 分流至 VVN01 Global Known Case Index（唯讀查詢）及獨立 Script Arts Academy
→ VVN01 引擎只讀查詢；學院執行防禦研究、情境模擬、評估及回歸
→ 保留來源版本、稽核與研究典藏。

PDS 負責來源登錄、版本、血緣、衝突及跨系統契約；VVN01 保有反詐分析及裁決責任；腳本藝術學院保持獨立研究系統。跨系統資料交付使用核准的 UDE 契約，不允許直接跨資料庫寫入。

## 4. 兩種資料集必須分離

### A. Official Fraud Method / 官方手法知識
記錄官方發布的詐騙手法說明、話術特徵、防詐建議、案例內容及官方分類。這代表官方來源曾如此發布，不代表每個相似輸入都已證實為詐騙。

### B. Global Known Case / 全域已知案例
具體案例需記錄：
- case_key、title、case_summary、fraud_method_code
- source_id、source_url、source_published_at、fetched_at
- source_excerpt、content_hash、source_version
- verification_status：UNVERIFIED / SOURCE_CONFIRMED / MULTI_SOURCE_CORROBORATED / CORRECTED / RETRACTED
- evidence_scope、known_facts、unknowns、counter_indicators
- privacy_review_status、redaction_profile、retention_policy
- created_at、updated_at、supersedes_version

網址、網域、電話、帳號等指標不可直接混入案例主檔，應以獨立指標表保存，記錄類型、狀態、觀察期間、證據、來源及最後查核時間。

## 5. 建議資料表（實作前須與現有 schema 對照）

- external_source_registry：來源名稱、官方性質、來源 URL、授權狀態、更新策略。
- external_source_snapshot：原始快照、HTTP metadata、擷取時間、內容雜湊、解析器版本。
- external_source_record：解析後的官方手法／案例紀錄。
- external_source_record_version：不可覆寫的版本歷史及差異。
- known_fraud_case：全域已知案例正規化主檔。
- known_fraud_case_source：案例與來源關聯及引用位置。
- fraud_indicator：網址、網域、電話、帳號等獨立指標。
- fraud_case_indicator：案例與指標多對多關聯。
- ingestion_run：每日任務狀態、開始／結束時間、擷取數、insert/update/unchanged/error 數。
- academy_scenario：研究情境、來源案例、假設、版本、審核狀態。
- academy_simulation_run：隔離環境、scenario version、測試資料版本、結果、執行者及報告。
- knowledge_query_audit：全域查詢者、用途、範圍、結果版本與稽核資訊。

實作時必須先檢查現有 cases、audit、unified event ledger 與 tenant/ownership 欄位，採增量 migration；不得建立第二套互相矛盾的案件主檔，也不得覆寫既有案件資料。

## 6. 每日更新流程

建議由 VVN01 Spring Boot 排程服務執行，時區 Asia/Taipei，每日 00:10 作為初始建議時間。正式啟用前需先確認來源允許自動擷取及穩定資料介面。

1. 建立 ingestion_run，取得分散式鎖／資料庫鎖，避免多實例重複匯入。
2. 讀取來源 registry，檢查來源啟用、授權與更新政策。
3. 透過 NPA165 adapter 讀取公開內容；遵守 robots、服務條款、速率限制及合理重試。
4. 保存原始快照及 metadata，不可只保存解析後文字。
5. parser 解析內容，schema validator 檢查必填欄位、日期、連結及完整性。
6. 使用 SHA-256 fingerprint 判斷新增、未變更或變更；同一來源同一版本必須 idempotent。
7. 變更內容建立新版本，不覆蓋舊版本；衝突送入 review queue。
8. 通過來源與格式驗證的資料寫入官方手法知識表；具體案例另經案例分級後進入 Global Known Case。
9. 發布只讀索引／查詢視圖，並寫入 audit/event ledger。
10. 產出每日同步報告；來源失效、解析率異常、資料突然大幅減少或結構變更時告警，不得以空資料覆蓋舊資料。

初始同步狀態標記 BOOTSTRAP_PENDING；來源 connector 未經真實測試前，不得標記 DAILY_SYNC_ACTIVE。

## 7. 全域查詢介面

建立受控查詢服務，例如 KnownFraudKnowledgeQueryService，供授權引擎讀取：
- 依詐騙類型、關鍵話術、語境特徵、網址／網域／電話指標查詢。
- 依來源可信度、驗證狀態、有效時間及更新時間篩選。
- 回傳來源引用、版本、已知事實、未知資訊、反向訊號與查核時間。
- 狀態區分 OFFICIAL_METHOD、SOURCE_CONFIRMED_CASE、UNVERIFIED_SIGNAL、SIMULATION_ONLY。
- 查詢結果不可直接覆寫 FiveEvidence、ThreeLens、Confidence、Risk、Routing 或 JudgeEngine 規則／門檻。
- 引擎只取得授權範圍內唯讀結果；查詢與匯出均需稽核。

## 8. 腳本藝術學院：研究與模擬

學院保持獨立，不併入 VVN01 核心裁決流程。流程：
來源收集 → 來源分級 → 案例研究 → 假設與未知標記 → 防禦性情境腳本 → 隔離模擬 → 反例與評估 → 版本化典藏。

腳本內容只用於辨識、教育、測試及防禦：
- 使用合成角色、虛構機構、保留網域及假資料。
- 以受測者收到的訊息／事件序列作為偵測輸入，測試系統是否識別操控訊號。
- 不產生可直接部署的詐騙話術、釣魚頁面、冒充流程、帳戶接管步驟或逃避偵測方法。
- 真實案例中的個資、電話、帳號、URL token、識別碼及敏感資訊先去識別化。
- 每個 scenario 必須包含來源、目的、假設、未知、預期防禦訊號、反例、風險註記、版本及 reviewer。
- 模擬結果標記 SIMULATION_ONLY，不得寫入正式已知案例或作為裁決證據。

建議學院子模組：
- Case Research & Provenance：案例來源研究。
- Script Design Studio：防禦情境腳本設計。
- Scenario Library：情境版本典藏。
- Isolated Simulation Runner：隔離模擬執行。
- Evaluation & Regression：結果評估與回歸測試。
- Research Review & Release Gate：人工審查及發布閘門。

## 9. 模擬與驗收測試矩陣

### Ingestion
- 新資料可新增；相同資料重跑不重複新增。
- 內容更新會新增版本，舊版仍可追溯。
- 來源 timeout、HTTP error、空頁、格式變更時不會清空正式資料。
- parser 對欄位缺漏、日期異常、重複內容及惡意 HTML 具安全處理。
- 多節點同時執行只產生一個有效 ingestion run。
- 來源未授權或條款不明時，connector 保持停用。

### Global query
- 依名稱、話術、語境、網域及來源查詢。
- 未驗證資料不會被標記成官方確認。
- 反證與未知資訊會一起回傳。
- 租戶／角色／用途權限有效，未授權查詢被拒絕並留下 audit。
- 版本與來源引用可追溯。

### Academy simulation
- scenario 可重現、可版本化、可追溯來源。
- 測試資料與正式資料庫隔離。
- 模擬輸出無法直接進入正式裁決或正式知識資料。
- 對八類宣導手法建立偵測測試：假網拍、假投資、ATM 解除分期、假愛情交友、猜猜我是誰、假冒機構、假求職、盜用網路帳號。
- 每類包含正例、反例、未知資訊及相似但非詐騙案例，避免過度判定。

### Integration / release
- 五證、三鏡、ScamDNA、ScamType、Reference、Unknown 僅讀取必要欄位。
- Risk / Routing / Judge 規則不因資料匯入自動改變。
- Audit/event ledger 串接 ingestion run、case version 與 simulation run。
- PostgreSQL migration、H2 測試替身、Spring Boot integration、Docker startup 皆需驗證。
- 失敗案例保留原始快照與錯誤報告。

## 10. 分階段 Gate

- G0 Source Discovery：確認網站資料介面、HTML/JSON 結構、授權／條款、robots、更新標記、分頁與來源穩定性。
- G1 Data Contract：完成 schema、狀態字典、provenance、版本及隱私政策。
- G2 Persistence：增量 Flyway migration、repository、idempotency、audit。
- G3 Connector：完成 adapter、parser、fingerprint、每日同步與錯誤隔離。
- G4 Global Query：建立授權唯讀查詢及全域索引。
- G5 Academy：建立獨立 scenario model、模擬 runner、評估與典藏。
- G6 Validation：測試資料完整性、權限、隔離、效能及回歸。
- G7 Activation：人工核准後才啟用每日排程；提供停用、重試、回滾與來源故障告警。

每個 Gate 分別記錄 Requirement、Implementation、Verification、Deployment、Runtime，不得互相推定。

## 11. 本次實際完成與未完成

完成：
- 已確認 repository vvn01cb-hub/vvn01 可讀寫，預設分支 main。
- 已確認 remediation branch HEAD 為 cc221fbf1a6e11faab14e53501e527bfb7461f75。
- 已從該 commit 建立本功能分支。
- 已查閱 165 通報迴路文件、腳本藝術學院系統指南、PDS 統一引擎登錄、PDS 整合藍圖及 CI workflow。
- 已確認學院目前只有需求／定位文件，原始碼實作與部署未獲證明。

未完成：
- 165 fraud-method 真實資料介面、授權及結構尚未確認。
- 尚未建立 migration、Java adapter、scheduler、query service 或 Academy runtime。
- 尚未匯入正式資料庫。
- 尚未啟用每日排程。
- 尚未執行模擬或測試；本文件中的測試是驗收計畫，不是通過結果。

## 12. 下一步

先完成 G0：對指定官方頁面進行唯讀來源介面查核，確認是否有正式 API 或穩定公開資料結構與擷取條件。G0 通過後，依現有 migration、repository、tenant ownership 與 audit 模式實作 G1-G3；接著建立全域查詢及學院模擬功能。不得先開啟空殼每日排程。
