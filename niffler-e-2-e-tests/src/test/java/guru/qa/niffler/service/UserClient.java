package guru.qa.niffler.service;

import guru.qa.niffler.model.UserJson;
import guru.qa.niffler.service.impl.UsersApiClient;
import guru.qa.niffler.service.impl.UsersDbClient;

import javax.annotation.Nonnull;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UserClient {
    @Nonnull
    static UserClient getInstance() {
        return "api".equals(System.getProperty("client.impl"))
                ? new UsersApiClient()
                : new UsersDbClient();
    }

    @Nonnull
    UserJson createUser(String username, String password);

    @Nonnull
    List<UserJson> createIncomeInvitation(UserJson targetUser, int count);

    @Nonnull
    List<UserJson> createOutcomeInvitation(UserJson targetUser, int count);

    @Nonnull
    List<UserJson> createFriends(UserJson targetUser, int count);

    Optional<UserJson> findById(UUID id);

    Optional<UserJson> findByUsername(String username);
    UserJson createUserWithAuthorities(UserJson user);
    UserJson update(UserJson user);

    void delete(UserJson user);

    List<UserJson> getFriends(String username, String searchQuery);

    List<UserJson> getAllUsers(String username, String searchQuery);

    List<UserJson> findAll();
}
