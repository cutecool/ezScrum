DROP FUNCTION IF EXISTS currval_release_id;
CREATE FUNCTION currval_release_id(pid BIGINT UNSIGNED) RETURNS INTEGER READS SQL DATA BEGIN DECLARE currId INTEGER; SET currId = 0; SELECT release_idx INTO currId FROM `sequence` WHERE project_id = pid; RETURN currId; END

DROP FUNCTION IF EXISTS currval_sprint_id;
CREATE FUNCTION currval_sprint_id(pid BIGINT UNSIGNED) RETURNS INTEGER READS SQL DATA BEGIN DECLARE value INTEGER; SET value = 0; SELECT sprint_idx INTO value FROM `sequence` WHERE project_id = pid; RETURN value; END

DROP FUNCTION IF EXISTS currval_issue_id;
CREATE FUNCTION currval_issue_id(pid BIGINT UNSIGNED) RETURNS INTEGER READS SQL DATA BEGIN DECLARE value INTEGER; SET value = 0; SELECT issue_idx INTO value FROM `sequence` WHERE project_id = pid; RETURN value; END

DROP FUNCTION IF EXISTS currval_tag_id;
CREATE FUNCTION currval_tag_id(pid BIGINT UNSIGNED) RETURNS INTEGER READS SQL DATA BEGIN DECLARE value INTEGER; SET value = 0; SELECT tag_idx INTO value FROM `sequence` WHERE project_id = pid; RETURN value; END

DROP FUNCTION IF EXISTS nextval_release_id;
CREATE FUNCTION nextval_release_id(pid BIGINT UNSIGNED) RETURNS INTEGER DETERMINISTIC MODIFIES SQL DATA BEGIN UPDATE `sequence` SET release_idx = release_idx + increment WHERE project_id = pid; RETURN currval_release_id(pid); END

DROP FUNCTION IF EXISTS nextval_sprint_id;
CREATE FUNCTION nextval_sprint_id(pid BIGINT UNSIGNED) RETURNS INTEGER DETERMINISTIC MODIFIES SQL DATA BEGIN UPDATE `sequence` SET sprint_idx = sprint_idx + increment WHERE project_id = pid; RETURN currval_sprint_id(pid); END

DROP FUNCTION IF EXISTS nextval_issue_id;
CREATE FUNCTION nextval_issue_id(pid BIGINT UNSIGNED) RETURNS INTEGER DETERMINISTIC MODIFIES SQL DATA BEGIN UPDATE `sequence` SET issue_idx = issue_idx + increment WHERE project_id = pid; RETURN currval_issue_id(pid); END

DROP FUNCTION IF EXISTS nextval_tag_id;
CREATE FUNCTION nextval_tag_id(pid BIGINT UNSIGNED) RETURNS INTEGER DETERMINISTIC MODIFIES SQL DATA BEGIN UPDATE `sequence` SET tag_idx = tag_idx + increment WHERE project_id = pid; RETURN currval_tag_id(pid); END
