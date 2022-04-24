package ntut.csie.ezScrum.dao;

public class DaoException extends Exception {

	private static final long serialVersionUID = 1L;
	
	public DaoException(Exception cause) {
		super(cause);
	}
	
	public DaoException(String message) {
		super(message);
	}

	public DaoException(String message, Exception cause) {
		super(message, cause);
	}
}
