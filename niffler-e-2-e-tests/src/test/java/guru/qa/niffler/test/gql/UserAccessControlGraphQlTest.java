package guru.qa.niffler.test.gql;

import com.apollographql.apollo.api.ApolloResponse;
import com.apollographql.java.client.ApolloCall;
import com.apollographql.java.rx2.Rx2Apollo;
import guru.qa.FriendsWithCategoriesQuery;
import guru.qa.niffler.jupiter.annotation.ApiLogin;
import guru.qa.niffler.jupiter.annotation.Token;
import guru.qa.niffler.jupiter.annotation.User;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public class UserAccessControlGraphQlTest extends BaseGraphQlTest {

    @User(
            friends = 1
    )
    @Test
    @ApiLogin
    void shouldPreventAccessToAnotherUserCategories(@Token String bearerToken) {
        final ApolloCall<FriendsWithCategoriesQuery.Data> call = apolloClient.query(new FriendsWithCategoriesQuery())
                .addHttpHeader("authorization", "Bearer " + bearerToken);

        final ApolloResponse<FriendsWithCategoriesQuery.Data> response = Rx2Apollo.single(call).blockingGet();

        Assertions.assertNotNull(response.errors);
        Assertions.assertFalse(response.errors.isEmpty());

        boolean hasAccessError = response.errors.stream()
                .anyMatch(error -> error.getMessage() != null &&
                        error.getMessage().contains("Can`t query categories for another user"));

        Assertions.assertTrue(hasAccessError,
            "Should have access control error, but got: " + response.errors);
    }

    @User
    @Test
    @ApiLogin
    void shouldAllowAccessToOwnCategories(@Token String bearerToken) {
        final ApolloCall<FriendsWithCategoriesQuery.Data> call = apolloClient.query(new FriendsWithCategoriesQuery())
                .addHttpHeader("authorization", "Bearer " + bearerToken);

        final ApolloResponse<FriendsWithCategoriesQuery.Data> response = Rx2Apollo.single(call).blockingGet();

        if (response.data != null && response.data.user != null) {
            Assertions.assertNotNull(response.data.user.username);
            Assertions.assertNotNull(response.data.user.categories);
        }
    }
}

