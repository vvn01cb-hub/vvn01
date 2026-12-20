# PDS 語言語境資料庫與詞彙詞句治理架構 V1.0

- 文件 ID：PDS-LCDB-ARCH-001
- 版本：1.0.0
- 日期：2026-12-20
- 要求狀態：REQUESTED / ARCHITECTURE BASELINE
- 實作狀態：NOT_FOUND（尚未找到獨立 Engine、資料庫 Schema 或正式語料庫）
- 驗證狀態：NOT_TESTED
- 部署狀態：NOT_DEPLOYED
- Runtime：UNKNOWN
- 系統邊界：PDS 治理下的獨立 Language & Context Engine（LCExt）與獨立語境資料庫
- 整合對象：UAP、NIRA、VVN01、UDE、FiveEvidence、ThreeLens、ScamDna、FactExtraction、Keyword、MoneyFlow、UKRD
- 來源依據：既有 Language & Context 系統責任登錄；既有 LCD-01–12 架構要求；本輪使用者要求強化語境資料庫、收錄案件來源的語境／語調／語言／習慣用語，並整合詞彙詞句制定。
- 本文件是架構與治理規格，不代表資料庫、爬取器、語料、模型或服務已建立。

## 1. 目的與設計原則

建立一套可追溯、可版本化、可隔離、可供多系統受控使用的語言語境資料能力，使系統能理解「同一句話在不同說話者、對象、時間、文化、案件階段及上下文中可能有不同含義」，並讓使用者介面使用一致、清楚、符合對象的詞彙與句型。

核心原則：
1. 原文優先：原始文字／逐字稿唯讀保存；正規化、翻譯、摘要與推論另存，不覆蓋原文。
2. 語境不等於事實：語氣、用詞、習慣表達、情緒詞或模型推論不得單獨成為犯罪事實、人格診斷、意圖定論或證據。
3. 來源可追溯：每筆語料、詞彙、句型、標註、修訂均須連回來源、取得方式、授權／合法依據、版本與審查紀錄。
4. 不確定即 UNKNOWN：上下文不足、說話者不明、反諷不明或翻譯歧義時，明確保留 UNKNOWN／AMBIGUOUS。
5. 人工可覆核：重要標註須可檢視、修正、提出異議及回復版本。
6. 最小化與隔離：只收集必要內容；案件資料、公開語料、使用者偏好資料分區保存，不任意混用。
7. 不作人格標籤：不依語言推斷使用者智力、人格、精神狀態、可信度或犯罪傾向。
8. 不改寫裁決：LCExt 只提供帶來源與限制的語境註記；不得直接修改五證、風險、信心、路由或 JudgeEngine 結果。

## 2. 系統位置與資料流

```text
使用者／案件來源／公開且合法取得的語料
                |
        Source & Consent Gate
                |
     原文唯讀保存 + Provenance
                |
        Language & Context Engine
                |
  +-------------+--------------------+
  |             |                    |
語言辨識      語義／語用分析       語境標註
  |             |                    |
  +------ 詞彙／詞句知識庫 -----------+
                |
        Reviewed Context Package
                |
       UDE 契約／權限／稽核
                |
   +------------+----------------------+
   |            |           |          |
  UAP          NIRA       VVN01       PDS
白話用語      任務理解    五證三鏡    索引追溯
                           |
              Risk / Routing / Judge
              （既有權限與規則不變）
```

LCExt 是獨立責任系統，不是 UAP 內部的詞典，也不是 VVN01 的裁決引擎。UAP 可呼叫經審查的詞彙與白話句型；VVN01 可取得語境標註與原文引用；NIRA 可用於意圖理解與任務拆解；所有跨系統交換必須經 UDE 的版本化契約、身份、授權、來源及稽核控制。

## 3. 核心資料域與子模組

| 模組 | 職責 | 主要輸出 |
|---|---|---|
| Language Registry | 語言、書寫系統、地區變體、方言／俗語標記 | languageTag、locale、variant |
| Semantic Registry | 詞義、同義、近義、多義、上下位概念 | sense、synonym、ambiguity |
| Context Registry | 對話前後文、案件階段、場景、溝通目的 | contextWindow、domain、stage |
| Negation & Modality | 否定、可能、假設、條件、程度、時間性 | polarity、modality、certainty |
| Quotation & Attribution | 引述、轉述、傳聞、引用來源及說話者歸屬 | quoteSpan、attributedSpeaker |
| Speaker & Role | 說話者角色、訊息對象、角色切換 | speakerRef、role、recipient |
| Intent & Speech Act | 詢問、命令、承諾、威脅、請求、拒絕、誘導等語用功能 | speechAct、intentHypothesis |
| Tone & Discourse | 語調線索、標點、重複、停頓標記、話輪、語篇結構 | toneCue、discourseMarker |
| Cultural & Regional Context | 地區慣用語、文化脈絡、社群用語及時代差異 | region、cultureNote、timeBound |
| Temporal Context | 詞義、俗語、詐騙話術的出現與失效時間 | validFrom、validTo |
| Domain Registry | 金融、銀行、電商、投資、通訊、法律、社群等領域詞彙 | domainTerm、domainRule |
| Provenance & Rights | 來源、授權、取得時間、使用限制、保存期限 | sourceRef、rightsStatus |
| Annotation & Review | 標註者、審查者、分歧、信心與更正 | annotation、review、dispute |
| Lexicon & Phrase Governance | 標準詞彙、同義映射、白話解釋、句型範本及禁用表述 | canonicalTerm、phraseTemplate |
| Bias & Quality Evaluation | 偏差、歧義、誤標、跨語言品質與回歸測試 | qualityReport、biasFinding |

## 4. 案件來源語料收錄規格

### 4.1 可收錄來源類型

- 經合法取得且可使用的判決書、官方公告、政府／司法機關公開資料。
- 經授權或有適當法律依據取得的案件對話、訊息、通話逐字稿及文件。
- 使用者為特定案件主動提供、且已完成用途告知與權限檢查的材料。
- 合法授權的新聞、研究、學術文獻、公開案例與專業詞彙資料。
- 使用者自願提供的個人詞彙偏好或介面用語設定；必須與案件語料分離。

不得因資料可在網路上看到，就推定可任意大量擷取、永久保存、訓練或再散布。來源必須記錄授權／法律依據、使用範圍、限制與刪除要求；權利不明時不得納入訓練語料，最多列為待核來源並限制存取。

### 4.2 收錄與處理流程

1. 來源登錄：來源類型、URL／文件識別碼、取得時間、發布時間、權利狀態及取得方式。
2. 安全檢查：惡意檔案、個資、敏感資料及不適合收錄內容檢查。
3. 原文保全：原始檔／原始文字唯讀保存，計算雜湊並記錄版本。
4. 去識別化：對非必要姓名、帳號、電話、地址、識別碼及第三人資訊遮罩；保留案件關聯需使用受控 pseudonymous ID。
5. 分段與標註：句子、話輪、引用範圍、說話者角色、時間及上下文窗口。
6. 雙層標註：機器提出候選標籤；人工審查確認、修正或標 UNKNOWN。
7. 品質審查：抽樣複核、標註者一致性、來源偏差與反例測試。
8. 版本發布：產生不可混淆的語料版本、詞彙版本、規則版本及變更摘要。
9. 權利與生命週期：到期檢查、撤回、刪除、法律保全及使用限制同步。
10. 下游發布：只透過 UDE 發布經審查且符合用途的 Context Package。

### 4.3 語料分區

- PUBLIC_CORPUS：合法公開且授權用途明確的語料。
- CASE_RESTRICTED：案件專用資料，只對該案件授權角色可見。
- USER_PREFERENCE：使用者自願提供的介面語言偏好，不與其他使用者共享。
- RESEARCH_RESTRICTED：研究／授權資料，依授權限制使用。
- QUARANTINED：權利、來源、個資或完整性有疑義，禁止下游使用。

禁止把 CASE_RESTRICTED 或 USER_PREFERENCE 自動併入公共詞庫、跨使用者個人化或通用模型訓練。

## 5. 語境、語調與習慣用語標註

每個語言片段至少記錄：
- 原文片段與字元位置／時間戳；
- languageTag、地區變體、語域（正式、口語、網路用語等）；
- speakerRef、speakerRole、recipientRole（未知時為 UNKNOWN）；
- contextWindowRef、案件階段、溝通場景；
- 詞義候選、語用功能、否定／假設／條件／引用狀態；
- 語調線索（文字可觀察線索，例如重複、標點、語助詞、明示語氣詞）；
- 習慣用語候選、同義／變體及有效時間；
- annotationMethod（人工／模型／混合）、reviewStatus、confidence；
- sourceRef、rightsStatus、corpusVersion、ruleVersion。

語調分析以可觀察文字特徵為限；不得從純文字宣稱已準確辨識聲音情緒。若未取得合法音訊及必要同意，不建立聲紋、身份辨識或生物特徵資料。即使有音訊，語音特徵也不得單獨作為說話者身份或心理狀態的確證。

## 6. 詞彙與詞句制定治理

建立四層詞彙／句型資產：

1. **原始表達（Observed Expression）**：案件來源實際出現的原詞、俗語、錯字、縮寫、諧音、表情符號及上下文。不可被標準詞覆蓋。
2. **標準詞彙（Canonical Term）**：經審查的統一名稱、定義、領域、同義詞、反義詞、易混淆詞、適用期間及來源。
3. **白話解釋（Plain-language Definition）**：向一般使用者解釋的文字，須簡潔、不帶未證實指控。
4. **受控句型（Approved Phrase Template）**：供 UAP／報告使用的說明句、提問句、警示句與查證指引；須標記受眾、用途、語氣、版本及禁用條件。

制定規則：
- 來源原句、標準詞、白話解釋、系統生成句必須清楚區分。
- 句型不得將「可能」「疑似」「有人聲稱」改寫成「已證實」。
- 不把「未回覆」「語氣強烈」「用詞不標準」當成有罪、欺騙或不可信的證據。
- 否定、反問、引用、玩笑、反諷、轉述及條件句必須保留標記。
- 每個標準詞／句型須有定義、適用場景、反例、來源、版本、審查者及有效期間。
- 模型可提出新詞與候選句型，但不得自行發布到正式詞庫。
- 詞彙變更不得追溯性改寫已封存案件原文或舊版報告；新版本須能重現舊版分析。

### 6.1 詞彙資料模型（概念）

```text
LexiconEntry
  termId
  canonicalTerm
  observedForms[]
  languageTag / locale / domain
  definitions[]
  plainLanguageDefinition
  synonyms[] / confusables[] / antonyms[]
  usageExamples[] / counterExamples[]
  validFrom / validTo
  sourceRefs[]
  rightsStatus
  annotationStatus / reviewStatus
  confidence / uncertainty
  corpusVersion / lexiconVersion
  createdAt / updatedAt / approvedBy
```

### 6.2 句型資料模型（概念）

```text
PhraseTemplate
  phraseId
  purpose
  audience
  languageTag / locale
  tone (neutral / supportive / cautionary / formal)
  templateText
  requiredVariables[]
  prohibitedClaims[]
  contextConditions[]
  sourceRefs[]
  version / status
  reviewer / approvedAt
```

## 7. 與 UAP 的操作整合

UAP 透過 Language & Context API 取得：
- 一般使用者可理解的詞彙解釋；
- 專業詞彙與白話詞彙的切換；
- 使用者主動選擇的繁體中文／其他語言、字體與提示偏好；
- 案件用語的上下文說明及引用來源；
- 依案件狀態選擇合適的中性句型；
- 對歧義或資料不足的提示。

UAP 不可把使用者的語言習慣當成能力缺陷。介面應提供簡易／進階說明、逐步提示、範例、可撤銷修正、欄位解釋及一致的狀態詞彙。不得因使用者語言、方言、錯字或非母語表達而降低其陳述可信度。

## 8. 與 VVN01 分析引擎整合

- InputCenter → LCExt：建立語言、說話者、引用、否定、語境候選標註。
- LCExt → FactExtractionEngine：提供可追溯的句段／說話者／事件候選。
- LCExt → FiveEvidenceEngine：只提供原文定位、詞義候選及語境註記，不自行創造支持證據。
- LCExt → ThreeLensEngine：提供上下文與語用線索，不做人格診斷或意圖定論。
- LCExt → ScamDnaEngine／KeywordEngine：提供經版本化的詞彙變體與語境限定，避免只靠關鍵字。
- LCExt → MoneyFlowEngine：協助辨識金融俗語、交易描述與模糊表達；不得代替交易明細或銀行資料。
- UnknownEngine：承接語境不足、說話者未知、來源不明、語義衝突。
- CounterEvidenceEngine：保留反例、其他可能解釋與語義歧義。
- Confidence／Risk／Routing／Judge：維持既有正式權限與政策；LCExt 不可直接寫入其分數、閾值或裁決。

## 9. 品質、偏差與安全驗收

最低驗收集合：
- 否定、雙重否定、假設、條件、引用、轉述、反問、反諷、玩笑、錯字、諧音、縮寫及多義詞測試。
- 繁體中文、簡體中文、台灣常用語、跨地區變體及混合語言測試。
- 同一詞在不同案件階段、角色及時間的語義差異測試。
- 不同說話者角色混淆、引用歸屬錯誤及上下文截斷測試。
- 同義詞／近義詞誤合併、舊詞失效、詐騙話術改版及新詞偵測測試。
- 來源權利、個資遮罩、撤回、刪除、隔離及權限測試。
- 模型標註與人工標註差異、跨地區／語言偏差及公平性測試。
- 版本回放：同一案件使用指定 corpus／lexicon／rule 版本必須可重現。
- 下游不可把語境推論轉成已驗證證據或直接改變裁決。

發布門檻：來源及權利狀態明確、原文可追溯、重要標註經審查、反例與歧義測試通過、偏差審查完成、版本封存、獨立 QA 核准及必要人類核准。

## 10. 隱私、權利與保留

- 只收錄任務必要語料，依案件／使用者／公開語料分區。
- 案件資料預設限制於案件目的與授權角色；不得跨案件搜尋或訓練，除非有明確合法依據與核准。
- 對外報告預設不輸出非必要個資、第三人資訊或可識別習慣語料。
- 依來源授權、適用法律及資料保存政策處理存取、更正、撤回、刪除與法律保全。
- 來源不明、權利不明、疑似外洩或未經授權的私人訊息進入 QUARANTINED。
- 所有查詢、標註、匯出、修訂與刪除均須有身份、目的、範圍及稽核紀錄。

## 11. 狀態與待辦

| 項目 | Requirement | Implementation | Verification | Deployment | Runtime |
|---|---|---|---|---|---|
| Language & Context Engine | APPROVED / NEEDS_DEFINITION | NOT_FOUND | NOT_TESTED | NOT_DEPLOYED | UNKNOWN |
| 語境資料庫 Schema | REQUESTED | NOT_FOUND | NOT_TESTED | NOT_DEPLOYED | UNKNOWN |
| 語料收錄／來源權利流程 | REQUESTED | NOT_FOUND | NOT_TESTED | NOT_DEPLOYED | UNKNOWN |
| 語境標註與審查工作流 | REQUESTED | NOT_FOUND | NOT_TESTED | NOT_DEPLOYED | UNKNOWN |
| 詞彙／句型治理庫 | REQUESTED | NOT_FOUND | NOT_TESTED | NOT_DEPLOYED | UNKNOWN |
| UAP 語言整合 | REQUESTED | NOT_FOUND | NOT_TESTED | NOT_DEPLOYED | UNKNOWN |
| VVN01 語境契約整合 | REQUESTED | NOT_FOUND | NOT_TESTED | NOT_DEPLOYED | UNKNOWN |

### 實作分階段建議

- Phase 0：回收原始 Project Data，確認既有 LCD-01–12、術語與歷史語料需求；不得用新設計取代舊資料。
- Phase 1：建立語料權利登錄、不可變原文與版本化詞彙／句型 Schema。
- Phase 2：建立繁體中文語境標註與人工審查工具，先支援引用、否定、說話者、時間、領域與語氣線索。
- Phase 3：以 UDE 契約向 UAP 提供已審查詞彙與白話句型。
- Phase 4：以唯讀、非裁決 Context Package 整合 VVN01，執行回歸與偏差驗收。
- Phase 5：擴展多語、方言、金融與詐騙領域詞庫；每次擴充需來源與品質驗收。

## 12. 修訂紀錄

| 版本 | 日期 | 內容 | 證據／來源 | 狀態 |
|---|---|---|---|---|
| 1.0.0 | 2026-12-20 | 建立獨立語言語境系統、資料域、案件語料收錄、語境／語調／習慣用語標註、詞彙與句型治理、UAP／VVN01整合及驗收規格 | 既有 Language & Context 架構登錄與 LCD-01–12；本輪使用者需求 | ARCHITECTURE BASELINE / NOT IMPLEMENTED |
