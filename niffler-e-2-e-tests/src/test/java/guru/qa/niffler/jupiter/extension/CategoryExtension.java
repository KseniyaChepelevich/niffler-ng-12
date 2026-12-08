package guru.qa.niffler.jupiter.extension;

import guru.qa.niffler.jupiter.annotation.Category;
import guru.qa.niffler.jupiter.annotation.User;
import guru.qa.niffler.model.CategoryJson;
import guru.qa.niffler.model.UserJson;
import guru.qa.niffler.service.impl.SpendDbClient;
import org.apache.commons.lang3.ArrayUtils;
import org.junit.jupiter.api.extension.BeforeEachCallback;
import org.junit.jupiter.api.extension.AfterEachCallback;
import org.junit.jupiter.api.extension.ParameterResolver;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.ParameterContext;
import org.junit.jupiter.api.extension.ParameterResolutionException;
import org.junit.platform.commons.support.AnnotationSupport;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static guru.qa.niffler.utils.RandomDataUtils.randomCategoryName;

public class CategoryExtension implements BeforeEachCallback, ParameterResolver, AfterEachCallback {
    public static final ExtensionContext.Namespace NAMESPACE = ExtensionContext.Namespace.create(CategoryExtension.class);
    private final SpendDbClient spendClient = new SpendDbClient();

    @Override
    public void beforeEach(ExtensionContext context) throws Exception {
        AnnotationSupport.findAnnotation(context.getRequiredTestMethod(), User.class)
                .ifPresent(userAnno -> {
                    if (ArrayUtils.isNotEmpty(userAnno.categories())) {

                        final Optional<UserJson> testUser = UserExtension.createdUser();
                        final String username = testUser.isPresent()
                                ? testUser.get().username()
                                : userAnno.username();

                        final List<CategoryJson> result = new ArrayList<>();

                        for (Category categoryAnno : userAnno.categories()) {
                            CategoryJson category = new CategoryJson(
                                    null,
                                    "".equals(categoryAnno.name()) ? randomCategoryName() : categoryAnno.name(),
                                    username,
                                    categoryAnno.archived()
                            );
                            CategoryJson created = spendClient.createCategory(category);

                            if (categoryAnno.archived()) {
                                CategoryJson archivedCategory = new CategoryJson(
                                        created.id(),
                                        created.name(),
                                        created.username(),
                                        true
                                );
                                created = spendClient.updateCategory(archivedCategory);
                            }
                            result.add(created);
                        }
                        context.getStore(NAMESPACE).put(context.getUniqueId(), result);

                        if (testUser.isPresent()) {
                            UserJson user = testUser.get();
                            UserJson enriched = user.addTestData(user.testData().addCategories(result));
                            UserExtension.setUser(enriched);
                        }
                    }
                });
    }

    @Override
    public boolean supportsParameter(ParameterContext parameterContext, ExtensionContext extensionContext) throws ParameterResolutionException {
        return parameterContext.getParameter().getType().isAssignableFrom(CategoryJson.class) ||
                parameterContext.getParameter().getType().isAssignableFrom(List.class);
    }

    @Override
    public Object resolveParameter(ParameterContext parameterContext, ExtensionContext extensionContext) throws ParameterResolutionException {
        List<CategoryJson> categories = getCategories(extensionContext);
        if (categories == null) {
            categories = Collections.emptyList();
        }

        if (parameterContext.getParameter().getType().isAssignableFrom(CategoryJson.class)) {
            return categories.isEmpty() ? null : categories.get(0);
        }
        return categories;
    }


    @Override
    public void afterEach(ExtensionContext context) throws Exception {
        for (CategoryJson category : getCategories(context)) {
            spendClient.deleteCategory(category);
        }

    }

    public static List<CategoryJson> getCategories(ExtensionContext context) {
        Object stored = context.getStore(NAMESPACE).get(context.getUniqueId());
        if (stored instanceof List) {
            return (List<CategoryJson>) stored;
        }
        return List.of();
    }
}
