# PDS 全系統測試補正、外部系統驗收與獨立整合計畫 V1.0.3

- 文件 ID：PDS-TEST-ACCEPTANCE-PLAN-001
- 版本：1.0.3
- 狀態：APPROVED PLAN / EXECUTION EVIDENCE PENDING
- 適用範圍：PDS、VVN01、UDE、UKRD、NIRA、全部登錄獨立系統、外部介面與跨平台環境
- 治理依據：TECGC V1.0.1
- 架構來源：[PDS 全系統架構確認與原始資料追溯 V1.0.1](../architecture/PDS_ARCHITECTURE_CONFIRMATION_SOURCE_TRACE_V1.0.md)

## 1. 驗收原則

1. 先確認系統責任、版本、介面、身份與資料邊界，再測試整合。
2. 不以 mock、單元測試或成功編譯冒充真實外部系統驗收。
3. 每項結果必須記錄精確分支、commit、環境、測試資料版本、執行者、測試時間、結果、log/artifact 與獨立審查。
4. 未獲授權的外部服務、帳號、正式 API、正式資料、付費資源及生產環境不得連線或修改。
5. 沒有端點、測試帳號、憑證、契約或對方授權時，先做 contract test、stub/sandbox test 與待補清單，不得猜測端點或使用真實資料。
6. 五證、三鏡、風險、信心、Routing、JudgeEngine 等核心判斷政策，不因測試需要而擅自修改；政策變更先走創造者核准及憲章變更程序。
7. 失敗採 fail-closed；未知狀態不得自動視為安全或成功。

## 2. 測試成熟度狀態

| 狀態 | 意義 |
|---|---|
| NOT_PLANNED | 尚未建立測試要求 |
| PLANNED | 已定義測試案例與驗收條件 |
| BLOCKED | 缺少契約、端點、測試環境、憑證或核准 |
| IMPLEMENTED | 測試程式已寫入 |
| EXECUTED | 已實際執行並保留輸出 |
| PASSED | 該次執行通過 |
| VERIFIED | 通過且經獨立核對，證據可追溯 |
| FAILED | 實際執行失敗 |
| WAIVED | 依法及依憲章完成明確例外核准；不得由測試作者自行豁免 |

## 3. PDS Universal-Plus 測試工作包

- 每一種來源 connector（Files／Database／API／Code／Cloud）須有唯讀、身份權限、scope、timeout、rate-limit、來源變更及錯誤測試。
- Parser／SchemaDetector：格式錯誤、超大檔、編碼、損毀、schema drift。
- Fingerprint：SHA-256 deterministic vectors、重複內容、byte-level 變更、檔案 metadata 不一致。
- Normalizer：原始值保留、時區、編碼、數字、null 與 locale。
- Classifier／Relationship：誤分類、錯誤關聯、相似名稱 false positive。
- Conflict／MissingData：來源矛盾、欄位缺漏、不得自動覆蓋。
- Version／Provenance：歷史追溯、digest、轉換鏈、rollback 與資料保全。
- Integration：UDE contract、authorization、idempotency、replay、signature、receipt 與 VVN01 handoff。
- Deterministic／AI 分離：AI 建議不可偽裝成 hash/schema 驗證或來源真實性。

## 4. VVN01 測試補正工作包

### VVN01-P0-A：決策完整性
- V-24：官方網站／App／公告等自我聲稱不得被視為來源驗證；未經獨立可信來源核對，Unknown 不得清除。
- CounterEvidence：單一自述、邀請查證或文字宣稱不得使反證充分性自動成立。
- V-26：UNKNOWN / UNVERIFIED / 非獨立來源不得在未核准政策下被當作已驗證證據計入信心。
- Routing：建立 risk × confidence × unknown coverage × counter-evidence sufficiency × governance state 的契約測試；目前 risk-only routing 行為保留，直到創造者核准新的路由政策。
- Judge：確保 AI gateway、外部模型或 Cargo 輸出不能修改 JudgeDecision；維持 adversarial isolation tests。
- 狀態：部分測試已存在；V-24 三項與 V-26 一項目前 Disabled，政策與可信來源契約是解除阻擋條件。

### VVN01-P0-B：身份、案件所有權與 API 安全
- 每個 case/event/audit/attachment/export 查詢必須綁定 authenticated principal、tenant、owner、purpose 與 resource scope。
- 跨使用者、跨租戶、跨案件、角色不足、身份撤銷、過期 session、service principal impersonation 均須 negative test。
- API route、Web route、terminal ingress、health/admin endpoint 逐一路由驗證。
- TLS、憑證到期／撤銷、proxy trust、CORS、CSRF、security headers、rate-limit 多節點行為逐項驗收。
- 狀態：目前 source audit 已確認 repository ownership / object-level authorization 缺口；不代表已發現實際入侵。

### VVN01-P0-C：資料與交易一致性
- case + event + audit 寫入的交易一致性。
- 同案件同時請求、重複提交、重放、超時後重試與多節點併發。
- migration backward compatibility、資料隔離、備份、還原、rollback 與稽核連續性。
- Docker Compose profile 與 production security configuration 必須明確驗證；未核准不得啟動正式環境。

### VVN01-P1：逐引擎測試
每個 16 個內部模組及 RiskEngine、RoutingEngine 均須有：
- 單元與邊界測試；
- 無效／惡意／超大／缺失輸入；
- 來源未知、證據衝突、否定、引用、說話者、時間及語境；
- 失敗、超時、例外與部分資料；
- 輸出 schema、provenance、trace ID、版本與權限；
- 與相鄰引擎的 contract test；
- 迴歸測試與獨立 QA。

不得把同一條 JudgmentPipeline 測試當作每個引擎都已完成獨立驗收。

## 5. UDE 測試補正工作包

### UDE-P0-A：契約與資料完整性
- 全量 RFC 8785 test vectors、cross-implementation differential、fuzz/property tests。
- canonical payload digest、payload bytes resolver、schema version、unknown field、invalid timestamp、duplicate field。
- producer identity、recipient/audience、tenant/case scope、purpose、expiry、nonce、idempotency、approval reference。
- signature validity、wrong key、revocation、rotation、expired certificate、tampered payload。

### UDE-P0-B：持久化與 audit checkpoint
- ExchangeAuditPort、AuditCheckpointStore、AuditCheckpointSignatureVerifier 的真實 DB integration tests。
- crash/restart、transaction rollback、concurrent append、tail deletion、full rollback、fork、checkpoint substitution。
- 獨立 checkpoint store/key custody；不得只用同一資料庫中的 hash chain 自我證明完整性。

### UDE-P0-C：handoff、冪等與 receipt
- 同一 idempotency key 的 sequential/concurrent duplicate。
- process restart、multi-instance、network timeout、retry、unknown outcome reconciliation。
- receiver identity、signed receipt、receipt replay、wrong audience、wrong scope、duplicate dispatch。
- 不確定結果必須先 reconcile，不得盲目重送。

### UDE-P0-D：Quarantine custody
- durable persistence、immutable custody event、tenant isolation、retention、legal hold、release approval、restore。
- 權限不足、證據篡改、錯誤釋放與維修後回復測試。

## 6. PDS／UKRD／NIRA 與其他獨立系統

| 系統 | 必要驗收 | 前置條件／阻擋 |
|---|---|---|
| PDS Governance & Orchestration | registry consistency、dependency graph、version provenance、approval state、cross-system acceptance ledger | 完整系統清冊與穩定 system IDs |
| NIRA | intent decomposition、capability discovery、authority precheck、no self-authorization、unfulfilled task detection | main 分支歷史文件需逐段追溯至 remediation branch；未找到本分支執行碼 |
| UKRD | source provenance、official-source corroboration、stale/revoked handling、refresh retry、change event audit、data correction | schema、資料來源、授權、rate limits、connector/sandbox |
| Guardian / Sentinel / DESTROYER | isolation boundaries、disablement resistance、false-positive containment、audit preservation、recovery | 獨立身份與測試環境；禁止對生產做破壞性測試 |
| Maintenance / Recovery / Monitoring / Incident Response | distinct permissions、repair/rollback、task continuity、incident evidence、independent approval | 系統 runbook、可回復測試環境與工單 |
| CIDS | phishing/domain/API/network/identity defense tests | 僅限明確授權靶場與合法測試範圍 |
| CIAPS | child-safety privacy boundaries、metadata/hash-first、access restrictions、retention and escalation | 專用受限測試資料；不得使用或展示非法影像 |
| SLS | consent、role access、accessibility、privacy、service continuity | 合成或合法授權測試資料 |
| 腳本藝術學院 | source citation、scenario provenance、simulation reproducibility、knowledge correction/versioning | 歷史部門及服務文件追溯 |
| POE | benchmark reproducibility、load/burst/backpressure、resource limits、non-regression、safe degradation | 不得更改核心判斷政策或自行部署 |

## 7. 跨系統整合驗收順序

1. **Contract freeze candidate**：確認各系統 owner、purpose、schema、version、identity、authorization、data classification。
2. **Local contract tests**：先在各系統隔離分支執行，不連接正式資料。
3. **Adapter integration**：用可控測試 adapter 驗證 schema、provenance、signature、scope、expiry、idempotency。
4. **Sandbox integration**：只有在外部系統提供正式 sandbox、測試帳號、端點、憑證及明確授權後才執行。
5. **Cross-system failure tests**：timeout、partial failure、duplicate、replay、invalid receipt、key rotation、service outage、quarantine。
6. **Independent acceptance**：由非實作者覆核測試結果、證據與風險。
7. **Controlled release proposal**：產生版本化整合提案、rollback plan、權限與風險清單；部署另行授權。

## 8. 外部系統測試資料需求清單

外部系統未提供以下資料前，測試狀態維持 BLOCKED：
- 外部系統正式名稱、owner 與技術聯絡窗口；
- sandbox／test endpoint 與 API contract；
- 測試帳號、測試角色、權限範圍及有效期；
- 憑證發放、輪替、撤銷及安全交付方式；
- 測試資料與資料處理授權；
- rate limit、費用、license、SLA、維護窗口；
- 測試允許範圍、禁止事項、資料刪除／保留規則；
- 成功／失敗回應樣本、receipt 與 reconciliation procedure。

不得在文件、issue、log 或測試報告內寫入密碼、private key、OTP、access token 或真實個人資料。

## 9. 跨平台驗收矩陣

| 平台 | 建置／啟動 | TLS／身份 | 儲存安全 | API／契約 | 故障恢復 | 狀態 |
|---|---|---|---|---|---|---|
| macOS Apple Silicon | 待執行 | 待執行 | 待執行 | 待執行 | 待執行 | JDK17、Docker Engine 已由使用者驗證；專案本機測試未證實 |
| Linux x86_64／ARM64 | 待執行 | 待執行 | 待執行 | 待執行 | 待執行 | NOT_TESTED |
| Windows | 待執行 | 待執行 | 待執行 | 待執行 | 待執行 | NOT_TESTED |
| Android | 待執行 | 待執行 | 待執行 | 待執行 | 待執行 | NOT_TESTED |
| iOS | 待執行 | 待執行 | 待執行 | 待執行 | 待執行 | NOT_TESTED |
| Cloud / container runtime | 待執行 | 待執行 | 待執行 | 待執行 | 待執行 | Docker build CI 不等於部署驗收 |

## 10. 現有 CI 證據（基準與最新分支狀態）

- VVN01 commit 36f8bed031f94f9032d2a54a25eded32bef3be92：CI run 50611103049 completed success；Maven、Gradle、BootJar、Docker build 均成功。只代表該 commit。
- UDE commit 18f0f641d219be850835be3cea3cc25fcdda7bd8：CI run 50609790592 completed success；Java17 core test/install、JSON adapter tests 成功。只代表該 commit。
- UDE 最新 remediation HEAD 1722cd1a8c9ab7cf292c0d246185bb9cb0486672：CI run 50611893788（#208）completed success，涵蓋 Java 17 core test/install 與 JSON adapter tests。
- VVN01 commit 659225d94ab7f5c724b1310bf99ff937e0b31241 的 CI run 50612929952（#144）後續被取消，因後續文件提交觸發新的 concurrency run。最新 HEAD 48a43cfba952e3e7d9022711142da0ef80222f5b 目前查無對應 push workflow run，因此最新 VVN01 HEAD 尚未取得 CI 證據。舊的 commit 36f8bed... CI success 只適用於該精確 commit。
- 後續文件提交或原始碼變更必須重新查詢對應 commit 的 CI；不得沿用舊 run 宣稱新 HEAD 通過。

## 11. 本計畫不自動授權的事項

- 建立新 repository、雲端服務、資料庫、KMS/HSM、外部帳號或付費資源；
- 連接正式 API、正式資料或未經明確授權的第三方系統；
- 合併原始分支、改變 branch protection、部署正式環境；
- 修改五證、三鏡、Confidence、Risk、Routing、JudgeEngine 核心政策；
- 自動對外提交報告或 165 通報。

## 12. 修訂紀錄

| 版本 | 日期 | 修訂內容 | 狀態 |
|---|---|---|---|
| 1.0.0 | 2026-12-20 | 建立 VVN01、UDE、PDS、UKRD、NIRA、外部系統、跨系統與跨平台測試補正及驗收順序 | APPROVED PLAN / EXECUTION EVIDENCE PENDING |
| 1.0.1 | 2026-12-20 | 加入 PDS Universal-Plus connector／parser／fingerprint／provenance 測試工作包及來源回收差異 | APPROVED PLAN / EXECUTION EVIDENCE PENDING |
| 1.0.2 | 2026-12-20 | 更新 UDE 最新 CI #208 成功與 VVN01 CI #144 待完成狀態 | APPROVED PLAN / EXECUTION EVIDENCE PENDING |
| 1.0.3 | 2026-12-20 | 更正 VVN01 CI #144 已取消、最新 HEAD 尚無 workflow run 的狀態 | APPROVED PLAN / EXECUTION EVIDENCE PENDING |\n| 1.0.4 | 2026-12-20 | 新增 UAP 一鍵金流線索掃描、易用性、無障礙、隱私及外部查證驗收工作包 | APPROVED PLAN / EXECUTION EVIDENCE PENDING |
