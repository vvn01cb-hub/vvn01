# UDE 獨立交換核心操作、服務與維修手冊 V1.0

- 文件 ID：UDE-OPS-MANUAL-001
- 版本：1.0.0
- 狀態：SOURCE-VERIFIED DRAFT / PRODUCTION ADAPTERS INCOMPLETE
- 原始碼分支：work/pds-ude-parallel-remediation-2026-12-20
- 原始碼基準：18f0f641d219be850835be3cea3cc25fcdda7bd8
- 架構索引：[全系統架構確認與來源追溯](../../docs/architecture/PDS_ARCHITECTURE_CONFIRMATION_SOURCE_TRACE_V1.0.md)
- 治理依據：[TECGC V1.0.1](../../docs/governance/TECGC_TERMINAL_ETHICS_CREATOR_GOVERNANCE_CHARTER_V1.0.md)

> UDE 是獨立的契約驗證與受控資料交換核心。本手冊只描述目前可從原始碼證實的核心與 JSON adapter；不代表真實外部傳輸、持久化或 production handoff 已啟用。

## 1. 系統定位與邊界

UDE 負責版本化 exchange contract、envelope/schema validation、canonicalization、payload integrity、provenance assessment、scoped authorization preflight、handoff state/idempotency domain、audit/checkpoint 與 quarantine ports。

UDE 不替來源內容判定真實性，不自行建立人類核准，不自行 dispatch 外部資料，不替 VVN01 作反詐判斷，也不擁有 VVN01 案件資料庫。

## 2. 模組與資料流

```text
ExchangeEnvelope
      │
ContractRegistry / version support
      │
SchemaValidationPort
      │
ProvenanceAssessmentPort
      │
PayloadIntegrityVerificationPort
      │
ScopedApproval + AuthorizationPolicyPort
      │
ExchangePreflightResult
      │
BLOCKED / READY FOR GOVERNED NEXT STEP

HandoffIdempotencyService → HandoffIdempotencyStore (port)
HandoffGateway (port) → authenticated transport adapter (not implemented)
ExchangeAuditPort / AuditCheckpointStore / SignatureVerifier (ports)
QuarantineRepository (port)
```

ExchangePreflightService 的原始碼註解明確指出它是 read-only orchestration，不 dispatch、不 persist、不建立 approval。Preflight PASS 不代表已發生交接。

## 3. 14 個核心 Ports

| Port | 目前來源狀態 | 維修／驗收重點 |
|---|---|---|
| AuthorizationPolicyPort | DenyAllAuthorizationPolicyAdapter，預設拒絕 | trusted issuer、approver identity、scope、revocation、dual control |
| ContractRegistry | ImmutableContractRegistry 本地實作 | trusted registry source、持久化、發布治理、rollback |
| CanonicalizationPort | RFC8785 JSON adapter | 完整 vectors、cross-implementation differential、fuzz/property |
| PayloadBytesResolverPort | INTERFACE_ONLY | 安全物件解析、tenant binding、版本固定、SSRF/redirect 防護 |
| PayloadIntegrityVerificationPort | digest／resolved payload 元件 PARTIAL | 實際 bytes resolver、mutation/substitution、algorithm/profile |
| ProvenanceAssessmentPort | StructuralProvenanceAssessmentAdapter PARTIAL | 來源身份、簽章、轉換鏈與可信來源驗證 |
| ProvenanceMetadataResolverPort | INTERFACE_ONLY | 歷史 trust、revocation、registry outage |
| SchemaValidationPort | JSON Schema adapter PARTIAL | semantic/cross-field validation、schema compatibility |
| ExchangeAuditPort | INTERFACE_ONLY | durable append、transaction、tenant isolation、tamper |
| AuditCheckpointStore | INTERFACE_ONLY | 獨立持久 checkpoint、rollback/deletion detection |
| AuditCheckpointSignatureVerifier | INTERFACE_ONLY | 真實 verifier、trusted key lifecycle、rotation/revocation |
| HandoffGateway | INTERFACE_ONLY | authenticated transport、receipt、duplicate、timeout reconciliation |
| HandoffIdempotencyStore | INTERFACE_ONLY；orchestration exists | durable unique claims、atomicity、concurrency、restart |
| QuarantineRepository | INTERFACE_ONLY | durable isolated storage、custody、retention/legal hold、recovery |

## 4. 使用者／整合方操作說明

目前 repository 未找到一般使用者 Web UI 或正式外部服務端點。整合方只能依版本化 exchange contract 與核准的組合根配置使用 UDE；不得自行假設可直接呼叫某個 production endpoint。

整合前應確認：
1. producer、consumer、tenant/resource scope 與 purpose 已明確；
2. contract ID、schema version、payload digest 與 canonicalization profile 相符；
3. payload bytes 來自授權且固定版本的來源；
4. provenance、schema、integrity 狀態有可信驗證證據；
5. approval 是真實、有效、範圍吻合且可撤銷的核准；
6. recipient identity、expiry、nonce、idempotency 與 receipt 規則已建立；
7. 外部端點及資料處理已獲合法授權。

若缺少可信 authorization provider，預設 DenyAllAuthorizationPolicyAdapter 會拒絕授權；不得為了讓流程通過而移除 default-deny。

## 5. 故障狀態與安全處置

| 現象 | 已知行為／證據 | 正確處置 |
|---|---|---|
| Contract registry unavailable | Preflight 會加入 blocker 並停止 | 保持 BLOCKED，恢復 registry 後重新評估 |
| Contract unsupported | 回傳 blocker | 核對 contract ID/version，不得自動降級 |
| Exchange 尚未生效／已過期 | Preflight 產生 blocker | 核對可信時間與 envelope，不得改客戶端時間繞過 |
| Schema validation failed | blocker | 保存原始 envelope 與錯誤碼，修正 producer contract |
| Provenance 未完整 VERIFIED | blocker | 追查來源身份、鏈完整性與來源信任；結構完整不等於來源真實 |
| Payload integrity 未通過 | blocker | 核對實際 payload bytes、digest 與 immutable version |
| Authorization provider 未設定 | DenyAll adapter 拒絕 | 不得停用 default-deny；先完成身份與核准 adapter |
| Idempotency store 無決策 | service 會阻止 handoff | 保持阻擋，確認 durable store 狀態 |
| Transport timeout | production gateway 尚未建立 | 未來 adapter 必須視為 UNKNOWN，先 reconciliation 再 retry |
| Audit/checkpoint unavailable | production ports 尚未實作 | 不得宣稱 audit 完整；保留受影響操作並阻止高風險 handoff |

## 6. 維修與回復程序

1. 確認 UDE branch、commit、module、port、測試環境及工單。
2. 保存 envelope、exchangeId、contract/schema version、payload digest、provenance report、preflight result、blocker code 與 trace reference；遮罩敏感資料。
3. 判斷故障屬於 core domain、JSON adapter、port contract 或未實作 production adapter。
4. 先在 UDE 獨立修正分支處理；不得把 UDE 的資料庫、憑證或測試設定與 VVN01 共用。
5. 只修復核准範圍；不得以記憶體 fake 假冒 durable store，不得以 stub 假冒真實外部 transport。
6. 執行單元、contract、integration、concurrency、restart、fault-injection 與 security tests。
7. 由獨立 QA 檢查證據、失敗路徑及回復計畫。
8. 恢復前核對 exchange state、audit/checkpoint、idempotency claim、receipt 與未決 UNKNOWN 狀態。
9. 沒有實際 DB integration／restore evidence 前，不得標記 durable persistence 或 disaster recovery 已完成。

## 7. 已有測試與 CI

UDE remediation branch 已有 core 與 JSON adapter 測試。CI run 50609790592 對 commit 18f0f641d219be850835be3cea3cc25fcdda7bd8 完成 Java 17 core test/install 與 JSON adapter tests，結果 success。

此結果不證明 production audit、checkpoint、key custody、durable idempotency、quarantine persistence 或 handoff transport 已完成。

## 8. 外部資源與待決事項

目前未選定或建立：
- UDE 專用持久化資料庫及 schema；
- KMS/HSM 或簽章金鑰託管服務；
- 真實 authenticated handoff endpoint；
- production payload object store/resolver；
- durable quarantine storage；
- production backup/restore topology。

每項後續資源須先評估用途、必要性、階段、替代方案、費用／授權、權限與安全風險，並取得相應核准。

## 9. 狀態聲明

- 需求：APPROVED
- 架構：SOURCE-TRACED
- Core：PARTIAL / IMPLEMENTED（依模組）
- Production adapters：多數 INTERFACE_ONLY
- 驗證：指定 commit CI 通過；production readiness 未驗收
- 部署：NOT_DEPLOYED（本文件不證明部署）
- Runtime：UNKNOWN

## 10. 修訂紀錄

| 版本 | 日期 | 內容 | 狀態 |
|---|---|---|---|
| 1.0.0 | 2026-12-20 | 依 UDE core、JSON adapter、14 ports、status matrix、durable adapter plan 與 CI 建立操作及維修手冊 | SOURCE-VERIFIED DRAFT |
