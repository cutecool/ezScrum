package com.ezscrum.account.domain.enums;

public enum RoleEnum {
	ProductOwner(1),
	ScrumMaster(2),
	ScrumTeam(3),
	Stakeholder(4),
	Guest(5),
	DISABLE(0);

	private final int index;

	RoleEnum(int index) {
		this.index = index;
	}

	public int getIndex() {
		return index;
	}

	public static RoleEnum getRoleByIndex(int index) {
		for (RoleEnum role : values()) {
			if (role.getIndex() == index) {
				return role;
			}
		}
		return DISABLE;
	}
}
