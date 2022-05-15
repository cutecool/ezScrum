package ntut.csie.ezScrum.web.dataObject;

import org.codehaus.jettison.json.JSONException;
import org.codehaus.jettison.json.JSONObject;

public interface IBaseObject {
	public void save() throws Exception;
	public void reload() throws Exception;
	public boolean delete();
	public JSONObject toJSON() throws JSONException;
}
