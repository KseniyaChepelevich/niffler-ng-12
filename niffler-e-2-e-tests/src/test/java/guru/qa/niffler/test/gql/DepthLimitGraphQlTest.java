package guru.qa.niffler.test.gql;

import com.apollographql.apollo.api.ApolloResponse;
import com.apollographql.java.client.ApolloCall;
import com.apollographql.java.rx2.Rx2Apollo;
import guru.qa.AllPeopleQuery;
import guru.qa.Friends2SubQueriesQuery;
import guru.qa.niffler.jupiter.annotation.ApiLogin;
import guru.qa.niffler.jupiter.annotation.Token;
import guru.qa.niffler.jupiter.annotation.User;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public class DepthLimitGraphQlTest extends BaseGraphQlTest {

    @User
    @Test
    @ApiLogin
    void shouldLimitFriendsSubQueryDepth(@Token String bearerToken) {
        final ApolloCall<Friends2SubQueriesQuery.Data> call = apolloClient.query(new Friends2SubQueriesQuery())
                .addHttpHeader("authorization", "Bearer " + bearerToken);

        final ApolloResponse<Friends2SubQueriesQuery.Data> response = Rx2Apollo.single(call).blockingGet();

        Assertions.assertNotNull(response.errors);
        Assertions.assertFalse(response.errors.isEmpty());

        boolean hasDepthLimitError = response.errors.stream()
                .anyMatch(error -> error.getMessage() != null &&
                        error.getMessage().contains("Can`t fetch over 1 friends sub-queries"));

        Assertions.assertTrue(hasDepthLimitError,
            "Should have depth limit error, but got: " + response.errors);
    }

    @User
    @Test
    @ApiLogin
    void shouldAllowValidFriendsQueryDepth(@Token String bearerToken) {
        final ApolloCall<AllPeopleQuery.Data> call = apolloClient.query(new AllPeopleQuery())
                .addHttpHeader("authorization", "Bearer " + bearerToken);

        final ApolloResponse<AllPeopleQuery.Data> response = Rx2Apollo.single(call).blockingGet();

        Assertions.assertNotNull(response.data);
        Assertions.assertNull(response.errors);
        Assertions.assertNotNull(response.data.allPeople);
    }
}



