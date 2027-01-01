# ezScrum Release Notes

## v1.9.0 (2026-12-16)

`ezScrum v1.9.0` is an architectural slimming and build-system modernization release built directly on the stabilized `v1.8.0` MySQL 8 baseline (100% database-schema compatible with `v1.8.0`). It removes over 8,700 lines of obsolete legacy modules, replaces 186 manually committed JARs with declarative **Apache Maven (`pom.xml` + Maven Wrapper)** dependency management, and reduces standalone release package size by **~40%**.

---

### 1. Codebase Slimming & Dead Code Removal
- **Legacy Plugin, Stapler & Updater Removal**:
  - Removed obsolete `stapler/`, `plugin/`, `pluginLoader/`, `updater/`, `WebContent/pluginWorkspace/`, and unused Stapler servlet mappings and JSP imports.
- **Dead Mantis / HSQL / JCIS & Build Wrapper Cleanup**:
  - Removed `HSQLControl`, `MantisAccountManager`, `MantisAccountMapper`, `MantisProjectManager`, legacy `jcis.core.exception.*`, unused `tools/`, `ServiceWrapper/`, and legacy Ant build scripts (`build.xml`, `build_GAE.xml`, `build_jetty.xml`, `build_local.xml`, `build_RobotFramework.xml`, `launch.sh`).
  - Removed dead JFreeChart REST wrappers (`ConvertRemainingWorkReport`, `IScrumReport`) and deprecated server-side chart image rendering ahead of the v2 REST API transition.
  - Reorganized legacy `robotTesting/` into `e2e-tests/` and stopped tracking generated Eclipse IDE metadata (`.project`, `.classpath`, `.settings/`) in favor of Maven m2e import.

### 2. Apache Maven Migration & Slim Release Packaging
- **Declarative Dependency Management (`pom.xml` + Maven Wrapper 3.3.2)**:
  - Removed **186 manually committed JARs** from `WebContent/WEB-INF/lib/` and `lib/` (~107.5 MB removed from Git) and eliminated duplicate/unused libraries (26 `ant-*.jar` files, GAE, SVNKit, docx4j, H2, duplicate `httpclient`/`jettison`, legacy `ezPatcher`).
  - Standardized logging on **SLF4J 1.7.36 + Logback Classic 1.2.13** (`logback.xml`, with `jcl-over-slf4j` and `log4j-over-slf4j` bridges; removing `slf4j-reload4j` and legacy transitive `log4j-1.2.14`) with daily + 10MB rolling file output to `logs/ezscrum.log`, moved `JettyServer.log` into `logs/JettyServer.log`, and isolated the 5 remaining legacy non-Central JARs in `local-repo/` for the transitional JDK 8 build.
  - Added the Maven `-Prelease` profile (`./mvnw clean package -Prelease -DskipTests`) replacing Ant `build.xml`, compiling `ezScrumService.exe` for Windows, bundling `docs/` cleanly, and generating OS-specific archives (~40 MB vs ~69 MB in v1.8.0):
    - `dist/ezScrum-1.9.0.zip` (Windows scripts + native `ezScrumService.exe` wrapper only)
    - `dist/ezScrum-1.9.0.tar.gz` (Linux / macOS shell scripts only, LF + `755` permissions)
- **Test & Compatibility Verification**:
  - Fixed `AttachFileDaoTest` expected `issueId` assertion and configured `maven-surefire-plugin` with `reuseForks=false` to isolate connection pools across test suites.
  - Preserves 100% compatibility with existing `v1.8.0` MySQL 8 databases (zero schema changes required when upgrading from `v1.8.0` to `v1.9.0`).

### 3. Bug Fixes & Reliability Improvements
- **Burndown Chart First-Login Load & Concurrency Reliability (Summary & TaskBoard)**:
  - Removed the redundant `mDroppedStories` N+1 history-query storm in `TaskBoard.init()` (which queried history rows for every unassigned Product Backlog story only to discard them with NPE/exceptions, causing parallel first-login requests to stall or exceed `Ext.Ajax`'s 30s timeout), fixed `TaskBoard` to honor the requested sprint (`mSprintBacklogMapper.getSprint()`), initialized point maps safely up front, and guarded 1-day sprints against divide-by-zero (`NaN`).
  - Made core DAO singletons (`SprintDao`, `StoryDao`, `TaskDao`, `HistoryDao`, `ProjectDao`, `AccountDao`) thread-safe with `volatile` double-checked locking, added one-shot pool recreation retry in `MySQLControl.getPooledConnection()`, and closed evicted c3p0 pools in `ConnectionPoolManager`.
  - Added active-project session fallback and `#fragment` stripping in `SessionManager.getProjectObject()`, null/exception guards and `Cache-Control: no-store` in `GetSprintBurndownChartDataAction` / `TaskBoardHelper`, and hardened `BurndownChartFormPanel.js` + `ezScrum.BurndownSvgChart` (`ezScrumLayoutSupport.js`) with explicit `PID` forwarding, safe JSON parsing, request sequence tracking, one-shot retry on transient failure, and `ResizeObserver`-driven auto-redraw on initial CSS/card layout transitions.
  - Fixed ExtJS 3 `CardLayout` shallow `onShow` (`doLayout(true)`) + `layout: 'auto'` (`monitorResize: false`) leaving `TaskBoard`'s `BurndownChartForm` child charts (`StoryChart`, `TaskChart`, `BurndownSvgChart`) unrendered when switching to TaskBoard for the first time (`TaskBoard.js` and `BurndownChartFormPanel.js`).
- **Task Handler & Partner Dropdown Disabled-Account Filtering**:
  - Filtered disabled accounts (`enable = 0`) out of Task Handler and Partner dropdown endpoints (`AjaxGetHandlerListAction`, `AjaxGetPartnerListAction`, and `GetAddSprintTaskInfoAction`).
  - Preserved previously assigned disabled accounts on existing tasks without clearing or corrupting them when viewing or editing a task (`HandlerComboWidget.js`, `EditTaskWidget.js`, and `CheckOutTaskWidget.js`), including refreshing handler options on dialog open, avoiding `forceSelection` blur-clearing, and suppressing `checkchange` events during Partner menu initialization.
- **Issue Detail Page (`showIssueInformation.do`) Collapsed Blank View Fix**:
  - Replaced the `autoHeight: true` `Ext.TabPanel` (which collapsed nested `height="100%"` `viewIssueInfo.do` iframes to `0px` height in modern browsers) with a full-window `Ext.Viewport` (`layout: 'fit'`) in `ShowIssueInformation.jsp`, and removed 6 obsolete `ezScrumCodeReview/*.js` script includes that caused `404` errors on every load.
- **TaskBoard Full Re-render, Scroll-to-Top & Card Status Revert Fixes**:
  - Removed redundant full-board teardown/rebuild (`initialTaskBoard()`) calls in `notify_EditStory` and `notify_EditTask` (`TaskBoardCardFormPanel.js`) that rebuilt all TaskBoard cards from stale store data and reset page scroll to top after editing any Story or Task.
  - Synchronized `TaskBoard_StoriesStore` `Status` in `TaskCard.moveToTarget()` and `StoryCard.moveToTarget()`, restricted `this.target` assignment in `afterDragDrop()` to valid state transitions before opening confirmation dialogs, and added double-submit protection in `CheckOutTaskWidget.js` so checked-out/moved cards no longer revert back to their previous column.
  - Preserved `#TaskBoard_Page` scroll position and Handler filter across in-place edits, card moves, attachment updates, and Sprint Info refreshes (`TaskBoard.js`, `TaskBoardSprintDescFormPanel.js`, `StatusPanel.js`), fixed case-sensitive `'story'` check on Story Re-Open, and fixed `DoneIssueWidget.js` / `ReOpenIssueWidget.js` misclassifying Tasks whose names or notes contain the word `"Story"`.

---

## v1.8.0 (2026-12-13)

`ezScrum v1.8.0` is an official milestone release that fully decouples ezScrum from legacy Mantis / XML workspace storage with native **JDK 8 + MySQL 8** support. It delivers comprehensive data-access security hardening, major query performance optimizations, modern browser chart support, and a new cross-platform automated deployment and packaging pipeline.

---

### 1. Architecture & Security Upgrades
- **Full JDK 8 & MySQL 8 Support**:
  - Upgraded MySQL Connector/J to 8.0.33 and resolved MySQL 8 strict mode (`STRICT_TRANS_TABLES`) and SQL operator-precedence issues.
  - Added explicit `DETERMINISTIC` declarations (`DETERMINISTIC MODIFIES SQL DATA`) to all four `nextval_*` stored functions in `initial_function.sql`, allowing clean creation on MySQL 8 with binary logging enabled and `log_bin_trust_function_creators = 0` (eliminating Error 1418).
  - Configured Jetty Jasper `AntCompiler` for Java 8 `source/target` and added `JspClasspathListener` to automatically decode `%20` segments in the JSP compiler classpath, fixing HTTP 500 errors across all pages when installed in directories containing spaces (e.g., `C:\Program Files\ezScrum`).
  - Enhanced `MySQLControl` so `ServerUrl` supports `host:port` syntax (defaulting to port `3306`).
- **Parameterized Queries (`PreparedStatement`) & Connection Pool Safety**:
  - Migrated the entire DAO layer to parameterized `PreparedStatement` queries and disabled `allowMultiQueries` to eliminate SQL Injection risks.
  - Switched to per-operation connection borrow/return semantics to eliminate multi-threaded race conditions and connection leaks.
  - Replaced legacy MySQL stored-function calls in `SequenceDao` with transactional `SELECT ... FOR UPDATE`, reducing required DB privileges and improving concurrency consistency.
  - Wrapped Project and Account CRUD operations in atomic database transactions.
- **Password Hashing Upgrade**:
  - Introduced salted **PBKDF2-HMAC-SHA256** password hashing (`EncryptUtil`) with transparent automatic upgrade from legacy MD5 hashes upon login.
- **Removal of Legacy Mantis / JCIS XML Runtime Dependencies**:
  - Stored all projects, roles, stories, tasks, histories, and attachments (`LONGBLOB`) directly in MySQL tables.
  - Filtered system-reserved projects from general project listings and prevented NPEs in `HistoryObject.getHandlerDescription()` for orphaned accounts.

---

### 2. Major Performance Optimizations
- **22 Secondary & Unique Database Indexes**:
  - Added comprehensive query indexes across `story`, `task`, `sprint`, `history`, `attach_file`, `tag`, `issue_partner_relation`, and `project_role` in both the fresh-install baseline schema (`initial_bk.sql`) and `ezScrumMigrationTool` Liquibase changelogs.
  - Disabled c3p0 `testConnectionOnCheckout` to avoid sending an extra `SELECT 1` on every query.
  - Reduced live Sprint TaskBoard load times from **7–12 seconds down to 57–101 milliseconds** (over **100x faster**).
- **Attachment Query & Download Memory Optimization**:
  - Excluded the `LONGBLOB content` column from `AttachFileDao` metadata/list queries so browsing Story/Task lists never loads large binary payloads into memory.
  - Updated `FileDownloadAction` to stream database attachments directly via `ByteArrayStreamInfo` without writing temporary files to disk, and fixed an NPE in Struts `DownloadAction.execute()` when returning HTTP 403/404 responses.
- **Product Backlog Batch Query Optimization (Eliminating N+1 Queries)**:
  - Added project-level batched grouping queries in `TagDao` and `AttachFileDao` so `Translation.translateStoriesToJson` loads thousands of stories in a constant 2 batch queries instead of thousands of individual SQL queries, while fixing auto-unboxing NPEs when `sprint_id` is `NULL` (across `Translation`, `StoryObject`, and `StoryDao`) and fixing attachment download links that mistakenly passed `storyId` instead of `projectName`.

---

### 3. UI / UX & Functional Bug Fixes
- **New HTML5 SVG Interactive Burndown Charts**:
  - Replaced the defunct Flash-based ExtJS 3 `linechart` with a zero-dependency HTML5 SVG component (`ezScrum.BurndownSvgChart`).
  - Covers **Story Burndown Chart**, **Task Burndown Chart**, and **Release Story Counts Burndown Chart**, with automatic axis scaling, future-date breakpoints, responsive resize redrawing, and hover tooltips.
- **Task Hours & Point Display Formatting**:
  - Full `double` decimal-hour support with clean display formatting that omits trailing `.0` for whole numbers (e.g., `5.0` displays as `5`, while `5.5` stays `5.5`) across TaskBoard cards, Sprint Backlog tree tables, edit dialogs, and Project Summary.
- **TaskBoard & Task Dropdown Fixes**:
  - Fixed the TaskBoard "Sprint Information" Handler dropdown outputting raw serialized `AccountObject` JSON strings; now displays clean user names with `ALL` pinned at the top.
  - Standardized Task edit/check-out **Handler** and **Partners** dropdowns, TaskBoard cards, Handler filtering, and Sprint Backlog listings to display **User Name (`nick_name`, falling back to User ID if blank)** sorted case-insensitively; backend lookups and saves remain backwards-compatible with both User ID and User Name.
- **System Administrator (`admin`) Global Permissions Fix**:
  - Fixed `AccountObject.getProjectRolesMap()`, `ScrumRoleLogic`, and `AccessPermissionManager` to honor `system`-table administrator status (`isAdmin()`), ensuring system administrators can view and manage all projects and accounts even without explicit `project_role` rows.
- **Centralized System Version & Copyright Year**:
  - Unified the login page (`Footer.jsp`) and authenticated views (`Footer_Panel.js`) to dynamically load `System_Version` (`ezScrum v1.8.0`) and `System_Copyright_Year` (`2009-2026`) from `WebContent/configurations/SystemVersion.properties`, removing hardcoded `Alpha3` and `2009-2015` values.
- **History Status, Remaining Hours Replay & Issue History Display Fixes**:
  - Updated `StoryObject` and `TaskObject` to support both normalized and legacy status codes during history replay, fixed `TaskObject.getRemains(Date)` displaying `0` across all Sprint Backlog days when `history` lacks an `old_value` column (now seeds initial remains from `ESTIMATION` history before replaying `REMAINS`), and fixed closed tasks being prematurely treated as `DONE` prior to their close date in the Task Burndown Chart.
  - Updated `ShowIssueHistoryAction` to filter out `HistoryType.UNKNOWN` and empty-description entries across Task, Story, and Unplanned history dialogs so blank `Unknown` rows no longer appear.
  - Updated `HistoryObject` and `HistoryType` to format legacy Mantis status codes (`10`/`50`/`80`/`90`) into readable names (`new`/`assigned`/`resolved`/`closed`), render `Partners` and `How To Demo` entries instead of blank rows, format unassigned handlers cleanly, and record `CREATE_TASK` (instead of `CREATE_STORY`) when creating new tasks.
- **Sprint Information, ReleaseID & Scrum Report Fixes**:
  - Fixed stale EL expressions in `ShowSprintInformation.jsp` and `ProjectName.jsp` that caused HTTP 500 errors on Sprint Backlog "Sprint Information", and added parameter guards and point formatting in `ShowSprintInformationAction`.
  - Fixed sprints not associated with any release displaying `Release #-1`, restoring `Release #0` for consistency with v1.5.0.
  - Fixed stale `${element.ID}` EL expressions in Scrum Reports (`Remaining Work Report` and `Schedule Report`) that triggered `ELException`, and hardened the report Actions, chart generators, and `SessionManager` (`PID` query-parameter fallback) against null/invalid parameters and out-of-sprint dates.
  - Fixed the `Sprint No` dropdown order in both **Remaining Work Report** (`ShowRemainingReportAction`) and **Schedule Report** (`ShowScheduleReportAction`) to list sprints in descending order (newest sprint at the top), and updated Remaining Work Report's `Generate by` options from legacy Mantis types (`Issue`, `Bug`, `Feature`) to modern v1.8.0 work item types (`Task`, `Story`, `Unplanned`) backed by MySQL `UnplannedObject` status history replay (`RemainingWorkReport` & `UnplannedObject.getStatus(Date)`).
- **Clickable Issue Detail Links, Sprint Dropdown Order & Retrospective Visibility**:
  - Restored clickable Issue ID links across **Product Backlog**, **Release Plan**, **Sprint Plan / Sprint Backlog**, **TaskBoard**, **Retrospective**, and **Unplanned** views, backed by modernized MySQL DAO implementations of `/viewIssueInfo` (`ShowIssueInformationAction`) and `/ajaxGetIssueInfo` (`AjaxGetIssueInfoAction`) with `issueType` disambiguation and working attachment download links (`fileId`).
  - Fixed `NullPointerException` when viewing, attaching, or dropping parentless ("Add Existing Task") tasks whose `story_id` is `NULL` across `ShowIssueInformationAction`, `AjaxGetIssueInfoAction`, `TaskObject` (`doCreate`/`doUpdate`), and `TaskDao`.
  - Fixed the Sprint selector dropdown (`GetSprintPlanComboInfoWithAllAction`) on Retrospective and Unplanned pages so `ALL` stays pinned first followed by sprints sorted in descending order (newest to oldest), with automatic fallback to the latest sprint when no sprint covers today.
  - Fixed Retrospectives not appearing in v1.8.0 by updating `RetrospectiveDao`, `RetrospectiveMapper`, `RetrospectiveHelper`, and `ShowRetrospectiveAction` to query project-wide items for `ALL`, query the requested historical sprint ID instead of only the current sprint, and fall back to the latest sprint (matching the same fallback fix in `UnplannedItemHelper`).
- **Default Latest Sprint Selection & Responsive TaskBoard Card Layout**:
  - Fixed `SprintDao.getCurrentSprintByProjectId` (missing `ORDER BY` + slash date formatting) and `getLatestSprintByProjectId` to deterministically order by `start_date DESC, id DESC LIMIT 1` with full-day boundary matching, resolving boundary-day/overlapping sprint lookups that previously returned an older sprint across **Summary**, **Sprint Backlog**, **TaskBoard**, **Retrospective**, and **Unplanned** pages.
  - Hardened missing/blank/`"null"` `sprintID` parameter handling across `ShowSprintBacklogAction`, `ShowSprintBacklogListInfoAction`, `AjaxGetSprintBacklogDateInfoAction`, `GetSprintInfoForTaskBoardAction`, `GetSprintBurndownChartDataAction`, `GetSprintPlanComboInfoAction`, `ShowRetrospectiveAction`, and `UnplannedItemHelper`, and populated the resolved sprint `ID` in `AjaxGetTaskBoardDescriptionAction`.
  - Fixed SPA page re-entry state stickiness in `SprintBacklog.js` (`reloadLatestSprint`), `TaskBoard.js` (resetting sprint/chart state and fixing the broken `reloadData(this)` event call), `TaskBoardSprintDescFormPanel.js`, `SprintPlanComboWidget.js`, `SprintPlanComboWidgetAll.js`, `RetrospectiveGridPanel.js`, and `UnplannedGridPanel.js` so entering any of the 5 pages always refreshes to the current/latest sprint.
  - Replaced the fragile ExtJS `TableLayout`/`ColumnLayout` + JS `setHeight(h * 1.1)` card sizing on **TaskBoard** (`TaskBoardCardFormPanel.js`, `StatusPanel.js`, `StoryCard.js`, `TaskCard.js`, `TaskBoard.css`) with a responsive CSS Flexbox 3-column layout while preserving the classic Story/Task card proportions and borderless column styling, fixed malformed card header HTML (`<td><td>`), and fixed ExtJS 3 resize collapse (`width: 0px`) on **Sprint Information** and **Burndown Chart** panels (`TaskBoard.js`, `TaskBoardDescription.js`, `BurndownChartFormPanel.js`, `ezScrumLayoutSupport.js`) so the entire TaskBoard adapts cleanly across screen resolutions, DPI scaling, and browser window resizing.
- **Summary Page & ExtJS 3 Fractional-Pixel Form Field Width Fix**:
  - Fixed ExtJS 3.1.0 `Ext.Element.getViewSize` (`ext-all.js` and `ext-all-debug.js`) where `pxMatch = /(\d+)px/` misparsed fractional computed pixel dimensions (e.g. `"1062.4px"` under Windows DPI scaling, browser zoom, or percentage-width layouts) as only the fractional digits (`"4px"`), causing anchored form fields (`anchor: '50%'`) on the **Summary** page (**Project Description** and **Sprint Description**) and other ExtJS `FormLayout` panels to collapse to `0px` width.
  - Added deferred initial layout and `bodyresize` layout/chart synchronization in `Summary.js`, and added null/undefined safety in `replaceJsonSpecialChar` (`ezScrumLayoutSupport.js`).

---

### 4. Standalone Release Packaging & Automated Deployment
- **Official Ant Release Build Script (`build.xml`)**:
  - Compiles `java/` sources into `WebContent/WEB-INF/lib/ezscrum-1.8.0.jar` (with zero loose `.class` files under `WEB-INF/classes/`) and excludes all test/development-only JARs.
  - Produces OS-specific release archives containing only scripts for the target platform:
    - `ezScrum-1.8.0.zip` (Windows: `setup.bat`, `setup.ps1`, `start.bat`, `stop.bat`, `status.bat`, `uninstall-service.bat`, and native `ezScrumService.exe` wrapper only)
    - `ezScrum-1.8.0.tar.gz` (Linux / macOS: `setup.sh`, `start.sh`, `stop.sh`, `status.sh`, `uninstall-service.sh` only, normalized to Unix LF with `755` executable permissions)
- **Interactive & Non-Interactive Deployment Scripts & OS Service Support**:
  - Supports interactive setup prompts as well as `--non-interactive` mode via CLI flags, environment variables, `--env-file`, and `--foreground` execution (see bundled `docs/DEPLOY.md`).
  - Added native OS service registration and boot auto-start during `setup` (Windows Service via a lightweight built-in `ezScrumService.exe` wrapper compiled with `.NET Framework csc.exe` and `delayed-auto` startup with crash recovery; Linux `systemd` unit `/etc/systemd/system/<service>.service` with `Restart=on-failure`).
  - Updated `start` / `stop` scripts to automatically manage the registered OS service (`net start`/`net stop` on Windows, `systemctl start`/`systemctl stop` on Linux, while retaining `--foreground` and `--no-service` modes), and added `status` and `uninstall-service` helper scripts.
  - Hardened Windows `start.bat` background argument passing to reliably support installation directories and `JAVA_HOME` paths containing spaces or special characters.
  - Bundles `README.md`, `RELEASE_NOTES.md`, and `DEPLOY.md` cleanly under the `docs/` directory in every release archive.

---

### 5. Upgrading from v1.7.x (via `ezScrumMigrationTool`)
To upgrade from `ezScrum v1.7.x` (legacy Mantis DB + Workspace XML) to `v1.8.0`, use the standalone portable **ezScrumMigrationTool** (bundled with JRE 17 — no separate Java installation required):
- **Windows**: `ezscrum-migration-tool-windows.zip`
- **Linux**: `ezscrum-migration-tool-linux.tar.gz`

Key migration capabilities:
- Applies the full `1.7.1 → 1.7.2 → 1.8.0` Liquibase schema (including all 22 performance indexes) with idempotent re-run support.
- Supports single- and multi-project migration (`FolderName`), preserves full `HH:mm:ss` history timestamps and chronological order, fixes Mantis `type=18/19` relation event mapping and ID remapping, and excludes unmapped Mantis internal `UNKNOWN` noise entries.
- Fixes open (`new` / `assigned`) tasks whose Mantis notes lacked `<Remains>` tags being migrated with `0` remaining hours (automatically defaults to `estimation`).
- Full MySQL 8 compatibility: quotes reserved table names (`` `system` ``) and dynamic table names with backticks, adds `DETERMINISTIC` declarations to all four `nextval_*` functions in `ezscrum_function.sql`, and surfaces clear Error 1418/1419 privilege guidance.
- Defaults `admin.resetPassword` to `false` and reads original password hashes for `admin` (and other accounts) from source `WebContent/RoleBase.xml` instead of Mantis's `administrator` account; also imports accounts present only in `RoleBase.xml` (absent from `mantis_user_table`) so all project and system role assignments are preserved without skipped warnings (set `admin.resetPassword=true` only if you explicitly wish to reset the `admin` password).
