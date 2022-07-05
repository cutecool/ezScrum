package ntut.csie.ezScrum.dao.consts;

public enum RoleEnum {
    ProductOwner,
    ScrumMaster, 
    ScrumTeam, 
    Stakeholder,
    Guest,
    DISABLE;
	
	public static RoleEnum getRoleByIndex(int index) {
		return RoleEnum.values()[index];
	}
}
