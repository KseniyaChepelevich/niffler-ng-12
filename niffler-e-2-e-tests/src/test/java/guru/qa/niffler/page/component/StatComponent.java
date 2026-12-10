package guru.qa.niffler.page.component;

import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.SelenideDriver;
import com.codeborne.selenide.SelenideElement;
import guru.qa.niffler.condition.Bubble;
import guru.qa.niffler.condition.Color;
import org.jspecify.annotations.NonNull;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

import static guru.qa.niffler.condition.StatConditions.statBubblesInAnyOrder;
import static guru.qa.niffler.condition.StatConditions.color;
import static guru.qa.niffler.condition.StatConditions.statBubbles;
import static guru.qa.niffler.condition.StatConditions.statBubblesContains;
import static java.util.Objects.requireNonNull;

public class StatComponent extends BaseComponent<StatComponent> {

    private static final String SELECTOR = "#stat";

    public StatComponent(SelenideDriver driver) {
        super(driver, SELECTOR);
    }

    public StatComponent() {
        super(SELECTOR);
    }

    private SelenideElement chart() {return getSelf().$("canvas[role='img']");}

    private ElementsCollection bubbles() {return getSelf().$("#legend-container").$$("li");}


    @NonNull
    public BufferedImage chartScreenshot() throws IOException {
        File screenshotFile = chart().screenshot();
        return ImageIO.read(requireNonNull(screenshotFile));
    }

    public StatComponent checkBubbles(Color... expectedColors) {
        bubbles().should(color(expectedColors));
        return this;
    }

    public StatComponent checkBubblesWithText(Bubble... expectedBubbles) {
        bubbles().should(statBubbles(expectedBubbles));
        return this;
    }

    public StatComponent checkBubblesInAnyOrder(Bubble... expectedBubbles) {
        bubbles().should(statBubblesInAnyOrder(expectedBubbles));
        return this;
    }

    public StatComponent checkBubblesContains(Bubble... expectedBubbles) {
        bubbles().should(statBubblesContains(expectedBubbles));
        return this;
    }
}
