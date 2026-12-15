package ntut.csie.ezScrum.web.action.taskboard;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.struts.action.ActionForm;
import org.apache.struts.action.ActionMapping;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.google.gson.Gson;

import ntut.csie.ezScrum.dao.vo.ProjectObject;
import ntut.csie.ezScrum.web.action.PermissionAction;
import ntut.csie.ezScrum.web.control.TaskBoard;
import ntut.csie.ezScrum.web.logic.SprintBacklogLogic;
import ntut.csie.ezScrum.web.mapper.SprintBacklogMapper;
import ntut.csie.ezScrum.web.support.SessionManager;

public class AjaxGetTaskBoardDescriptionAction extends PermissionAction {
	
	private static Logger logger = LoggerFactory.getLogger(AjaxGetTaskBoardDescriptionAction.class);

	@Override
	public boolean isValidAction() {
		return super.getScrumRole().getAccessTaskBoard();
	}

	@Override
	public boolean isXML() {
		return false;
	}

	@Override
	public StringBuilder getResponse(ActionMapping mapping, ActionForm form, HttpServletRequest request,
			HttpServletResponse response) {
		
		long start = System.currentTimeMillis();
		ProjectObject project = SessionManager.getProjectObject(request);
		SprintBacklogLogic sprintBacklogLogic = new SprintBacklogLogic(project, -1);
		SprintBacklogMapper sprintBacklogMapper = sprintBacklogLogic.getSprintBacklogMapper();
		
		TaskBoard board = null;
		TaskBoardUIModel uiModel = new TaskBoardUIModel();
		
		try {
			if (sprintBacklogMapper != null) {
				if (sprintBacklogMapper.getSprint() != null) {
					uiModel.setId(String.valueOf(sprintBacklogMapper.getSprint().getId()));
				}
				board = new TaskBoard(sprintBacklogLogic, sprintBacklogMapper);
				uiModel.setGoal(board.getSprintGoal());
				uiModel.setCurrentStoryUndoneTotalPoint(board.getStoryPoint());
				uiModel.setCurrentTaskUndoneTotalPoint(board.getTaskPoint());
			}
			logger.info(" Get Task Board Description. In Project Summary Page. duration: {}", 
					(System.currentTimeMillis() - start));
		} catch (Exception ex) {
			logger.error("Failed to get taskboard info for AjaxGetTaskBoardDescriptionAction. ex: {}", ex.getMessage(), ex);
		}
		return new StringBuilder( (new Gson()).toJson(uiModel) );
	}
}
