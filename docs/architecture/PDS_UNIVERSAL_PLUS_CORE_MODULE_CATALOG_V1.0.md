# PDS Universal-Plus 核心模組目錄 V1.0

- 文件 ID：PDS-UNIVERSAL-CORE-CATALOG-001
- 版本：1.0.0
- 狀態：USER-APPROVED ARCHITECTURE BASELINE / IMPLEMENTATION NOT VERIFIED
- 原始依據：使用者先前確認的 PDS 1.0 Universal-Plus 架構決策
- 整合方向：PDS → UDE → VVN01
- 治理依據：TECGC V1.0.1

## 1. PDS 系統定位

Project Data Scanner（PDS）是 Universal-Plus 通用資料發現、掃描、解析、正規化、分類、關聯、衝突、版本、來源追溯與整合治理平台。資料來源包含 Files、Database、API、Code、Cloud，兼顧結構化與非結構化資料。

PDS 核心採模組化單體（Modular Monolith）、Adapter + Domain Pack。核心保持來源與領域中立；Anti-Scam 是優先領域包，不得把 VVN01 專業判斷權併入 PDS 核心。

## 2. 已確認技術與安全基線

| 項目 | 核心決策 | 狀態 |
|---|---|---|
| Language | Java 17+ | 架構決策 |
| Framework | Spring Boot | 架構決策 |
| Build | Gradle | 架構決策 |
| Database | PostgreSQL | 目標技術決策；未代表已建立 DB |
| Architecture | Modular Monolith | 架構決策 |
| Extension | Adapter + Domain Pack | 架構決策 |
| Access mode | Read-only source discovery and intake by default | 架構決策 |
| First domain | Anti-Scam | 領域優先順序 |
| Data preservation | Preserve originals, version history, conflicts and provenance | 不可違反要求 |

以上是已確認架構選擇，不是本分支已完成程式實作或部署的證據。

## 3. 核心模組與 package 分布

| 模組 | Package baseline | 主要責任 | 輸入／輸出邊界 |
|---|---|---|---|
| Core | com.pds.core | 通用模型、共用契約、掃描工作上下文、模組邊界 | 不綁定單一來源或專業領域 |
| Discovery | com.pds.discovery | 專案、來源、檔案、資料庫、API、程式碼及雲端資產發現 | 產生來源候選與發現紀錄 |
| Connectors | com.pds.connector | 各資料來源 adapter、連線能力與來源專屬讀取 | 預設唯讀；權限限定 |
| Ingestion | com.pds.ingestion | 掃描任務接收、排程、批次與來源資料攝取 | 保存來源識別與原始引用 |
| Parser | com.pds.parser | 格式解析、內容抽取、schema detection | 原始內容與解析結果分離 |
| Fingerprint | com.pds.fingerprint | SHA-256／檔案指紋、內容 digest、重複辨識 | 不以 digest 取代來源真實性 |
| Normalizer | com.pds.normalizer | 欄位、格式、編碼、時間與結構正規化 | 原始值必須可追溯 |
| Classifier | com.pds.classifier | 資料類型、來源類別與領域分類 | 分類是標籤，不是事實裁決 |
| Relationship | com.pds.relationship | 資料、檔案、版本、來源及實體關係 | 保留關係依據與信心 |
| Conflict | com.pds.conflict | 衝突偵測、差異比較、矛盾與缺漏標記 | 不得自動覆蓋衝突來源 |
| Version | com.pds.version | 版本、變更、歷史快照與 supersedes | 不得靜默覆寫歷史 |
| Provenance | com.pds.provenance | 來源、擷取方法、時間、digest、轉換鏈與證據追溯 | 每個衍生資料可回溯原始來源 |
| Integration | com.pds.integration | 與 UDE、VVN01 及其他 domain pack 的受控交接 | 必須走版本化契約與核准 |
| Security | com.pds.security | 身分、權限、來源隔離、秘密保護與安全政策介面 | 最小權限、預設拒絕 |
| Reporting | com.pds.reporting | 掃描結果、差異、未知、衝突、版本與驗收報告 | 不把掃描報告冒充司法判斷 |
| Anti-Scam Domain Pack | com.pds.domain.antiscam | 防詐領域映射、反詐資料分類、來源與案件交接適配 | 不取代 VVN01 五證、三鏡、Risk、Routing、Judge |

## 4. 具體能力／元件索引

以下是上述模組內的候選元件名稱；實際 class/interface 名稱須在 PDS 原始碼可用後確認，不得因本清單存在就聲稱 Java 類別已建立：

- Discovery：ProjectDiscovery、SourceRegistry、ConnectorManager、ArchiveScanner。
- Ingestion：IngestionEngine。
- Parser：ContentParser、SchemaDetector。
- Fingerprint：FileFingerprint、FingerprintEngine（SHA-256）。
- Normalizer：DataNormalizer。
- Classifier：DataClassifier。
- Relationship：RelationshipEngine。
- Conflict：ConflictDetector、MissingDataDetector。
- Provenance：SourceTraceEngine。
- Version：VersionEngine。
- Integration：IntegrationEngine。
- Reporting：ScanReportEngine。

## 5. 主要資料流程

```text
ProjectDiscovery
      ↓
SourceRegistry
      ↓
ConnectorManager
      ↓
IngestionEngine
      ↓
ContentParser + SchemaDetector
      ↓
FileFingerprint / SHA-256
      ↓
DataNormalizer
      ↓
Intelligence Modules
  ├─ DataClassifier
  ├─ RelationshipEngine
  ├─ ConflictDetector
  ├─ MissingDataDetector
  ├─ VersionEngine
  └─ SourceTraceEngine / Provenance
      ↓
IntegrationEngine
      ↓
Human Approval / UDE Contract Gate
      ↓
Domain Pack Adapter
      ↓
Reporting / Acceptance Ledger
```

PDS 不得因發現或解析成功就自動向 VVN01 注入正式證據。原始資料先保全、版本化、指紋化及追溯；跨系統傳遞經 UDE 契約、來源、權限與完整性驗證；進入 VVN01 的證據資格與判斷由 VVN01 自身政策及人工治理決定。

## 6. Deterministic Engine 與 AI Analysis Engine

- Deterministic Engine：格式解析、hash/fingerprint、schema validation、normalization、version diff、明確規則分類及契約檢查。
- AI Analysis Engine：語意理解、摘要、候選關聯、模糊內容解讀與分析建議。
- AI 結果必須標示模型／版本、輸入來源、方法、限制、信心與未知；不得覆寫原始資料、偽裝 deterministic verification 或自行批准整合。
- 兩類引擎輸出必須分開保存，並保留 provenance。

## 7. 整合方向與權限邊界

**PDS → UDE → VVN01** 是資料治理與專業分析的標準方向：

1. PDS 發現、攝取、解析、正規化、指紋化、分類、關聯、衝突與來源追溯。
2. UDE 驗證契約、schema、provenance、payload integrity、authorization、trust state 與交接條件。
3. VVN01 依自身五證、三鏡、風險、信心、路由與 JudgeEngine 規則處理已核准輸入。
4. 回饋與修正以新版本／新事件記錄，不覆寫原始資料。

NIRA 可協調能力發現與任務分解，但不能授權高風險行動、替專業引擎下結論或跳過 UDE／人工核准。

## 8. 測試與驗收

- 各 connector 的唯讀、權限、timeout、rate limit、來源變更與失敗處理。
- Parser／SchemaDetector 的格式錯誤、超大檔、編碼、損毀與 schema drift。
- Fingerprint SHA-256 的重複、內容變更、大小寫與 byte-level determinism。
- Normalizer 原始值保留、時區、數字、編碼與 null handling。
- Classifier／Relationship 的誤分類、錯誤關聯、相似名稱與 false positive。
- Conflict／MissingData 的差異偵測、來源衝突及不得自動覆蓋。
- Version／Provenance 的歷史追溯、digest、轉換鏈與 rollback。
- Integration／UDE 的 schema、authorization、idempotency、replay、signature 與 receipt。
- Human approval、拒絕、撤銷、未知及部分完成的 fail-closed 行為。
- Deterministic 與 AI output isolation、prompt injection、data poisoning、模型更換與 regression。

## 9. 現況

- Requirement：USER-APPROVED ARCHITECTURE
- Implementation：本次 remediation branch 未找到 PDS Java module source tree
- Verification：NOT_TESTED
- Deployment：NOT_DEPLOYED
- Runtime：UNKNOWN
- Source recovery：需繼續對照 main 歷史文件及原始 Project Data

## 10. 修訂紀錄

| 版本 | 日期 | 內容 | 狀態 |
|---|---|---|---|
| 1.0.0 | 2026-12-20 | 整理使用者確認的 PDS Universal-Plus 技術基線、16 個核心模組、能力索引、資料流程、唯讀及 PDS→UDE→VVN01 邊界 | USER-APPROVED ARCHITECTURE |
