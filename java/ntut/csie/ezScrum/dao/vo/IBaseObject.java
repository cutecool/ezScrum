package ntut.csie.ezScrum.dao.vo;

import org.codehaus.jettison.json.JSONException;
import org.codehaus.jettison.json.JSONObject;

public interface IBaseObject {
	public void save() throws Exception;
	public void reload() throws Exception;
	public boolean delete();
	public JSONObject toJSON() throws JSONException;
}
