package guru.qa.niffler.test.fake;

import guru.qa.niffler.jupiter.annotation.ApiLogin;
import guru.qa.niffler.jupiter.annotation.Token;

import guru.qa.niffler.jupiter.extension.ApiLoginExtension;
import guru.qa.niffler.jupiter.extension.UserExtension;
import guru.qa.niffler.model.UserJson;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;


@ExtendWith({UserExtension.class, ApiLoginExtension.class})
public class OAuthTest {

    @Test
    @ApiLogin(username = "duck", password = "12345")
    void oauthTest(@Token String token, UserJson user) {
        System.out.println(user);
        System.out.println(user.testData().categories());
        System.out.println(user.testData().spendings());
        System.out.println(user.testData().friends());
        System.out.println(user.testData().incomeInvitations());
        System.out.println(user.testData().outcomeInvitations());
        Assertions.assertNotNull(token);

    }

}
