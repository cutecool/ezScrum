package ntut.csie.ezScrum.dao;

import java.sql.ResultSet;
import java.sql.SQLException;

import ntut.csie.ezScrum.dao.consts.SequenceFieldConsts;
import ntut.csie.ezScrum.dao.exception.DaoCheckException;
import ntut.csie.ezScrum.dao.vo.SequenceObject;
import ntut.csie.ezScrum.issue.sql.service.core.IQueryValueSet;
import ntut.csie.ezScrum.issue.sql.service.internal.MySQLQuerySet;

public class SequenceDao extends AbstractDao<SequenceObject, SequenceObject> {
	
	private static SequenceDao sInstance = null;

	public static SequenceDao getInstance() {
		if (sInstance == null) {
			sInstance = new SequenceDao();
		}
		return sInstance;
	}
	
	
	@Override
	public long create(SequenceObject infoObject) throws DaoCheckException {
		IQueryValueSet valueSet = new MySQLQuerySet();
		valueSet.addTableName(SequenceFieldConsts.TABLE_NAME);
		valueSet.addInsertValue(SequenceFieldConsts.PROJECT_ID, infoObject.getProjectId());
		valueSet.addInsertValue(SequenceFieldConsts.RELEASE_ID, infoObject.getReleaseIndex());
		valueSet.addInsertValue(SequenceFieldConsts.SPRINT_ID, infoObject.getSprintIndex());
		valueSet.addInsertValue(SequenceFieldConsts.ISSUE_ID, infoObject.getIssueIndex());
		valueSet.addInsertValue(SequenceFieldConsts.TAG_ID, infoObject.getTagIndex());
		valueSet.addInsertValue(SequenceFieldConsts.INCREMENT, infoObject.getIncrement());
		String query = valueSet.getInsertQuery();
		return mControl.executeInsert(query);
	}
	
	@Override
	public SequenceObject get(long projectId) throws DaoCheckException {
		IQueryValueSet valueSet = new MySQLQuerySet();
		valueSet.addTableName(SequenceFieldConsts.TABLE_NAME);
		valueSet.addEqualCondition(SequenceFieldConsts.PROJECT_ID, projectId);
		
		String query = valueSet.getSelectQuery();
		SequenceObject sequence = null;
		try (ResultSet result = mControl.executeQuery(query)) {
			if (result.next()) {
				sequence = new SequenceObject();
				sequence.setProjectId(result.getLong(SequenceFieldConsts.PROJECT_ID));
				sequence.setReleaseIndex(result.getLong(SequenceFieldConsts.RELEASE_ID));
				sequence.setSprintIndex(result.getLong(SequenceFieldConsts.SPRINT_ID));
				sequence.setIssueIndex(result.getLong(SequenceFieldConsts.ISSUE_ID));
				sequence.setTagIndex(result.getLong(SequenceFieldConsts.TAG_ID));
				sequence.setIncrement(result.getLong(SequenceFieldConsts.INCREMENT));
			}
		} catch (SQLException ex) {
			throw new DaoCheckException(ex);
		}
		return sequence;
	}

	public long getCurrentReleaseId(long projectId) throws DaoCheckException {
		String query = String.format("select currval_release_id(%d);", projectId);
		
		long releaseId = 0;
		try (ResultSet result = mControl.executeQuery(query)) {
			if (result.next()) {
				releaseId = result.getLong(1);
			}
		} catch (SQLException ex) {
			throw new DaoCheckException(ex);
		}
		
		return releaseId;
	}
	
	public long increaseReleaseId(long projectId) throws DaoCheckException {
		String query = String.format("select nextval_release_id(%d);", projectId);
		
		long releaseId = 0;
		try (ResultSet result = mControl.executeQuery(query)) {
			if (result.next()) {
				releaseId = result.getLong(1);
			}
		} catch (SQLException ex) {
			throw new DaoCheckException(ex);
		}
		
		return releaseId;
	}
	
	public long getCurrentSprintId(long projectId) throws DaoCheckException {
		String query = String.format("select currval_sprint_id(%d);", projectId);
		
		long sprintId = 0;
		try (ResultSet result = mControl.executeQuery(query)) {
			if (result.next()) {
				sprintId = result.getLong(1);
			}
		} catch (SQLException ex) {
			throw new DaoCheckException(ex);
		}
		
		return sprintId;
	}
	
	public long increaseSprintId(long projectId) throws DaoCheckException {
		String query = String.format("select nextval_sprint_id(%d);", projectId);
		
		long sprintId = 0;
		try (ResultSet result = mControl.executeQuery(query)) {
			if (result.next()) {
				sprintId = result.getLong(1);
			}
		} catch (SQLException ex) {
			throw new DaoCheckException(ex);
		}
		
		return sprintId;
	}
	
	public long getCurrentIssueId(long projectId) throws DaoCheckException {
		String query = String.format("select currval_issue_id(%d);", projectId);
		
		long issueId = 0;
		try (ResultSet result = mControl.executeQuery(query)) {
			if (result.next()) {
				issueId = result.getLong(1);
			}
		} catch (SQLException ex) {
			throw new DaoCheckException(ex);
		}
		
		return issueId;
	}
	
	public long increaseIssueId(long projectId) throws DaoCheckException {
		String query = String.format("select nextval_issue_id(%d);", projectId);
		
		long issueId = 0;
		try (ResultSet result = mControl.executeQuery(query)) {
			if (result.next()) {
				issueId = result.getLong(1);
			}
		} catch (SQLException ex) {
			throw new DaoCheckException(ex);
		}
		
		return issueId;
	}
	
	public long getCurrentTagId(long projectId) throws DaoCheckException {
		String query = String.format("select currval_tag_id(%d);", projectId);
		
		long tagId = 0;
		try (ResultSet result = mControl.executeQuery(query)) {
			if (result.next()) {
				tagId = result.getLong(1);
			}
		} catch (SQLException ex) {
			throw new DaoCheckException(ex);
		}
		
		return tagId;
	}
	
	public long increaseTagId(long projectId) throws DaoCheckException {
		String query = String.format("select nextval_tag_id(%d);", projectId);
		
		long tagId = 0;
		try (ResultSet result = mControl.executeQuery(query)) {
			if (result.next()) {
				tagId = result.getLong(1);
			}
		} catch (SQLException ex) {
			throw new DaoCheckException(ex);
		}
		
		return tagId;
	}
	
	@Override
	public boolean update(SequenceObject dataObject) throws DaoCheckException {
		throw new DaoCheckException("Function not support");
	}

	@Override
	public boolean delete(long id) throws DaoCheckException {
		throw new DaoCheckException("Function not support");
	}

}
