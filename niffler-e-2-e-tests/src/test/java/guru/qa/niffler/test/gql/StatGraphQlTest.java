package guru.qa.niffler.test.gql;

import com.apollographql.apollo.api.ApolloResponse;
import com.apollographql.java.client.ApolloCall;
import com.apollographql.java.rx2.Rx2Apollo;
import guru.qa.StatQuery;
import guru.qa.niffler.jupiter.annotation.ApiLogin;
import guru.qa.niffler.jupiter.annotation.User;
import guru.qa.niffler.jupiter.annotation.Token;
import guru.qa.niffler.jupiter.annotation.Category;
import guru.qa.niffler.jupiter.annotation.Spending;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.stream.Collectors;

public class StatGraphQlTest extends BaseGraphQlTest{



    @User
    @Test
    @ApiLogin
    void statTest(@Token String bearerToken) {

        final ApolloCall<StatQuery.Data> currenciesCall = apolloClient.query(StatQuery.builder()
                        .filterCurrency(null)
                        .statCurrency(null)
                        .filterPeriod(null)
                        .build())
                .addHttpHeader("authorization", "Bearer " + bearerToken);

        final ApolloResponse<StatQuery.Data> response = Rx2Apollo.single(currenciesCall).blockingGet();
        final StatQuery.Data data = response.dataOrThrow();
      StatQuery.Stat result = data.stat;
        Assertions.assertEquals(
                0.0,
                result.total
        );

    }


    @User(
            categories = @Category(
                    archived = true
            ),
            spendings = @Spending(
                    description = "Новое обучение",
                    category = "Обучение",
                    amount = 90000)
    )
    @Test
    @ApiLogin
    void shouldHandleArchivedCategories(@Token String bearerToken) {
        final ApolloCall<StatQuery.Data> call = apolloClient.query(StatQuery.builder()
                        .filterCurrency(null)
                        .statCurrency(null)
                        .filterPeriod(null)
                        .build())
                .addHttpHeader("authorization", "Bearer " + bearerToken);

        final ApolloResponse<StatQuery.Data> response = Rx2Apollo.single(call).blockingGet();
        final StatQuery.Data data = response.dataOrThrow();
        List<String> stateCategoryName = data.stat.statByCategories.stream()
                .map(stat -> stat.categoryName)
                .collect(Collectors.toList());
        Assertions.assertTrue(stateCategoryName.contains("Обучение"));
    }

    @User(
            categories = @Category(
                    archived = false
            ),
            spendings = @Spending(
                    description = "Новое обучение",
                    category = "Обучение",
                    amount = 90000)
    )
    @Test
    @ApiLogin
    void shouldHandleNonArchivedCategories(@Token String bearerToken) {
        final ApolloCall<StatQuery.Data> call = apolloClient.query(StatQuery.builder()
                        .filterCurrency(null)
                        .statCurrency(null)
                        .filterPeriod(null)
                        .build())
                .addHttpHeader("authorization", "Bearer " + bearerToken);

        final ApolloResponse<StatQuery.Data> response = Rx2Apollo.single(call).blockingGet();
        final StatQuery.Data data = response.dataOrThrow();
        List<String> stateCategoryName = data.stat.statByCategories.stream()
                .map(stat -> stat.categoryName)
                .collect(Collectors.toList());
        Assertions.assertTrue(stateCategoryName.contains("Обучение"));
    }

    @User(
            categories = @Category(
                    archived = false
            ),
            spendings = @Spending(
                    description = "Новое обучение",
                    category = "Обучение",
                    amount = 54390.10,
                    currency = guru.qa.niffler.model.CurrencyValues.RUB)
    )
    @Test
    @ApiLogin
    void shouldHandleStateInRub(@Token String bearerToken) {
        final ApolloCall<StatQuery.Data> call = apolloClient.query(StatQuery.builder()
                        .filterCurrency(null)
                        .statCurrency(guru.qa.type.CurrencyValues.RUB)
                        .filterPeriod(null)
                        .build())
                .addHttpHeader("authorization", "Bearer " + bearerToken);

        final ApolloResponse<StatQuery.Data> response = Rx2Apollo.single(call).blockingGet();

        final StatQuery.Data data = response.dataOrThrow();

        Assertions.assertEquals(54390.10, data.stat.total);
    }

    @User(
            categories = @Category(
                    archived = false
            ),
            spendings = @Spending(
                    description = "Новое обучение",
                    category = "Обучение",
                    amount = 54390.10,
                    currency = guru.qa.niffler.model.CurrencyValues.USD)
    )
    @Test
    @ApiLogin
    void shouldHandleStateInUsd(@Token String bearerToken) {
        final ApolloCall<StatQuery.Data> call = apolloClient.query(StatQuery.builder()
                        .filterCurrency(null)
                        .statCurrency(guru.qa.type.CurrencyValues.USD)
                        .filterPeriod(null)
                        .build())
                .addHttpHeader("authorization", "Bearer " + bearerToken);

        final ApolloResponse<StatQuery.Data> response = Rx2Apollo.single(call).blockingGet();

        final StatQuery.Data data = response.dataOrThrow();

        Assertions.assertEquals(54390.10, data.stat.total);
    }

    @User(
            categories = @Category(
                    archived = false
            ),
            spendings = @Spending(
                    description = "Новое обучение",
                    category = "Обучение",
                    amount = 54390.10,
                    currency = guru.qa.niffler.model.CurrencyValues.EUR)
    )
    @Test
    @ApiLogin
    void shouldHandleStateInEUR(@Token String bearerToken) {
        final ApolloCall<StatQuery.Data> call = apolloClient.query(StatQuery.builder()
                        .filterCurrency(null)
                        .statCurrency(guru.qa.type.CurrencyValues.EUR)
                        .filterPeriod(null)
                        .build())
                .addHttpHeader("authorization", "Bearer " + bearerToken);

        final ApolloResponse<StatQuery.Data> response = Rx2Apollo.single(call).blockingGet();

        final StatQuery.Data data = response.dataOrThrow();

        Assertions.assertEquals(54390.10, data.stat.total);
    }

    @User(
            categories = @Category(
                    archived = false
            ),
            spendings = @Spending(
                    description = "Новое обучение",
                    category = "Обучение",
                    amount = 54390.10,
                    currency = guru.qa.niffler.model.CurrencyValues.KZT)
    )
    @Test
    @ApiLogin
    void shouldHandleStateInKZT(@Token String bearerToken) {
        final ApolloCall<StatQuery.Data> call = apolloClient.query(StatQuery.builder()
                        .filterCurrency(null)
                        .statCurrency(guru.qa.type.CurrencyValues.KZT)
                        .filterPeriod(null)
                        .build())
                .addHttpHeader("authorization", "Bearer " + bearerToken);

        final ApolloResponse<StatQuery.Data> response = Rx2Apollo.single(call).blockingGet();

        final StatQuery.Data data = response.dataOrThrow();

        Assertions.assertEquals(54390.10, data.stat.total);
    }

}
