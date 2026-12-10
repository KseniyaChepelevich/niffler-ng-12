package guru.qa.niffler.page.component;

import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.SelenideDriver;
import com.codeborne.selenide.SelenideElement;
import guru.qa.niffler.model.DataFilterValues;
import guru.qa.niffler.model.SpendJson;
import guru.qa.niffler.page.EditSpendingPage;
import io.qameta.allure.Step;

import javax.annotation.Nonnull;

import static com.codeborne.selenide.ClickOptions.usingJavaScript;
import static com.codeborne.selenide.CollectionCondition.size;
import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selectors.byText;
import static guru.qa.niffler.condition.SpendConditions.spends;

public class SpendingTable extends BaseComponent<SpendingTable> {

    private final SearchField searchField;
    private static final String SELECTOR = "#spendings";

    public SpendingTable(SelenideDriver driver) {
        super(driver, SELECTOR);
        this.searchField = new SearchField(driver, "input[aria-label='search']");
    }

    public SpendingTable() {
        super(SELECTOR);
        this.searchField = new SearchField();
    }

    private ElementsCollection menuItems() {return $$(".MuiList-padding li");}
    private SelenideElement popup() { return $("div[role='dialog']");}
    private SelenideElement periodMenu() { return getSelf().$("#period");}
    private SelenideElement currencyMenu() {return getSelf().$("#currency");}
    private SelenideElement deleteBtn() { return getSelf().$("#delete");}
    private SelenideElement tableHeader() {return getSelf().$(".MuiTableHead-root");}
    private ElementsCollection headerCells() { return tableHeader().$$(".MuiTableCell-root");}
    private ElementsCollection tableRows() { return getSelf().$("tbody").$$("tr");}




    @Step("Select table period '{0}'")
    @Nonnull
    public SpendingTable selectPeriod(DataFilterValues period) {
        periodMenu().click();
        menuItems().find(text(period.text)).click();
        return this;
    }

    @Step("Edit spending with description '{0}'")
    @Nonnull
    public EditSpendingPage editSpending(String description) {
        searchSpendingByDescription(description);
        SelenideElement row = tableRows().find(text(description));
        row.$$("td").get(5).click();
        return new EditSpendingPage();
    }

    @Step("Delete spending with description '{0}'")
    @Nonnull
    public SpendingTable deleteSpending(String description) {
        searchSpendingByDescription(description);
        SelenideElement row = tableRows().find(text(description));
        row.$$("td").get(0).click();
        deleteBtn().click();
        popup().$(byText("Delete")).click(usingJavaScript());
        return this;
    }

    @Step("Search spending with description '{0}'")
    @Nonnull
    public SpendingTable searchSpendingByDescription(String description) {
        searchField.search(description);
        return this;
    }

    @Step("Check that table contains data '{0}'")
    @Nonnull
    public SpendingTable checkTableContains(String expectedSpend) {
        searchSpendingByDescription(expectedSpend);
        tableRows().find(text(expectedSpend)).should(visible);
        return this;
    }

    @Step("Check that table have size '{0}'")
    @Nonnull
    public SpendingTable checkTableSize(int expectedSize) {
        tableRows().should(size(expectedSize));
        return this;
    }

    @Step("Check that table have size '{0}'")
    @Nonnull
    public SpendingTable checkSpending(SpendJson... expectedSpends) {
        tableRows().should(spends(expectedSpends));
        return this;
    }
}
