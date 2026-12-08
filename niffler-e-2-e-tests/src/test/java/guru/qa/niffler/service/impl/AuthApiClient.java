package guru.qa.niffler.service.impl;

import com.fasterxml.jackson.databind.JsonNode;
import guru.qa.niffler.api.AuthApi;
import guru.qa.niffler.api.core.CodeInterceptor;
import guru.qa.niffler.api.core.ThreadSafeCookieStore;
import guru.qa.niffler.config.Config;
import guru.qa.niffler.service.RestClient;
import guru.qa.niffler.utils.OAuthUtils;
import lombok.SneakyThrows;
import retrofit2.Response;


public class AuthApiClient extends RestClient {

    private static final Config CFG = Config.getInstance();
    private final AuthApi authApi;

    public AuthApiClient() {
        super(CFG.authUrl(), false, new CodeInterceptor());
        this.authApi = create(AuthApi.class);
    }

    @SneakyThrows
    public String login(String username, String password) {
        final String codeVerifier = OAuthUtils.generateCodeVerifier();
        final String codeChallenge = OAuthUtils.generateCodeChallenge(codeVerifier);
        final String redirectUri = CFG.frontUrl() + "authorized";
        final String clientId = "client";

        authApi.authorize(
                "code",
                clientId,
                "openid",
                redirectUri,
                codeChallenge,
                "S256"
        ).execute();
        authApi.getLoginPage().execute();
        String xsrfToken = ThreadSafeCookieStore.INSTANCE.cookieValue("XSRF-TOKEN");

        Response<Void> loginResponse = authApi.login(
                username,
                password,
                xsrfToken
        ).execute();

        String locationAfterLogin = loginResponse.headers().get("Location");
        authApi.followRedirect(locationAfterLogin).execute();

        Response<JsonNode> tokenResponse = authApi.token(
                CodeInterceptor.getCodeAndClear(),
                redirectUri,
                clientId,
                codeVerifier,
                "authorization_code"
        ).execute();

        if (!tokenResponse.isSuccessful() || tokenResponse.body() == null) {
            String errorBody = tokenResponse.errorBody() != null ? tokenResponse.errorBody().string() : "Empty error body";
            throw new RuntimeException("Login failed with code " + tokenResponse.code() + ". Body: " + errorBody);
        }

        return tokenResponse.body().get("id_token").asText();

    }
}
