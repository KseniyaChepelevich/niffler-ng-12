package guru.qa.niffler.page.component;

import com.codeborne.selenide.SelenideDriver;
import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;

import static com.codeborne.selenide.Condition.text;

public class SelectField extends BaseComponent<SelectField> {

    public SelectField(SelenideElement self) {
        super(self);
    }

    public SelectField(SelenideDriver driver, String selector) {
        super(driver, selector);
    }

    private SelenideElement input() { return getSelf().$("input");}

    @Step("Pick value '{0}' from select component ")
    public void setValue(String value) {
       input().click();
        $$("li[role='option']").find(text(value)).click();
    }

    @Step("Check that selected value is equal to '{0}'")
    public void checkSelectValueIsEqualTo(String value) {
        getSelf().shouldHave(text(value));
    }
}
