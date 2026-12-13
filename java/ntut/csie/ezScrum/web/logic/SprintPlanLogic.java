package ntut.csie.ezScrum.web.logic;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import ntut.csie.ezScrum.dao.vo.ProjectObject;
import ntut.csie.ezScrum.dao.vo.SprintObject;
import ntut.csie.ezScrum.web.mapper.SprintPlanMapper;
import ntut.csie.jcis.core.util.DateUtil;

public class SprintPlanLogic {
	private SprintPlanMapper mSprintPlanMapper;

	public SprintPlanLogic(ProjectObject project) {
		mSprintPlanMapper = new SprintPlanMapper(project);
	}

	/**
	 * @return sprint array, sort descent by ID
	 */
	public List<SprintObject> getSprintsSortedById() {
		List<SprintObject> sprints = mSprintPlanMapper.getSprints();
		return sortedById(sprints);
	}
	
	/**
	 * @return sprint list, sort by StartDate
	 */
	public List<SprintObject> getSprintsSortedByStartDate() {
		List<SprintObject> sprints = mSprintPlanMapper.getSprints();
		return sortedByStartDate(sprints);
	}
	
	/**
	 * Sort Sprints by StartDate
	 * @param sprints
	 * @return ArrayList<SprintObject>
	 */
	private List<SprintObject> sortedByStartDate(List<SprintObject> sprints) {
		Collections.sort(sprints, new Comparator<SprintObject>() {
			@Override
			public int compare(SprintObject o1, SprintObject o2) {
				int dateCmp = DateUtil.dayFilter(o2.getStartDateString()).compareTo(DateUtil.dayFilter(o1.getStartDateString()));
				if (dateCmp != 0) {
					return dateCmp;
				}
				return Long.compare(o2.getId(), o1.getId());
			}
		});
		return sprints;
	}

	/**
	 * Sort Sprints by SprintId in descent
	 * @param sprints
	 * @return ArrayList<SprintObject>
	 */
	private List<SprintObject> sortedById(List<SprintObject> sprints) {
		Collections.sort(sprints, new Comparator<SprintObject>() {
			@Override
			public int compare(SprintObject o1, SprintObject o2) {
				return (int) (o2.getId() - o1.getId());
			}
		});
		return sprints;
	}
}
