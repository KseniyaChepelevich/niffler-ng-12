package guru.qa.niffler.test.web;

import com.codeborne.selenide.Selenide;
import com.codeborne.selenide.SelenideDriver;

import guru.qa.niffler.jupiter.annotation.ApiLogin;
import guru.qa.niffler.jupiter.annotation.User;
import guru.qa.niffler.jupiter.annotation.meta.WebTest;
import guru.qa.niffler.jupiter.extension.ApiLoginExtension;

import guru.qa.niffler.jupiter.extension.UserExtension;

import guru.qa.niffler.model.UserJson;
import guru.qa.niffler.page.*;
import guru.qa.niffler.utils.SelenideUtils;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import static com.codeborne.selenide.Selenide.open;

@WebTest
@ExtendWith({UserExtension.class, ApiLoginExtension.class})
public class FriendsWebTest {

    private final SelenideDriver driver = new SelenideDriver(SelenideUtils.chromeConfig);



    @User(friends = 1)
    @ApiLogin
    @Test
    void friendShouldBePresentInFriendsTable(UserJson user) {
        final String friendUsername = user.testData().friendsUsernames()[0];
       Selenide.open(FriendsPage.URL, FriendsPage.class)
                .checkExistingFriends(friendUsername);
    }

    @User
    @ApiLogin
    @Test
    void friendsTableShouldBeEmptyForNewUser() {
        Selenide.open(FriendsPage.URL, FriendsPage.class)
                .checkExistingFriendsCount(0);
    }

    @User(incomeInvitations = 1)
    @ApiLogin
    @Test
    void incomeInvitationBePresentInFriendsTable(UserJson user) {
        final String incomeInvitationUsername = user.testData().incomeInvitationsUsernames()[0];
        Selenide.open(FriendsPage.URL, FriendsPage.class)
                .checkExistingInvitations(incomeInvitationUsername);
    }

    @User(outcomeInvitations = 1)
    @ApiLogin
    @Test
    void outcomeInvitationBePresentInAllPeoplesTable(UserJson user) {
        final String outcomeInvitationUsername = user.testData().outcomeInvitationsUsernames()[0];

        Selenide.open(PeoplePage.URL, PeoplePage.class)
                .checkInvitationSentToUser(outcomeInvitationUsername);
    }

    @User(friends = 1)
    @ApiLogin
    @Test
    void shouldRemoveFriend(UserJson user) {
        final String userToRemove = user.testData().friendsUsernames()[0];

        Selenide.open(FriendsPage.URL, FriendsPage.class)
                .removeFriend(userToRemove)
                .checkExistingFriendsCount(0);
    }

    @User(incomeInvitations = 1)
    @ApiLogin
    @Test
    void shouldAcceptInvitation(UserJson user) {
        final String userToAccept = user.testData().incomeInvitationsUsernames()[0];

        FriendsPage friendsPage = Selenide.open(FriendsPage.URL, FriendsPage.class)
                .checkExistingInvitationsCount(1)
                .acceptFriendInvitationFromUser(userToAccept)
                .checkExistingInvitationsCount(0);

        Selenide.refresh();

        friendsPage.checkExistingFriendsCount(1)
                .checkExistingFriends(userToAccept);
    }

    @User(incomeInvitations = 1)
    @ApiLogin
    @Test
    void shouldDeclineInvitation(UserJson user) {
        final String userToDecline = user.testData().incomeInvitationsUsernames()[0];

        FriendsPage friendsPage = Selenide.open(FriendsPage.URL, FriendsPage.class)
                .checkExistingInvitationsCount(1)
                .declineFriendInvitationFromUser(userToDecline)
                .checkExistingInvitationsCount(0);

        Selenide.refresh();

        friendsPage.checkExistingFriendsCount(0);

        open(PeoplePage.URL, PeoplePage.class)
                .checkExistingUser(userToDecline);
    }
}
