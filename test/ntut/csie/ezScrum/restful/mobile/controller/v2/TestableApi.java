package ntut.csie.ezScrum.restful.mobile.controller.v2;

import org.apache.http.HttpRequest;

import ntut.csie.ezScrum.dao.vo.TokenObject;

public class TestableApi {
	
	protected void setHeaders(HttpRequest request, long accountId, String platformType) {
		TokenObject token = TokenObject.getByAccountWithPlatform(accountId, platformType);
		long currentTime = System.currentTimeMillis();
		request.setHeader("user_id", String.valueOf(accountId));
		request.setHeader("public_token", token.getPublicToken());
		request.setHeader("disposable_token", token.getDisposableToken(currentTime));
		request.setHeader("timestamp", String.valueOf(currentTime));
	}
}