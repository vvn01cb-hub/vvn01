# PDS 全域引擎缺口與新增引擎登錄 V1.0

- 文件 ID：PDS-ENGINE-GAP-NEW-001
- 版本：1.0.0
- 日期：2026-12-20
- 狀態：APPROVED TO REGISTER / ARCHITECTURE ADDENDUM
- 對應主清冊：[PDS Unified System & Engine Register V1.2.1](PDS_UNIFIED_SYSTEM_ENGINE_REGISTER_V1.2.md)
- 對應分布圖：[PDS Engine Distribution Map V1.0](PDS_ENGINE_DISTRIBUTION_MAP_V1.0.md)
- 適用分支：`work/pds-vvn01-parallel-remediation-2026-12-20`
- 重要聲明：本文件登錄必要責任與新增引擎提案，不代表新引擎程式碼、資料庫、API、服務、測試、部署或 runtime 已完成。

## 1. 新增判斷原則

只有在責任邊界、輸入輸出契約、資料生命週期、權限或獨立驗收需求明確不同時，才新增獨立引擎。既有系統已承擔的職責應補強原系統，不因名稱不同而重複計數。

本次新增四個引擎登錄項目：三個獨立責任引擎，以及一個 LCExt 子引擎。這不改變 VVN01 歷史 18 引擎數，也不代表 Project Data 全域引擎總數已確定。

## 2. 新增引擎

### 2.1 TACE — Tenant Access Control Engine
- 中文名稱：租戶與案件所有權授權引擎
- Engine ID：I&A-TACE-001
- 所屬系統：Identity & Approval（I&A）
- Requirement：APPROVED
- Implementation：NOT_FOUND
- Verification：NOT_TESTED
- Deployment：NOT_DEPLOYED
- Runtime：UNKNOWN

**獨立責任**
- 驗證可信身份主體與不可變 subject ID。
- 管理 tenant membership、role、resource ownership、service identity 與授權撤銷。
- 對案件、事件、匯出、修正、保留及法律保全提供 tenant-scoped authorization decision。
- 預設拒絕跨租戶讀寫；每次決策可追溯到身份、租戶、角色、資源、目的及 policy version。
- 建立 legacy ownership reconciliation 流程；不得依 caseId、IP、channel 或請求欄位猜測既有案件所有人。

**與既有系統分工**
- I&A 擁有身份、成員、角色與核准；TACE 是其中獨立可測試的授權引擎。
- PDS 登錄資源來源與整合關係，不自行授予存取權。
- UDE 在交換前要求授權決策，不自行推定資源所有權。
- A&C 記錄授權事件；不代替授權判斷。

**新增理由／來源證據**
- VVN01 的 `CaseRepository.findById(caseId)`、`JdbcCaseRepository` 及事件查詢以 caseId 為主要查詢條件，未見 authenticated principal／tenant scope。
- `ScamInputController.getCase(caseId)` 與事件查詢未將可信身份及租戶範圍傳入 repository。
- 現有 HTTP Basic authentication 不等於 per-case ownership authorization。
- 因此這不是一般 CRUD 補丁，而是跨系統身份／資源授權責任；應由 I&A/TACE 提供正式契約。

**最低驗收**
- 同租戶允許／拒絕矩陣、跨租戶讀寫負向測試、角色與服務帳號測試。
- 身份缺失、撤銷、過期、租戶成員移除、角色變更及重播攻擊測試。
- 不可猜測回填歷史案件 owner；未確認者維持 OWNERSHIP_UNRESOLVED。
- Case、event、export、update、retention/legal-hold 各路徑均驗證 tenant scope。

### 2.2 DPEE — Data Protection & Egress Enforcement Engine
- 中文名稱：資料保護與外送管制引擎
- Engine ID：SEC-DPEE-001
- 所屬系統：獨立 Data Protection / Guardian 安全治理責任域；由 Guardian 保護，與 CIDS、A&C、I&A、LCE、UDE 協作
- Requirement：APPROVED
- Implementation：PARTIAL（只有部分遮罩與政策元件；完整引擎 NOT_FOUND）
- Verification：NOT_TESTED（既有元件測試不等於端到端外送驗收）
- Deployment：NOT_DEPLOYED
- Runtime：UNKNOWN

**獨立責任**
- 對輸入、儲存、日誌、匯出及外部傳輸執行資料分類與用途檢查。
- 依資料分類執行最小化、遮罩、欄位刪減、附件限制及安全降級。
- 外送前驗證目的、接收端點、資料分類、使用者授權、允許欄位、遮罩狀態與附件狀態。
- 未知端點、未授權目的、未遮罩敏感內容、原始附件或政策衝突時 fail closed。
- 產生不含原始敏感內容的政策決策與稽核摘要。

**不承接的責任**
- 不建立身份或租戶成員（I&A/TACE）。
- 不擁有保存／刪除／封存政策執行生命週期（LCE）。
- 不取代 A&C 的獨立稽核與保留證據責任。
- 不替代 UDE 的資料契約與受控交換。
- 不改變 VVN01 五證、三鏡、Confidence、Risk、Routing 或 Judge 判斷。

**新增理由／來源證據**
- `SensitiveInputMaskingService` 目前是啟發式遮罩，非完整 DLP。
- `ExternalDataEgressPolicy` 已存在，但目前未接入 JudgmentPipeline/CargoAiGateway 的實際外送傳輸路徑。
- `NoopCargoAiGateway` 是目前找到的具體 gateway implementation；未確認實際遠端傳輸，但也不能以此宣稱外送治理已完成。
- 現有 audit payload 遮罩與資料最小化仍有部分缺口。

**最低驗收**
- 端點 allowlist／denylist、目的缺失、身份缺失、資料分類衝突、未遮罩文字、原始附件與敏感欄位負向測試。
- 所有實際 outbound adapter 必須經 DPEE；不得存在繞過路徑。
- timeout、retry、redirect、DNS／endpoint 變更、第三方錯誤及 fail-closed 測試。
- 日誌不得記錄密碼、OTP、完整卡號、完整帳號或原始案件內容。
- 以合成資料進行端到端測試；未經核准不得啟用真實外部 AI、銀行 API 或第三方傳輸。

### 2.3 TGAE — Transaction Graph & Anomaly Engine
- 中文名稱：交易關係圖與異常分析引擎
- Engine ID：VVN01-TGAE-001
- 所屬系統：VVN01 金流分析責任域
- Requirement：APPROVED
- Implementation：NOT_FOUND
- Verification：NOT_TESTED
- Deployment：NOT_DEPLOYED
- Runtime：UNKNOWN

**獨立責任**
- 接收 PDS／UDE 提供、具來源與欄位映射資訊的正規化交易紀錄。
- 建立交易節點、付款方／收款方、帳戶別名、時間、金額、幣別與交易關係圖。
- 分析拆分交易、短時間密集轉移、退款回流、收款方變更、跨事件時間不一致與對話承諾不符等異常候選。
- 與 LCExt Context Package、FactExtraction、MoneyFlowEngine 文字線索交叉比對。
- 每個 finding 保留原始交易列 ID、來源 digest、規則版本、關聯依據、替代解釋及 UNKNOWN 狀態。

**與既有 MoneyFlowEngine 分工**
- MoneyFlowEngine 保留對話文字中的付款要求、費用升級、提款阻礙等文字線索分析。
- TGAE 專責結構化交易紀錄、交易圖與異常模式；不得把文字聲稱當成真實交易。
- PDS 負責檔案發現、唯讀匯入、解析及來源追溯；UDE 負責交易資料契約與受控交接。
- TGAE 只產生交易分析線索，不作犯罪認定、不直接修改 Risk／Routing／Judge 政策。

**新增理由／來源證據**
- 現有 `MoneyFlowEngine.analyze(String text)` 主要依文字關鍵詞產生 PAYMENT_REQUEST、FEE_ESCALATION、WITHDRAWAL_BARRIER、FINANCIAL_IDENTIFIER 等階段標籤。
- 尚未確認真實銀行對帳單匯入、交易欄位正規化、跨帳戶交易圖或異常偵測實作。
- UAP 規格已要求交易明細與對話金額、時間、收付款人、付款理由、退款承諾及條件變更交叉檢查。

**最低驗收**
- CSV／OFX／QIF 等受支援格式的欄位映射、幣別、時區、退款、轉帳、重複與缺漏測試。
- 正常交易誤報、異常漏報、拆分交易、退款回流、循環流向及多帳戶關聯測試。
- 每個異常必須回指來源交易列；資料不完整時標 UNKNOWN。
- 原始檔唯讀、digest、使用者修正可追溯；不得收集網銀密碼、OTP、PIN 或完整卡片安全資料。
- 不自動付款、轉帳、凍結、退款或提交外部通報。

### 2.4 SDLU — Semantic Discovery & Lexicon Update Engine
- 中文名稱：語義探索與詞庫更新子引擎
- Engine ID：LCExt-SDLU-001
- 所屬系統：Language & Context Engine（LCExt）
- 層級：LCExt 內部獨立測試子引擎，不是新的獨立系統
- Requirement：APPROVED
- Implementation：NOT_FOUND
- Verification：NOT_TESTED
- Deployment：NOT_DEPLOYED
- Runtime：UNKNOWN

**獨立責任**
- 依核准來源清單排程搜尋與取得合法可用的公開／授權資料。
- 偵測 OOV、新詞、同義變體、諧音、縮寫、語義漂移、委婉語與混淆表達候選。
- 將候選詞放回上下文、時間、角色、地區及領域中比較，保留反例與歧義。
- 記錄來源權利、抓取時間、digest、詞庫版本、審查者與候選狀態。
- 提交人工審查、回歸測試、核准發布及回滾流程。

**權限限制**
- LCExt 是正式詞庫唯一治理者；其他引擎不得自行發布或覆寫正式詞條。
- SDLU 可以搜尋、抽取、聚類及建立待審候選，不可自行把候選升級成正式詞條。
- 不得無限制爬取、繞過存取控制、違反授權或把未核實社群傳聞當成官方事實。
- 詞句本身不直接成為證據，不得僅因方言、錯字、語氣或表達習慣推斷個人可信度。

**新增理由**
- LCExt 架構已定義自動搜尋、候選挖掘、語境聚類、來源交叉查核、人工審查及版本發布，但目前獨立 Engine、資料庫與工作流均未找到。
- 將此流程登錄為 LCExt 子引擎，可使來源權利、候選更新、反例與版本回放有獨立測試責任，不需再建立第二套詞庫系統。

## 3. 不新增為獨立引擎的項目

| 項目 | 正確歸屬 | 判斷 |
|---|---|---|
| Case Context Graph / Case Narrative | LCExt | 已是 LCExt 核心架構責任；補實作，不另造 CaseContextGraphEngine |
| Keyword / Quote / Phrase Lexicon | LCExt | 統一詞庫治理；KeywordEngine 只查詢核准版本 |
| Engine Verification / Stress / Integration Acceptance | ESIVS | 已有獨立驗證系統規格及測試範圍，不另造重複驗證引擎 |
| Engine Registry / Capability Discovery | PDS + NIRA | PDS 維護來源與系統登錄；NIRA 做能力匹配；EDR 不另列獨立呼叫引擎 |
| Data Lifecycle / Retention / Archive | LCE | 原有 Lifecycle Engine／DLG 責任，不重複建立 |
| Zero Trust Identity / Key Management | I&A / KMS-KV | 原有身份與金鑰責任，補齊實作及契約 |
| Independent Audit / Evidence Packaging | A&C / EAE | 保留既有稽核與外部稽核證據責任，不重複建引擎 |
| Authorized Red Team | SRTD | 保留為獨立測試責任域；ESIVS 的一般驗收不等於紅隊測試 |

## 4. 原始 Master Registry 名稱保留與去重

原始 `PDS_UNIVERSAL_ENGINE_MASTER_REGISTRY_V1.0.md`（commit `a9bed3e751acfb53dbbca68734ee08600d94cd68`）列出的 AIMG、SRTD、BCDR、DLG、ZTIA、KMS、IAG、ADR、SRA、EAE 等名稱不得因整合清冊簡化而遺失。它們應保留為系統、責任域或既有能力的 canonical alias，經來源追溯後再判定是否為獨立引擎；不得直接全部計入引擎數。

## 5. 全域計數規則

- VVN01 歷史具名引擎仍為 18；TGAE 是新登錄候選，未實作前不計入「已實作引擎」。
- PDS 16 個核心模組仍以模組計數。
- NIRA 10 項能力仍以協調能力計數。
- UDE 14 個 Ports 仍以契約邊界計數。
- LCExt SDLU 是子引擎，需與獨立系統級引擎分開統計。
- TACE、DPEE、TGAE、SDLU 是本次新增登錄項目；其實作狀態不可因文件建立而變更。
- 全 Project Data 生態系統總數仍為 UNKNOWN / NEEDS_SOURCE_RECONCILIATION，直到所有歷史 Project Data、封存 ZIP、原始 registry、各系統 source repository 均完成去重與版本追溯。

## 6. 變更紀錄

| 版本 | 日期 | 變更 | 狀態 |
|---|---|---|---|
| 1.0.0 | 2026-12-20 | 新增 TACE、DPEE、TGAE 三個獨立責任引擎及 LCExt-SDLU 子引擎；明確列出不應重複新增的責任與原始 Master Registry 名稱保留規則 | APPROVED TO REGISTER / ARCHITECTURE ONLY |
