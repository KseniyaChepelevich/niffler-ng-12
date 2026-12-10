package guru.qa.niffler.page.component;

import com.codeborne.selenide.SelenideDriver;
import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;

import javax.annotation.Nonnull;

import static com.codeborne.selenide.Condition.empty;
import static com.codeborne.selenide.Condition.not;

public class SearchField extends BaseComponent<SearchField> {
    private static final String SELECTOR = "input[aria-label='search']";

    public SearchField(@Nonnull SelenideElement self) {
        super(self);
    }

    public SearchField(SelenideDriver driver, String selector) {
        super(driver, selector);
    }

    public SearchField() {
        super(SELECTOR);
    }

    private SelenideElement clearSearchInputBtn() {return $("#input-clear");}

    @Nonnull
    @Step("Search data in table by value '{0}'")
    public SearchField search(String query) {
        clearIfNotEmpty();
        getSelf().setValue(query).pressEnter();
        return this;
    }

    @Nonnull
    @Step("Clear search field")
    public SearchField clearIfNotEmpty() {
        if (getSelf().is(not(empty))) {
            clearSearchInputBtn().click();
            getSelf().should(empty);
        }
        return this;
    }

}
