package guru.qa.niffler.jupiter.extension;

import com.codeborne.selenide.Selenide;
import com.codeborne.selenide.WebDriverRunner;
import guru.qa.niffler.api.core.ThreadSafeCookieStore;
import guru.qa.niffler.config.Config;
import guru.qa.niffler.jupiter.annotation.ApiLogin;
import guru.qa.niffler.jupiter.annotation.Token;
import guru.qa.niffler.model.*;
import guru.qa.niffler.page.MainPage;
import guru.qa.niffler.service.impl.AuthApiClient;
import guru.qa.niffler.service.impl.SpendApiClient;
import guru.qa.niffler.service.impl.UsersApiClient;
import org.junit.jupiter.api.extension.*;
import org.junit.platform.commons.support.AnnotationSupport;
import org.openqa.selenium.Cookie;

import java.util.List;


public class ApiLoginExtension implements BeforeEachCallback, ParameterResolver {

    protected static final Config CFG = Config.getInstance();
    public static final ExtensionContext.Namespace NAMESPACE = ExtensionContext.Namespace.create(ApiLoginExtension.class);
    private final AuthApiClient authApiClient = new AuthApiClient();
    private final SpendApiClient spendApiClient = new SpendApiClient();
    private final UsersApiClient usersApiClient = new UsersApiClient();
    private final boolean setupBrowser;

    private ApiLoginExtension(boolean setupBrowser) {
        this.setupBrowser = setupBrowser;
    }

    public ApiLoginExtension() {
        this.setupBrowser = true;
    }

    public static ApiLoginExtension restApiLoginExtension() {
        return new ApiLoginExtension(false);
    }


    @Override
    public void beforeEach(ExtensionContext context) throws Exception {
        AnnotationSupport.findAnnotation(
                context.getRequiredTestMethod(),
                ApiLogin.class
        ).ifPresent(apiLogin -> {
            final UserJson userToLogin;
            final UserJson userFromUserExtension = UserExtension.getUserJson();
            final String token;

            if ("".equals(apiLogin.username()) || "".equals(apiLogin.password())) {

                if (userFromUserExtension == null) {
                    throw new IllegalStateException("@User must be present in case that @ApiLogin is empty!");
                }
                userToLogin = userFromUserExtension;

                token = getToken(userToLogin.username(), userToLogin.testData().password());
                setToken(token);

            } else {

                UserJson fakeUser = new UserJson(
                        apiLogin.username(),
                        new TestData(
                                apiLogin.password()
                        )

                );
                if (userFromUserExtension != null) {
                    throw new IllegalStateException("@User must not be present in case that @ApiLogin contains username or password!");
                }

                token = getToken(apiLogin.username(), apiLogin.password());

                setToken(token);
                UserJson enrichedUser = enrichUserJson(fakeUser);
                UserExtension.setUser(enrichedUser);


            }


            if (setupBrowser) {
                Selenide.open(CFG.frontUrl());
                Selenide.localStorage().setItem("id_token", getToken());
                WebDriverRunner.getWebDriver().manage().addCookie(
                        new Cookie("JSESSIONID",
                                ThreadSafeCookieStore.INSTANCE.cookieValue("JSESSIONID")
                        )
                );
                Selenide.open(MainPage.URL, MainPage.class).checkThatPageLoaded();
            }

        });

    }

    private String getToken(String username, String password) {
        return authApiClient.login(
                username,
                password
        );
    }

    private UserJson enrichUserJson(UserJson userJson) {
        String username = userJson.username();
        List<CategoryJson> categories = spendApiClient.getCategories(username, false);
        List<SpendJson> spendings = spendApiClient.getSpendings(username, null, null, null);
        List<UserJson> friends = usersApiClient.getFriends(username, null);
        List<UserJson> incomeInvitations = usersApiClient.getIncomeInvitations(username, null);
        List<UserJson> outcomeInvitations = usersApiClient.getOutcomeInvitations(username, null);

        TestData enrichedTestData = userJson.testData()
                .addCategories(categories)
                .addSpendings(spendings)
                .addFriends(friends)
                .addIncomeInvitations(incomeInvitations)
                .addOutcomeInvitations(outcomeInvitations);

        return userJson.addTestData(enrichedTestData);
    }

    @Override
    public boolean supportsParameter(ParameterContext parameterContext, ExtensionContext extensionContext) throws ParameterResolutionException {
        return parameterContext.getParameter().getType().isAssignableFrom(String.class)
                && AnnotationSupport.isAnnotated(parameterContext.getParameter(), Token.class);
    }

    @Override
    public String resolveParameter(ParameterContext parameterContext, ExtensionContext extensionContext) throws ParameterResolutionException {
        return getToken();
    }

    public static void setToken(String token) {
        TestMethodContextExtension.context().getStore(NAMESPACE).put("token", token);
    }

    public static String getToken() {
        return TestMethodContextExtension.context().getStore(NAMESPACE).get("token", String.class);
    }


    public static void setCode(String code) {
        TestMethodContextExtension.context().getStore(NAMESPACE).put("code", code);
    }

    public static String getCode() {
        return TestMethodContextExtension.context().getStore(NAMESPACE).get("code", String.class);
    }

    public static Cookie getJsessionCookie() {
        return new Cookie("JSESSIONID",
                ThreadSafeCookieStore.INSTANCE.cookieValue("JSESSIONID")
        );
    }

}
