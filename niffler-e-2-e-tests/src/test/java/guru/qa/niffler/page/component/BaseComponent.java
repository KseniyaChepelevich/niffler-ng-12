package guru.qa.niffler.page.component;

import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.Selenide;
import com.codeborne.selenide.SelenideDriver;
import com.codeborne.selenide.SelenideElement;

import javax.annotation.Nonnull;

public class BaseComponent<T extends BaseComponent<?>> {

    private final SelenideDriver driver;
    private SelenideElement self;
    private final String selfSelector;

    protected BaseComponent(SelenideDriver driver, String selfSelector) {
        this.driver = driver;
        this.selfSelector = selfSelector;
    }

    protected BaseComponent(String selfSelector) {
        this.driver = null;
        this.selfSelector = selfSelector;
    }

    protected BaseComponent(SelenideElement self) {
        this.driver = null;
        this.selfSelector = null;
        this.self = self;
    }

    @Nonnull
    public SelenideElement getSelf() {
        if (self == null) {
            if (driver != null) {
                self = driver.$(selfSelector);
            } else {
                self = Selenide.$(selfSelector);
            }
        }
        return self;
    }

    protected SelenideElement $(String cssSelector) {
        if (driver != null) {
            return driver.$(cssSelector);
        } else {
            return com.codeborne.selenide.Selenide.$(cssSelector);
        }
    }

    protected ElementsCollection $$(String cssSelector) {
        return driver != null ? driver.$$(cssSelector) : com.codeborne.selenide.Selenide.$$(cssSelector);
    }

    protected SelenideElement $x(String xpathSelector) {
        if (driver != null) {
            return driver.$x(xpathSelector);
        } else {
            return com.codeborne.selenide.Selenide.$x(xpathSelector);
        }
    }
}
