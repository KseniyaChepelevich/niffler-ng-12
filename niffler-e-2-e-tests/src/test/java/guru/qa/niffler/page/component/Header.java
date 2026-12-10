package guru.qa.niffler.page.component;

import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.SelenideDriver;
import com.codeborne.selenide.SelenideElement;
import guru.qa.niffler.page.PeoplePage;
import guru.qa.niffler.page.FriendsPage;
import guru.qa.niffler.page.ProfilePage;
import guru.qa.niffler.page.LoginPage;
import guru.qa.niffler.page.EditSpendingPage;
import guru.qa.niffler.page.MainPage;
import io.qameta.allure.Step;

import javax.annotation.Nonnull;

import static com.codeborne.selenide.Condition.text;

public class Header extends BaseComponent<Header> {
    private static final String SELECTOR = "a[href*='/main']";

    public Header(SelenideDriver driver) {
        super(driver, SELECTOR);
    }

    public Header() {
        super(SELECTOR);
    }

    private SelenideElement mainPageLink() {
        return getSelf().$("a[href*='/main']");
    }

    private SelenideElement addSpendingBtn() {
        return getSelf().$("a[href*='/spending']");
    }

    private SelenideElement menuBtn() {
        return getSelf().$("button");
    }

    private SelenideElement menu() {
        return $("ul[role='menu']");
    }

    private ElementsCollection menuItems() {
        return menu().$$("li");
    }


    @Step("Open Friends page")
    @Nonnull
    public FriendsPage toFriendsPage() {
        menuBtn().click();
        menuItems().find(text("Friends")).click();
        return new FriendsPage();
    }

    @Step("Open All Peoples page")
    @Nonnull
    public PeoplePage toAllPeoplesPage() {
        menuBtn().click();
        menuItems().find(text("All People")).click();
        return new PeoplePage();
    }

    @Step("Open Profile page")
    @Nonnull
    public ProfilePage toProfilePage() {
        menuBtn().click();
        menuItems().find(text("Profile")).click();
        return new ProfilePage();
    }

    @Step("Sign out")
    @Nonnull
    public LoginPage signOut() {
        menuBtn().click();
        menuItems().find(text("Sign out")).click();
        return new LoginPage();
    }

    @Step("Add new spending")
    @Nonnull
    public EditSpendingPage addSpendingPage() {
        addSpendingBtn().click();
        return new EditSpendingPage();
    }

    @Step("Go to main page")
    @Nonnull
    public MainPage toMainPage() {
        mainPageLink().click();
        return new MainPage();
    }
}
