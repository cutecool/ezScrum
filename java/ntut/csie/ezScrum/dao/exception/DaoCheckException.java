package ntut.csie.ezScrum.dao.exception;

public class DaoCheckException extends Exception {

	private static final long serialVersionUID = 1L;

	public DaoCheckException() {
		super();
	}
	
	public DaoCheckException(String message) {
		super(message);
	}
	
	public DaoCheckException(String message, Throwable cause) {
		super(message, cause);
	}
	
	public DaoCheckException(Throwable cause) {
		super(cause);
	}
}
