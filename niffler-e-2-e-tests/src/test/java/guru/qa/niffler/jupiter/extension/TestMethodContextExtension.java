package guru.qa.niffler.jupiter.extension;

import guru.qa.niffler.api.core.ThreadSafeCookieStore;
import org.junit.jupiter.api.extension.AfterEachCallback;
import org.junit.jupiter.api.extension.BeforeEachCallback;
import org.junit.jupiter.api.extension.ExtensionContext;

public class TestMethodContextExtension implements BeforeEachCallback, AfterEachCallback {

    private static final ThreadLocal<ExtensionContext> store = new ThreadLocal<>();

    @Override
    public void beforeEach(ExtensionContext context) throws Exception {
        ThreadSafeCookieStore.INSTANCE.clear();
        store.set(context);
    }

    @Override
    public void afterEach(ExtensionContext context) throws Exception {
        store.remove();
        ThreadSafeCookieStore.INSTANCE.clear();

    }

    public static ExtensionContext context() {
        return store.get();
    }

}
