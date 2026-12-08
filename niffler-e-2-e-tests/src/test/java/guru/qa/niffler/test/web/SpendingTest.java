package guru.qa.niffler.test.web;

import com.codeborne.selenide.SelenideDriver;
import guru.qa.niffler.condition.Bubble;
import guru.qa.niffler.condition.Color;
import guru.qa.niffler.jupiter.annotation.ApiLogin;
import guru.qa.niffler.jupiter.annotation.Spending;
import guru.qa.niffler.jupiter.annotation.User;
import guru.qa.niffler.jupiter.annotation.Category;
import guru.qa.niffler.jupiter.annotation.ScreenShotTest;
import guru.qa.niffler.jupiter.annotation.meta.WebTest;
import guru.qa.niffler.jupiter.extension.SpendingExtension;
import guru.qa.niffler.jupiter.extension.UserExtension;
import guru.qa.niffler.jupiter.extension.UsersQueueExtension;
import guru.qa.niffler.model.SpendJson;
import guru.qa.niffler.model.UserJson;
import guru.qa.niffler.page.MainPage;
import guru.qa.niffler.page.component.StatComponent;
import guru.qa.niffler.utils.RandomDataUtils;
import guru.qa.niffler.utils.SelenideUtils;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.util.Date;


@WebTest
@ExtendWith({UserExtension.class, UsersQueueExtension.class, SpendingExtension.class})
public class SpendingTest {


    private final SelenideDriver driver = new SelenideDriver(SelenideUtils.chromeConfig);


    @User(
            spendings = @Spending(
                    description = "Новое обучение",
                    category = "Самая новая категория",
                    amount = 90000
            )
    )
    @ApiLogin
    @Test
    void spendingDescriptionShouldBeEditedByTableAction(SpendJson spendJson) {
        final String newDescription = "Niffler - 12 поток!!!";

        driver.open(MainPage.URL, MainPage.class)
                .getSpendingTable().editSpending(spendJson.description())
                .setNewSpendingDescription(newDescription)
                .saveSpending()
                .getSpendingTable().searchSpendingByDescription(newDescription);
    }

    @User(
            categories = @Category(
                    archived = false
            ),
            spendings = @Spending(
                    description = "Новое обучение",
                    category = "",
                    amount = 90000
            )
    )
    @ApiLogin
    @Test
    void categoryTest(SpendJson spendJson) {
        final String newCategory = "Niffler - 12 поток!!!";

        driver.open(MainPage.URL, MainPage.class)
                .getSpendingTable().editSpending(spendJson.description())
                .setNewSpendingCategory(newCategory)
                .saveSpending()
                .getSpendingTable().searchSpendingByDescription(spendJson.description());
    }

    @User
    @ApiLogin
    @Test
    void shouldAddNewSpending() {
        String category = "Friends";
        int amount = 100;
        Date currentDate = new Date();
        String description = RandomDataUtils.randomSentence(3);

        driver.open(MainPage.URL, MainPage.class)
                .getHeader()
                .addSpendingPage()
                .setNewSpendingCategory(category)
                .setNewSpendingAmount(amount)
                .setNewSpendingDate(currentDate)
                .setNewSpendingDescription(description)
                .saveSpending()
                .checkAlert("New spending is successfully created");

        new MainPage().getSpendingTable()
                .checkTableContains(description);
    }

    @User
    @ApiLogin
    @Test
    void shouldNotAddSpendingWithEmptyCategory() {
        driver.open(MainPage.URL, MainPage.class)
                .getHeader()
                .addSpendingPage()
                .setNewSpendingAmount(100)
                .setNewSpendingDate(new Date())
                .saveSpending()
                .checkFormErrorMessage("Please choose category");
    }

    @User
    @ApiLogin
    @Test
    void shouldNotAddSpendingWithEmptyAmount() {
        driver.open(MainPage.URL, MainPage.class)
                .getHeader()
                .addSpendingPage()
                .setNewSpendingCategory("Friends")
                .setNewSpendingDate(new Date())
                .saveSpending()
                .checkFormErrorMessage("Amount has to be not less then 0.01");
    }

    @User(
            spendings = @Spending(
                    amount = 89990.00,
                    description = "Обучение Niffler 2.0 юбилейный поток!",
                    category = "Обучение"
            )
    )
    @ApiLogin
    @Test
    void deleteSpendingTest(UserJson user) {
        System.out.println("Test user: " + user.username() + " | spendings: " + user.testData().spendings());
        final String spendDescription = user.testData().spendings().getFirst().description();

        driver.open(MainPage.URL, MainPage.class)
                .getSpendingTable()
                .deleteSpending(spendDescription)
                .checkTableSize(0);
    }


    @User(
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
    @ApiLogin
    @ScreenShotTest(value = "img/expected_stat.png")
    void checkStatComponentTest() throws InterruptedException {

        StatComponent statComponent = driver.open(MainPage.URL, MainPage.class)
                .getStatComponent();

        Thread.sleep(3000);
        statComponent.checkBubbles(Color.yellow, Color.green);

    }


    @User(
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
    @ApiLogin
    @ScreenShotTest(value = "img/expected_stat.png")
    void checkStatComponentWithTextTest() throws InterruptedException {

        StatComponent statComponent = driver.open(MainPage.URL, MainPage.class)
                .getStatComponent();

        Thread.sleep(3000);

        Bubble bubble1 = new Bubble(Color.yellow, "Обучение Advanced 2.0 170000 ₽");
        Bubble bubble2 = new Bubble(Color.green, "Рыбалка на Неве 1000 ₽");

        statComponent.checkBubblesWithText(bubble1, bubble2);

    }

    @User(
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
    @ApiLogin
    @ScreenShotTest(value = "img/expected_stat.png")
    void checkStatComponentBubblesInAnyOrderTest() throws InterruptedException {

        StatComponent statComponent = driver.open(MainPage.URL, MainPage.class)
                .getStatComponent();

        Thread.sleep(3000);

        Bubble bubble2 = new Bubble(Color.yellow, "Обучение Advanced 2.0 170000 ₽");
        Bubble bubble1 = new Bubble(Color.green, "Рыбалка на Неве 1000 ₽");

        statComponent.checkBubblesInAnyOrder(bubble1, bubble2);

    }

    @User(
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
    @ApiLogin
    @ScreenShotTest(value = "img/expected_stat.png")
    void checkStatComponentBubblesContainsTest() throws InterruptedException {

        StatComponent statComponent = driver.open(MainPage.URL, MainPage.class)
                .getStatComponent();

        Thread.sleep(3000);

        Bubble bubble1 = new Bubble(Color.yellow, "Обучение Advanced 2.0 170000 ₽");
        Bubble bubble2 = new Bubble(Color.green, "Рыбалка на Неве 100000 ₽");

        statComponent.checkBubblesContains(bubble1, bubble2);

    }

}
