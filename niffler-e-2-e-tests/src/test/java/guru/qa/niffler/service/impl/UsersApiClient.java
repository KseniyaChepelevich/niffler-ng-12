package guru.qa.niffler.service.impl;

import guru.qa.niffler.api.AuthApi;
import guru.qa.niffler.api.UserdataApi;
import guru.qa.niffler.api.core.ThreadSafeCookieStore;
import guru.qa.niffler.config.Config;
import guru.qa.niffler.model.FriendshipStatus;
import guru.qa.niffler.model.TestData;
import guru.qa.niffler.model.UserJson;
import guru.qa.niffler.service.RestClient;
import guru.qa.niffler.service.UserClient;
import io.qameta.allure.Step;
import org.jetbrains.annotations.NotNull;
import retrofit2.Response;

import javax.annotation.Nonnull;
import javax.annotation.ParametersAreNonnullByDefault;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

import static guru.qa.niffler.utils.RandomDataUtils.randomUsername;
import static java.util.Objects.requireNonNull;
import static org.junit.jupiter.api.Assertions.assertEquals;

@ParametersAreNonnullByDefault
public class UsersApiClient implements UserClient {

    private static final Config CFG = Config.getInstance();
    private static final String defaultPassword = "12345";

    private final AuthApi authApi = new RestClient.EmtyRestClient(CFG.authUrl()).create(AuthApi.class);
    private final UserdataApi userdataApi = new RestClient.EmtyRestClient(CFG.userdataUrl()).create(UserdataApi.class);

    @NotNull
    @Override
    @Step("Crete user using API")
    public UserJson createUser(String username, String password) {
        try {
            authApi.requestRegisterForm().execute();
            authApi.register(
                    username,
                    password,
                    password,
                    ThreadSafeCookieStore.INSTANCE.cookieValue("XSRF-TOKEN")
            ).execute();
            UserJson createdUser = requireNonNull(userdataApi.currentUser(username).execute().body());
            return createdUser.addTestData(
                    new TestData(
                            password
                    )
            );
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @Nonnull
    @Override
    public List<UserJson> createIncomeInvitation(UserJson targetUser, int count) {
        final List<UserJson> result = new ArrayList<>();
        if (count > 0) {
            for (int i = 0; i < count; i++) {
                final String username = randomUsername();
                final UserJson newUser;
                try {
                    newUser = createUser(username, defaultPassword);
                    result.add(newUser);
                    Response<UserJson> response = userdataApi.sendInvitation(
                            newUser.username(),
                            targetUser.username()
                    ).execute();
                    assertEquals(200, response.code());
                } catch (IOException e) {
                    throw new RuntimeException("Failed to create incomeInvitation for: " + targetUser.username(), e);
                }
            }
        }
        return result;
    }

    @Nonnull
    @Override
    public List<UserJson> createOutcomeInvitation(UserJson targetUser, int count) {
        final List<UserJson> result = new ArrayList<>();
        if (count > 0) {
            for (int i = 0; i < count; i++) {
                final String username = randomUsername();
                final UserJson newUser;
                try {
                    newUser = createUser(username, defaultPassword);
                    result.add(newUser);
                    Response<UserJson> response = userdataApi.sendInvitation(
                            targetUser.username(),
                            newUser.username()
                    ).execute();

                    assertEquals(200, response.code());
                } catch (IOException e) {
                    throw new RuntimeException("Failed to create outcomeInvitation for: " + targetUser.username(), e);
                }

            }
        }
        return result;
    }

    @Nonnull
    @Override
    public List<UserJson> createFriends(UserJson targetUser, int count) {
        final List<UserJson> result = new ArrayList<>();
        if (count > 0) {
            for (int i = 0; i < count; i++) {
                final String username = randomUsername();
                final UserJson newUser;
                try {
                    newUser = createUser(username, defaultPassword);
                    result.add(newUser);
                    userdataApi.sendInvitation(
                            newUser.username(),
                            targetUser.username()
                    ).execute();
                    Response<UserJson> response = userdataApi.acceptInvitation(targetUser.username(), username).execute();
                    assertEquals(200, response.code());

                } catch (IOException e) {
                    throw new RuntimeException("Failed to create friend for: " + targetUser.username(), e);
                }

            }
        }
        return result;
    }

    @Override
    public Optional<UserJson> findById(UUID id) {
        return Optional.empty();
    }

    @Override
    public Optional<UserJson> findByUsername(String username) {
        return Optional.empty();
    }

    @Override
    public UserJson createUserWithAuthorities(UserJson user) {
        return null;
    }

    @Override
    public UserJson update(UserJson user) {
        return null;
    }

    @Override
    public void delete(UserJson user) {
    }

    @Override
    public List<UserJson> getFriends(String username, String searchQuery) {
        return fetchAndFilter(username, searchQuery, FriendshipStatus.FRIEND);

    }




    public List<UserJson> getIncomeInvitations(String username, String searchQuery) {
        return fetchAndFilter(username, searchQuery, FriendshipStatus.INVITE_RECEIVED);

    }

    public List<UserJson> getOutcomeInvitations(String username, String searchQuery) {
        return fetchAndFilter(username, searchQuery, FriendshipStatus.INVITE_SENT);

    }

    @Override
    public List<UserJson> getAllUsers(String username, String searchQuery) {
        final Response<List<UserJson>> response;

        try {
            response = userdataApi.allUsers(username, searchQuery).execute();
            if (response.isSuccessful() && response.body() != null) {
                return response.body();
            }
            return List.of();
        } catch (IOException e) {
            throw new RuntimeException("Failed to get all users for: " + username, e);
        }

    }

    @Override
    public List<UserJson> findAll() {
        return List.of();
    }

    private List<UserJson> fetchAndFilter(String username, String searchQuery, FriendshipStatus targetStatus) {
        try {
            Response<List<UserJson>> response = userdataApi.friends(username, searchQuery).execute();
            if (response.isSuccessful() && response.body() != null) {
                return response.body().stream()
                        .filter(user -> user.friendshipStatus() == targetStatus)
                        .collect(Collectors.toList());
            }
            return List.of();
        } catch (IOException e) {
            throw new RuntimeException("Failed to get users with status " + targetStatus + " for: " + username, e);
        }
    }
}
