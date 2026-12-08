package guru.qa.niffler.model;

import javax.annotation.Nonnull;
import javax.annotation.ParametersAreNonnullByDefault;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@ParametersAreNonnullByDefault
public record TestData(@Nonnull String password,
                       @Nonnull List<UserJson> incomeInvitations,
                       @Nonnull List<UserJson> outcomeInvitations,
                       @Nonnull List<UserJson> friends,
                       @Nonnull List<CategoryJson> categories,
                       @Nonnull List<SpendJson> spendings) {

    public TestData(String password) {
        this(password, new ArrayList<>(), new ArrayList<>(), new ArrayList<>(), new ArrayList<>(), new ArrayList<>());
    }

    public TestData(String password, List<UserJson> friends, List<UserJson> incomeInvitations, List<UserJson> outcomeInvitations) {
        this(password, friends, incomeInvitations, outcomeInvitations, new ArrayList<>(), new ArrayList<>());
    }


    @Nonnull
    public TestData addCategories(List<CategoryJson> categories) {

        List<CategoryJson> newCategories = this.categories;
        for (int i = 0; i < categories.size(); i++) {
            newCategories.add(i, categories.get(i));
        }

        return new TestData(
                this.password,
                this.incomeInvitations,
                this.outcomeInvitations,
                this.friends,
                newCategories,
                this.spendings
        );



    }

    @Nonnull
    public TestData addSpendings(List<SpendJson> spendings) {
        List<SpendJson> newSpendings = this.spendings;
        for (int i = 0; i < spendings.size(); i++) {
            newSpendings.add(i, spendings.get(i));
        }

        return new TestData(
                this.password,
                this.incomeInvitations,
                this.outcomeInvitations,
                this.friends,
                this.categories,
                newSpendings
        );
    }

    @Nonnull
    public TestData addFriends(List<UserJson> friends) {
        List<UserJson> newFriends = Stream.concat(this.friends.stream(), friends.stream())
                .collect(Collectors.toList());

        return new TestData(
                this.password,
                this.incomeInvitations,
                this.outcomeInvitations,
                newFriends,
                this.categories,
                this.spendings
        );
    }

    @Nonnull
    public TestData addIncomeInvitations(List<UserJson> invitations) {
        List<UserJson> newIncomeInvitations = Stream.concat(this.incomeInvitations.stream(), invitations.stream())
                .collect(Collectors.toList());

        return new TestData(
                this.password,
                newIncomeInvitations,
                this.outcomeInvitations,
                this.friends,
                this.categories,
                this.spendings
        );
    }

    @Nonnull
    public TestData addOutcomeInvitations(List<UserJson> outcomeInvitations) {
        List<UserJson> newOutcomeInvitations = Stream.concat(this.outcomeInvitations.stream(), outcomeInvitations.stream())
                .collect(Collectors.toList());

        return new TestData(
                this.password,
                this.incomeInvitations,
                newOutcomeInvitations,
                this.friends,
                this.categories,
                this.spendings
        );
    }

    @Nonnull
    public String[] friendsUsernames() {
        return extractUsernames(friends);
    }

    @Nonnull
    public String[] incomeInvitationsUsernames() {
        return extractUsernames(incomeInvitations);
    }

    @Nonnull
    public String[] outcomeInvitationsUsernames() {
        return extractUsernames(outcomeInvitations);
    }

    @Nonnull
    public String[] categoryDescriptions() {
        return categories.stream().map(CategoryJson::name).toArray(String[]::new);
    }

    @Nonnull
    private String[] extractUsernames(List<UserJson> users) {
        return users.stream().map(UserJson::username).toArray(String[]::new);
    }
}
