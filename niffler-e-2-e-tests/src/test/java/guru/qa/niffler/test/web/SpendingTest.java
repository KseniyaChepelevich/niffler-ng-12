package guru.qa.niffler.test.web;

import com.codeborne.selenide.*;
import com.github.jknack.handlebars.helper.StringHelpers;
import guru.qa.niffler.condition.Bubble;
import guru.qa.niffler.condition.Color;
import guru.qa.niffler.config.Browser;
import guru.qa.niffler.config.Config;
import guru.qa.niffler.jupiter.annotation.Category;
import guru.qa.niffler.jupiter.annotation.ScreenShotTest;
import guru.qa.niffler.jupiter.annotation.Spending;
import guru.qa.niffler.jupiter.annotation.User;
import guru.qa.niffler.jupiter.annotation.meta.WebTest;
import guru.qa.niffler.jupiter.extension.BrowserExtension;
import guru.qa.niffler.jupiter.extension.UserExtension;
import guru.qa.niffler.jupiter.extension.UsersQueueExtension;
import guru.qa.niffler.model.CategoryJson;
import guru.qa.niffler.model.CurrencyValues;
import guru.qa.niffler.model.SpendJson;
import guru.qa.niffler.model.UserJson;
import guru.qa.niffler.page.LoginPage;
import guru.qa.niffler.page.MainPage;
import guru.qa.niffler.page.component.SpendingTable;
import guru.qa.niffler.page.component.StatComponent;

import guru.qa.niffler.utils.BrowserToSelenideDriverConverter;
import guru.qa.niffler.utils.SelenideUtils;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import guru.qa.niffler.jupiter.extension.UsersQueueExtension.UserType;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.converter.ConvertWith;
import org.junit.jupiter.params.provider.EnumSource;


import java.awt.image.BufferedImage;

import java.io.IOException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Locale;

@WebTest
@ExtendWith({UserExtension.class, UsersQueueExtension.class})
public class SpendingTest {

    @RegisterExtension
    static BrowserExtension browserExtension = new BrowserExtension();
    private final SelenideDriver chromeDriver = new SelenideDriver(SelenideUtils.chromeConfig);

    @User(
            username = "duck",
            spendings = @Spending(
                    description = "Новое обучение",
                    category = "Самая новая категория",
                    amount = 90000
            )
    )
    @Test
    void spendingDescriptionShouldBeEditedByTableAction(SpendJson spendJson) {
        final String newDescription = "Niffler - 12 поток!!!";

        chromeDriver.open

(LoginPage.URL

, LoginPage.class)
                .login("duck", "12345")
                .getSpendingTable().editSpending(spendJson.description())
                .setNewSpendingDescription(newDescription)
                .saveSpending()
                .getSpendingTable().searchSpendingByDescription(newDescription);

    }

    @User(
            username = "duck",
            categories = @Category(
                    archived = false
            ),
            spendings = @Spending(
                    description = "Новое обучение",
                    category = "",
                    amount = 90000
            )
    )
    @Test
    void categoryTest(SpendJson spendJson) {
        final String newCategory = "Niffler - 12 поток!!!";

        chromeDriver.open

(LoginPage.URL

, LoginPage.class)
                .login("duck", "12345")
                .getSpendingTable().editSpending(spendJson.description())
                .setNewSpendingCategory(newCategory)
                .saveSpending()
                .getSpendingTable().searchSpendingByDescription(spendJson.description());
    }


    @User(
            username = "ivan7",
            spendings = {
                    @Spending(
                            description = "Новое обучение",
                            category = "Обучение Advanced 2.0",
                            amount = 170000
                    ),
                    @Spending(
                            description = "Рыбалка",
                            category = "Рыбалка на Неве",
                            amount = 1000
                    )
            }
    )
    @ScreenShotTest(value = "img/expected_stat.png")
    void checkStatComponentTest(UserJson user, BufferedImage expected) throws InterruptedException {

        StatComponent statComponent = chromeDriver.open

(LoginPage.URL, LoginPage.class)
                .fillLoginPage(user.username(), user.testData().password())
                .submit(new MainPage())
                .getStatComponent();

        Thread.sleep(3000);
        statComponent.checkBubbles(Color.yellow, Color.green);

    }


    @User(
            username = "ivan8",
            spendings = {
                    @Spending(
                            description = "Новое обучение",
                            category = "Обучение Advanced 2.0",
                            amount = 170000
                    ),
                    @Spending(
                            description = "Рыбалка",
                            category = "Рыбалка на Неве",
                            amount = 1000
                    )
            }
    )
    @ScreenShotTest(value = "img/expected_stat.png")
    void checkStatComponentWithTextTest(UserJson user, BufferedImage expected) throws InterruptedException {

        StatComponent statComponent = chromeDriver.open

(LoginPage.URL, LoginPage.class)
                .fillLoginPage(user.username(), user.testData().password())
                .submit(new MainPage())
                .getStatComponent();

        Thread.sleep(3000);

        Bubble bubble1 = new Bubble(Color.yellow, "Обучение Advanced 2.0 170000 ₽");
        Bubble bubble2 = new Bubble(Color.green, "Рыбалка на Неве 1000 ₽");

        statComponent.checkBubblesWithText(bubble1, bubble2);

    }

    @User(
            username = "ivan8",
            spendings = {
                    @Spending(
                            description = "Новое обучение",
                            category = "Обучение Advanced 2.0",
                            amount = 170000
                    ),
                    @Spending(
                            description = "Рыбалка",
                            category = "Рыбалка на Неве",
                            amount = 1000
                    )
            }
    )
    @ScreenShotTest(value = "img/expected_stat.png")
    void checkStatComponentBubblesInAnyOrderTest(UserJson user, BufferedImage expected) throws InterruptedException {

        StatComponent statComponent = chromeDriver.open

(LoginPage.URL, LoginPage.class)
                .fillLoginPage(user.username(), user.testData().password())
                .submit(new MainPage())
                .getStatComponent();

        Thread.sleep(3000);

        Bubble bubble2 = new Bubble(Color.yellow, "Обучение Advanced 2.0 170000 ₽");
        Bubble bubble1 = new Bubble(Color.green, "Рыбалка на Неве 1000 ₽");

        statComponent.checkBubblesInAnyOrder(bubble1, bubble2);

    }

    @User(
            username = "ivan8",
            spendings = {
                    @Spending(
                            description = "Новое обучение",
                            category = "Обучение Advanced 2.0",
                            amount = 170000
                    ),
                    @Spending(
                            description = "Рыбалка",
                            category = "Рыбалка на Неве",
                            amount = 100000
                    ),
                    @Spending(
                            description = "Продукты",
                            category = "Закупка к Новому Году",
                            amount = 21000
                    )
            }
    )
    @ScreenShotTest(value = "img/expected_stat.png")
    void checkStatComponentBubblesContainsTest(UserJson user, BufferedImage expected) throws InterruptedException {

        StatComponent statComponent = chromeDriver.open

(LoginPage.URL, LoginPage.class)
                .fillLoginPage(user.username(), user.testData().password())
                .submit(new MainPage())
                .getStatComponent();

        Thread.sleep(3000);

        Bubble bubble1 = new Bubble(Color.yellow, "Обучение Advanced 2.0 170000 ₽");
        Bubble bubble2 = new Bubble(Color.green, "Рыбалка на Неве 100000 ₽");

        statComponent.checkBubblesContains(bubble1, bubble2);

    }


    @Test
    void checkSpendsTableTest(@UserType UsersQueueExtension.StaticUser user) throws InterruptedException, ParseException {
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("MMM d, yyyy", Locale.ENGLISH);
        SpendJson spend1 = new SpendJson(
                null,
                simpleDateFormat.parse("Oct 23, 2026"),
                new CategoryJson(
                        null,
                        "Питомцы",
                        user.username(),
                        false
                ),
                CurrencyValues.RUB,
                10000.0,
                "Ворона",
                user.username()
        );

        SpendJson spend2 = new SpendJson(
                null,
                simpleDateFormat.parse("Oct 13, 2026"),
                new CategoryJson(
                        null,
                        "Недвижимость",
                        user.username(),
                        false
                ),
                CurrencyValues.RUB,
                99999999.0,
                "Изумрудный город",
                user.username()
        );

        SpendJson spend3 = new SpendJson(
                null,
                simpleDateFormat.parse("Apr 22, 2026"),
                new CategoryJson(
                        null,
                        "Мозги",
                        user.username(),
                        false
                ),
                CurrencyValues.RUB,
                1000000.0,
                null,
                user.username()
        );

        SpendingTable spendingTable = chromeDriver.open

(LoginPage.URL, LoginPage.class)
                .fillLoginPage(user.username(), user.password())
                .submit(new MainPage())
                .getSpendingTable();

        Thread.sleep(3000);


        spendingTable.checkSpending(spend1, spend2, spend3);

    }

    @ParameterizedTest(name = "browser={0}")
    @EnumSource(Browser.class)
    @DisplayName("Два независимых браузера: сессии не пересекаются")
    void independentMultiBrowserSessionTest(@ConvertWith(BrowserToSelenideDriverConverter.class) SelenideDriver driver) {

        browserExtension.drivers().add(driver);
        driver.open(LoginPage.URL);

        new LoginPage(driver).checkThatPageLoaded()
                .fillLoginPage("Toto1", "12345")
                    .submit(new MainPage(driver))
                .checkThatPageLoaded();
    }

}
