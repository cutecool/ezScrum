package ntut.csie.ezScrum.web.usecase.handler;

import ntut.csie.ezScrum.web.usecase.Input;

public class GetHandlersInput implements Input {

	private long prijectId;

	public long getPrijectId() {
		return prijectId;
	}

	public void setPrijectId(long prijectId) {
		this.prijectId = prijectId;
	}

}
