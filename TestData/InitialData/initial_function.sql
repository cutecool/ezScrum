DROP FUNCTION IF EXISTS currval_release_id;
create function currval_release_id(pid BIGINT UNSIGNED) returns integer READS SQL DATA begin declare currId integer; set currId=0; select release_idx into currId from sequence where project_id=pid; return currId; end

DROP FUNCTION IF EXISTS currval_sprint_id;
create function currval_sprint_id(pid BIGINT UNSIGNED) returns integer READS SQL DATA begin declare value integer; set value=0; select sprint_idx into value from sequence where project_id=pid; return value; end

DROP FUNCTION IF EXISTS currval_issue_id;
create function currval_issue_id(pid BIGINT UNSIGNED) returns integer READS SQL DATA begin declare value integer; set value=0; select issue_idx into value from sequence where project_id=pid; return value; end

DROP FUNCTION IF EXISTS currval_tag_id;
create function currval_tag_id(pid BIGINT UNSIGNED) returns integer READS SQL DATA begin declare value integer; set value=0; select tag_idx into value from sequence where project_id=pid; return value; end

DROP FUNCTION IF EXISTS nextval_release_id;
create function nextval_release_id(pid BIGINT UNSIGNED) returns integer DETERMINISTIC MODIFIES SQL DATA begin update `sequence` set release_idx = release_idx + increment where project_id = pid; return currval_release_id(pid); end

DROP FUNCTION IF EXISTS nextval_sprint_id;
create function nextval_sprint_id(pid BIGINT UNSIGNED) returns integer DETERMINISTIC MODIFIES SQL DATA begin update `sequence` set sprint_idx = sprint_idx + increment where project_id = pid; return currval_sprint_id(pid); end

DROP FUNCTION IF EXISTS nextval_issue_id;
create function nextval_issue_id(pid BIGINT UNSIGNED) returns integer DETERMINISTIC MODIFIES SQL DATA begin update `sequence` set issue_idx = issue_idx + increment where project_id = pid; return currval_issue_id(pid); end

DROP FUNCTION IF EXISTS nextval_tag_id;
create function nextval_tag_id(pid BIGINT UNSIGNED) returns integer DETERMINISTIC MODIFIES SQL DATA begin update `sequence` set tag_idx = tag_idx + increment where project_id = pid; return currval_tag_id(pid); end
