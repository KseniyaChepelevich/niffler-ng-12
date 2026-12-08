package guru.qa.niffler.test.fake;

import com.codeborne.selenide.SelenideDriver;
import com.fasterxml.jackson.databind.JsonNode;
import guru.qa.niffler.api.AuthApi;
import guru.qa.niffler.api.core.ThreadSafeCookieStore;
import guru.qa.niffler.config.Config;
import guru.qa.niffler.jupiter.annotation.meta.WebTest;
import guru.qa.niffler.jupiter.extension.SpendingExtension;
import guru.qa.niffler.jupiter.extension.UserExtension;
import guru.qa.niffler.jupiter.extension.UsersQueueExtension;
import guru.qa.niffler.utils.OAuthUtils;
import okhttp3.JavaNetCookieJar;
import java.net.CookieManager;
import java.net.CookiePolicy;

import guru.qa.niffler.utils.SelenideUtils;
import okhttp3.OkHttpClient;

import okhttp3.logging.HttpLoggingInterceptor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.jackson.JacksonConverterFactory;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

@WebTest
@ExtendWith({UserExtension.class, UsersQueueExtension.class, SpendingExtension.class})
public class FakeTest {
    private static final Config CFG = Config.getInstance();
    private AuthApi authApi;

    private final SelenideDriver driver = new SelenideDriver(SelenideUtils.chromeConfig);

    @BeforeEach
    void setUp() {

        OkHttpClient httpClient = new OkHttpClient.Builder()
                .cookieJar(new JavaNetCookieJar(new CookieManager(ThreadSafeCookieStore.INSTANCE, CookiePolicy.ACCEPT_ALL)))
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .writeTimeout(30, TimeUnit.SECONDS)
                .followRedirects(false)
                .followSslRedirects(false)
                .addInterceptor(new HttpLoggingInterceptor().setLevel(HttpLoggingInterceptor.Level.BODY))
                .build();

        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(CFG.authUrl())
                .client(httpClient)
                .addConverterFactory(JacksonConverterFactory.create())
                .build();

        this.authApi = retrofit.create(AuthApi.class);
    }

    @Test
    @DisplayName("Полный OAuth2 PKCE флоу: Логин -> Авторизация -> Токен")
    void oauthTest() throws IOException {
        String codeVerifier = OAuthUtils.generateCodeVerifier();
        String codeChallenge = OAuthUtils.generateCodeChallenge(codeVerifier);

        String cleanFrontUrl = CFG.frontUrl().replaceAll("/+$", "");
        String redirectUri = cleanFrontUrl + "/authorized";
        String clientId = CFG.webClientId();

        Response<Void> authorize = authApi.authorize(
                "code", clientId, "openid", redirectUri, codeChallenge, "S256"
        ).execute();

        assertEquals(302, authorize.code());
        assertTrue(authorize.headers().get("Location").contains("/login"));

        authApi.getLoginPage().execute();
        String csrf = ThreadSafeCookieStore.INSTANCE.cookieValue("XSRF-TOKEN");
        assertNotNull(csrf);

        Response<Void> login = authApi.login("duck", "12345", csrf).execute();
        assertEquals(302, login.code());

        Response<Void> redirect = authApi.followRedirect(login.headers().get("Location")).execute();
        String code = OAuthUtils.extractCodeFromUrl(redirect.headers().get("Location"));
        assertNotNull(code);

        Response<JsonNode> token = authApi.token(
                code, redirectUri, clientId,  codeVerifier, "authorization_code"
        ).execute();

        assertTrue(token.isSuccessful());
        assertTrue(token.body().has("id_token"));
        assertTrue(token.body().has("access_token"));

        String idToken = token.body().get("id_token").asText();
        assertNotNull(idToken);
        assertFalse(idToken.isEmpty());
    }

}
