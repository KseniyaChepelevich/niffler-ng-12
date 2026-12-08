package guru.qa.niffler.test.web;


import com.codeborne.selenide.Selenide;
import com.codeborne.selenide.SelenideDriver;

import guru.qa.niffler.jupiter.annotation.ApiLogin;
import guru.qa.niffler.jupiter.annotation.Category;
import guru.qa.niffler.jupiter.annotation.User;
import guru.qa.niffler.jupiter.annotation.meta.WebTest;
import guru.qa.niffler.jupiter.extension.UsersQueueExtension;
import guru.qa.niffler.jupiter.extension.UsersQueueExtension.UserType;
import guru.qa.niffler.jupiter.extension.UsersQueueExtension.StaticUser;

import guru.qa.niffler.model.UserJson;
import guru.qa.niffler.page.ProfilePage;
import guru.qa.niffler.utils.SelenideUtils;
import lombok.SneakyThrows;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import static guru.qa.niffler.utils.RandomDataUtils.randomCategoryName;
import static guru.qa.niffler.utils.RandomDataUtils.randomName;

@WebTest
public class ProfileTest {
    private final SelenideDriver driver = new SelenideDriver(SelenideUtils.chromeConfig);


    @SneakyThrows
    @Test
    @ExtendWith(UsersQueueExtension.class)
    void test(@UserType(UsersQueueExtension.Type.EMPTY) StaticUser user0, @UserType(UsersQueueExtension.Type.WITH_FRIEND) StaticUser user1) {
        Thread.sleep(1000);
        System.out.println(user0);
    }

    @User(
            categories = @Category(
                    archived = true
            )
    )
    @ApiLogin
    @Test
    void archivedCategoryShouldPresentInCategoriesList(UserJson user) {
        final String categoryName = user.testData().categoryDescriptions()[0];
        Selenide.open(ProfilePage.URL, ProfilePage.class)
                .checkArchivedCategoryExists(categoryName);
    }

    @User(
            categories = @Category(
                    archived = false
            )
    )
    @ApiLogin
    @Test
    void activeCategoryShouldPresentInCategoriesList(UserJson user) {
        final String categoryName = user.testData().categoryDescriptions()[0];

        Selenide.open(ProfilePage.URL, ProfilePage.class)
                .checkCategoryExists(categoryName);
    }

    @User
    @ApiLogin
    @Test
    void shouldUpdateProfileWithAllFieldsSet() {
        final String newName = randomName();

        ProfilePage profilePage = Selenide.open(ProfilePage.URL, ProfilePage.class)
                .uploadPhotoFromClasspath("img/cat.jpeg")
                .setName(newName)
                .submitProfile()
                .checkAlert("Profile successfully updated");

        Selenide.refresh();

        profilePage.checkName(newName)
                .checkPhotoExist();
    }
    @User
    @ApiLogin
    @Test
    void shouldUpdateProfileWithOnlyRequiredFields(UserJson user) {
        final String newName = randomName();

        ProfilePage profilePage = Selenide.open(ProfilePage.URL, ProfilePage.class)
                .setName(newName)
                .submitProfile()
                .checkAlert("Profile successfully updated");

        Selenide.refresh();

        profilePage.checkName(newName);
    }

    @User
    @ApiLogin
    @Test
    void shouldAddNewCategory() {
        String newCategory = randomCategoryName();

        Selenide.open(ProfilePage.URL, ProfilePage.class)
                .addCategory(newCategory)
                .checkAlert("You've added new category:")
                .checkCategoryExists(newCategory);
    }

    @User(
            categories = {
                    @Category(name = "Food"),
                    @Category(name = "Bars"),
                    @Category(name = "Clothes"),
                    @Category(name = "Friends"),
                    @Category(name = "Music"),
                    @Category(name = "Sports"),
                    @Category(name = "Walks"),
                    @Category(name = "Books")
            }
    )
    @ApiLogin
    @Test
    void shouldForbidAddingMoreThat8Categories() {
        Selenide.open(ProfilePage.URL, ProfilePage.class)
                .checkThatCategoryInputDisabled();
    }

}
