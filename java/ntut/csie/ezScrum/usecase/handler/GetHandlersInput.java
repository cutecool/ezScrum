package ntut.csie.ezScrum.usecase.handler;

import ntut.csie.ezScrum.usecase.Input;

public class GetHandlersInput implements Input {

	private long prijectId;

	public long getPrijectId() {
		return prijectId;
	}

	public void setPrijectId(long prijectId) {
		this.prijectId = prijectId;
	}

}
