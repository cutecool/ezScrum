# ezScrum Release Notes

## v1.8.0 (2026-12-12)

`ezScrum v1.8.0` 是全面脫離舊 Mantis / XML Workspace、原生支援 **JDK 8 + MySQL 8** 的正式里程碑版本，涵蓋資料存取安全重構、查詢效能大幅優化、現代瀏覽器圖表支援，以及全新的跨平台自動化部署打包機制。

---

### 一、架構與安全性升級
- **完整支援 JDK 8 與 MySQL 8**：
  - 升級 MySQL Connector/J 8.0.33，修正 MySQL 8 嚴格模式（`STRICT_TRANS_TABLES`）與 SQL 條件優先序問題。
  - `initial_function.sql` 四支 `nextval_*` 函式補齊 `DETERMINISTIC` 宣告（`DETERMINISTIC MODIFIES SQL DATA`），在 MySQL 8 預設開啟 binlog 且 `log_bin_trust_function_creators = 0` 下即可正常建立，不再觸發 Error 1418。
  - 設定 Jetty Jasper `AntCompiler` 使用 Java 8 `source/target`，並新增 `JspClasspathListener` 自動解碼編譯 classpath 的 `%20` 路徑，徹底解決安裝於含空格目錄（如 `C:\Program Files\ezScrum`）時 JSP 全面回傳 HTTP 500 的問題。
  - `MySQLControl` 新增 `ServerUrl` 支援 `host:port` 格式（預設維持 3306）。
- **全面參數化查詢（`PreparedStatement`）與連線池安全**：
  - 所有 DAO 層全面改用參數化 `PreparedStatement` 並停用 `allowMultiQueries`，徹底防範 SQL Injection。
  - 改為單次操作借還連線池連線，修正多執行緒競態條件與連線洩漏問題。
  - `SequenceDao` 以交易內 `SELECT ... FOR UPDATE` 取代舊 MySQL Stored Function，簡化資料庫權限需求並提升並發一致性。
  - Project / Account CRUD 操作全面納入原子交易管理。
- **密碼加密升級**：
  - 導入加鹽 **PBKDF2-HMAC-SHA256** 密碼雜湊（`EncryptUtil`），並支援舊 MD5 密碼登入時透明自動升級。
- **移除運作路徑中的舊 Mantis / JCIS XML 依賴**：
  - 全面以 MySQL 資料表儲存專案、角色、Story、Task、History 與附件（`LONGBLOB`）。
  - 過濾系統保留專案不顯示於一般專案列表，並修正孤兒帳號於 `HistoryObject.getHandlerDescription()` 造成之 NPE。

---

### 二、效能大幅優化
- **22 組資料庫次要與唯一索引**：
  - 於新裝基準 Schema（`initial_bk.sql`）與 `ezScrumMigrationTool` Liquibase changelog 全面補齊 `story`、`task`、`sprint`、`history`、`attach_file`、`tag`、`issue_partner_relation`、`project_role` 等關鍵查詢索引。
  - 停用 c3p0 `testConnectionOnCheckout` 避免每筆查詢額外送出 `SELECT 1`。
  - 實測 Sprint 看板載入時間由 **7～12 秒大幅降至 57～101 毫秒**（提速超過 **100 倍**）。
- **附件查詢與下載記憶體優化**：
  - `AttachFileDao` 列表與中繼資料查詢明確排除 `LONGBLOB content` 欄位，避免瀏覽 Story/Task 列表時載入大量二進位檔。
  - `FileDownloadAction` 改以 `ByteArrayStreamInfo` 直接串流下載資料庫附件，不再落地產生暫存檔。
- **Product Backlog 批次查詢優化（消除 N+1 查詢瓶頸）**：
  - 於 `TagDao` 與 `AttachFileDao` 新增依專案批次分組查詢，讓 `Translation.translateStoriesToJson` 載入數千筆 Story 時從上萬次逐筆 SQL 降為固定 2 次批次查詢，並修正 `sprint_id` 為 `NULL` 時 auto-unboxing NPE 與附件連結誤取 `storyId` 的問題。

---

### 三、UI / UX 與功能修正
- **全新 HTML5 SVG 互動式 Burndown Chart**：
  - 以零外部依賴的 HTML5 SVG 元件（`ezScrum.BurndownSvgChart`）全面取代已隨 Adobe Flash 淘汰失效的 ExtJS 3 `linechart`。
  - 涵蓋 **Story Burndown Chart**、**Task Burndown Chart** 與 **Release Story Counts Burndown Chart**，支援自動刻度、未來日期斷點、視窗縮放重繪與滑鼠懸停數值提示框。
- **Task 工時與點數顯示最佳化**：
  - 完整支援小數工時（`double`），並於顯示時自動省略整數多餘的 `.0`（例如 `5.0` 顯示為 `5`，`5.5` 保留 `5.5`），涵蓋 TaskBoard 卡片、Sprint Backlog 樹狀表、編輯視窗與 Project Summary。
- **TaskBoard 與 Task 選單修正**：
  - 修正 TaskBoard「Sprint Information」的 Handler 下拉選單誤輸出整段 `AccountObject` JSON 字串的問題，改為正確顯示帳號名稱並保留 `ALL` 置頂。
  - Task 編輯／Check-out 的 **Handler** 與 **Partners** 選單以及 TaskBoard 卡片、Handler 篩選與 Sprint Backlog 列表改為統一顯示 **User Name（`nick_name`，空值退回 User ID）** 並依名稱不分大小寫字母排序；後端同時相容以 User ID 或 User Name 查詢與儲存。
- **系統管理員（`admin`）全域權限修正**：
  - 修正 `AccountObject.getProjectRolesMap()`、`ScrumRoleLogic` 與 `AccessPermissionManager` 未檢查 `system` 表的管理員身分（`isAdmin()`），導致 `admin` 看不到任何專案也無法進入系統管理頁的問題；修正後所有系統管理員皆可檢視與管理全部專案與帳號。
- **系統版號與版權年份集中管理**：
  - 登入頁（`Footer.jsp`）與登入後所有頁面（`Footer_Panel.js`）統一由 `WebContent/configurations/SystemVersion.properties` 動態讀取 `System_Version`（`ezScrum v1.8.0`）與 `System_Copyright_Year`（`2009-2026`），消除舊版寫死 `Alpha3` 與 `2009-2015` 的問題。
- **歷史狀態、剩餘工時回放與 History 顯示修正**：
  - `StoryObject` 與 `TaskObject` 支援新版標準化與舊版狀態碼回放，並修正 `TaskObject.getRemains(Date)` 因 `history` 表無 `old_value` 欄位導致 Sprint Backlog 各日剩餘工時全顯示 `0` 的問題（改以 `ESTIMATION` 歷史／估算工時推算初始值後重播 `REMAINS` 紀錄），同時修正已結案 Task 在結案前於 Task Burndown Chart 被誤判為 `DONE` 的問題。
  - `ShowIssueHistoryAction` 統一於 Task / Story / Unplanned 歷史視窗過濾 `HistoryType.UNKNOWN` 與空描述項目，不再顯示空白 `Unknown` 列。
  - `HistoryObject` 與 `HistoryType` 將舊 Mantis 狀態碼（`10`/`50`/`80`/`90`）格式化為可讀狀態名稱（`new`/`assigned`/`resolved`/`closed`），補齊 `Partners` 與 `How To Demo` 歷史顯示以消除空白列，修正未指派 Handler 顯示，並修正新建 Task 誤寫入 `CREATE_STORY` 歷史類型的問題。
- **Sprint Information、ReleaseID 與 Scrum Report 修正**：
  - 修正 `ShowSprintInformation.jsp` 與 `ProjectName.jsp` 殘留舊版 EL 屬性造成 Sprint Backlog「Sprint Information」頁面 HTTP 500 的問題，並補齊 Action 參數防呆與點數格式化。
  - 修正未關聯任何 Release 的 Sprint 顯示為 `Release #-1` 的問題，恢復與 v1.5.0 一致的 `Release #0`。
  - 修正 Scrum Report（`Remaining Work Report` 與 `Schedule Report`）JSP 殘留 `${element.ID}` 造成 `ELException` 錯誤頁的問題，並強化 Action / Report 報表產生器的空值、日期區間與 `SessionManager` 請求 `PID` 參數 fallback 防呆。

---

### 四、獨立發行打包與自動化部署
- **官方 Ant 發行建置腳本（`build.xml`）**：
  - 將 `java/` 原始碼編譯封裝為 `WebContent/WEB-INF/lib/ezscrum-1.8.0.jar`（`WEB-INF/classes/` 零散落 `.class` 檔），並剔除所有測試與開發期 JAR。
  - 按作業系統分別打包，僅包含對應平台腳本：
    - `ezScrum-1.8.0.zip`（Windows：僅含 `setup.bat`、`setup.ps1`、`start.bat`、`stop.bat`）
    - `ezScrum-1.8.0.tar.gz`（Linux / macOS：僅含 `setup.sh`、`start.sh`、`stop.sh`，自動轉 Unix LF 並保留 `755` 執行權限）
- **互動式與無互動自動化部署腳本**：
  - 支援互動引導設定，以及 `--non-interactive` 搭配 CLI 參數、環境變數、`--env-file` 與 `--foreground` 前景啟動模式（詳見隨附 `docs/DEPLOY.md`）。
  - 強化 Windows `start.bat` 背景啟動參數傳遞機制，完整支援安裝路徑與 `JAVA_HOME` 包含空格或特殊字元。
  - 發行壓縮包統一於 `docs/` 目錄收錄 `README.md`、`RELEASE_NOTES.md` 與 `DEPLOY.md`。

---

### 五、從 v1.7.x 升級搬遷（搭配 `ezScrumMigrationTool`）
若需從 `ezScrum v1.7.x`（舊 Mantis DB + Workspace XML）升級至 `v1.8.0`，請搭配獨立可攜工具 **ezScrumMigrationTool**（內嵌 JRE 17，免額外安裝 Java）：
- **Windows**：`ezscrum-migration-tool-windows.zip`
- **Linux**：`ezscrum-migration-tool-linux.tar.gz`

工具涵蓋之關鍵升級項目：
- 透過 Liquibase 完整套用 `1.7.1 → 1.7.2 → 1.8.0` Schema（含全部 22 組效能索引，並支援重複執行冪等性）。
- 支援單一與多專案搬遷（`FolderName`）、完整保留 History 時分秒時間戳與時間順序、修正 Mantis `type=18/19` 關聯事件映射與關聯 ID 重映射，並自動排除無對應類型的 Mantis 內部 `UNKNOWN` 雜訊事件。
- 修正 Mantis note 缺少 `<Remains>` 標籤時未結案（`new` / `assigned`）Task 剩餘工時誤存為 `0` 的問題（自動預設為 `estimation`）。
- 完整相容 MySQL 8：保留字資料表 `` `system` `` 與動態表名加上反引號、`ezscrum_function.sql` 四支 `nextval_*` 補齊 `DETERMINISTIC` 宣告並新增 Error 1418/1419 權限提示。
- `admin.resetPassword` 預設為 `false`，並改為從來源 `WebContent/RoleBase.xml` 讀取並保留既有 `admin`（與各帳號）原始密碼雜湊，不再誤用 Mantis `administrator` 密碼；同時補匯入僅存在於 `RoleBase.xml` 而不在 `mantis_user_table` 的帳號，完整保留所有帳號的專案與系統權限（如需重設 `admin` 密碼可手動開啟 `admin.resetPassword=true`）。
