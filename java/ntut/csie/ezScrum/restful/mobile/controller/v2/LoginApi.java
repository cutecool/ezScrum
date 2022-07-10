package ntut.csie.ezScrum.restful.mobile.controller.v2;

import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;

import org.codehaus.jettison.json.JSONException;
import org.codehaus.jettison.json.JSONObject;

import ntut.csie.ezScrum.dao.consts.TokenFieldConsts;
import ntut.csie.ezScrum.dao.po.AccountObject;
import ntut.csie.ezScrum.dao.po.TokenObject;

@Path("/api")
public class LoginApi {
	
	@POST
	@Path("/login")
	@Produces(MediaType.APPLICATION_JSON)
	public String login(String loginJson) throws JSONException {
		// get JSONObject
		JSONObject jsonEntity = new JSONObject(loginJson);
		// confirm User Account
		AccountObject account = AccountObject.confirmAccount(jsonEntity.getString(TokenFieldConsts.USERNAME), jsonEntity.getString(TokenFieldConsts.PASSWORD));
		
		if (account == null) {
			return "";
		}
		
		// create Token Object
		TokenObject token = new TokenObject();
		token.setAccountObjectId(account.getId());
		token.setPlatformType(jsonEntity.getString(TokenFieldConsts.PLATFORM_TYPE));
		token.rehash();
		token.save();
		
		// create Response JSONObject
		JSONObject respEntity = new JSONObject();
		respEntity.put(TokenFieldConsts.PUBLIC_TOKEN, token.getPublicToken())
		          .put(TokenFieldConsts.PRIVATE_TOKEN, token.getPrivateToken())
		          .put(TokenFieldConsts.SERVER_TIME, System.currentTimeMillis());
		return respEntity.toString();
	}
	
	@GET
	@Path("/server_time")
	@Produces(MediaType.APPLICATION_JSON)
	public String getServerTime() throws JSONException {
		JSONObject respEntity = new JSONObject();
		respEntity.put(TokenFieldConsts.SERVER_TIME, System.currentTimeMillis());
		return respEntity.toString();
	}
}
