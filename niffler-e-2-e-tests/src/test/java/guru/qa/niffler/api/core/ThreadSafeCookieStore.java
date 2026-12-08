package guru.qa.niffler.api.core;

import java.net.CookieManager;
import java.net.CookieStore;
import java.net.HttpCookie;
import java.net.URI;
import java.util.List;

public enum ThreadSafeCookieStore implements CookieStore {
    INSTANCE;

    private final ThreadLocal<CookieStore> threadSafeCookieStore = ThreadLocal.withInitial(
            ThreadSafeCookieStore::inMeemoryCookieStore
    );

    private static CookieStore inMeemoryCookieStore() {
        return new CookieManager().getCookieStore();
    }


    @Override
    public void add(URI uri, HttpCookie cookie) {
        threadSafeCookieStore.get().add(uri, cookie);
    }


    @Override
    public List<HttpCookie> get(URI uri) {
        return threadSafeCookieStore.get().get(uri);
    }

    @Override
    public List<HttpCookie> getCookies() {
        return threadSafeCookieStore.get().getCookies();
    }

    @Override
    public List<URI> getURIs() {
        return threadSafeCookieStore.get().getURIs();
    }

    @Override
    public boolean remove(URI uri, HttpCookie cookie) {
        return threadSafeCookieStore.get().remove(uri, cookie);
    }

    @Override
    public boolean removeAll() {
        return threadSafeCookieStore.get().removeAll();
    }

    public String cookieValue(String cookieName) {
        return getCookies().stream()
                .filter(c -> c.getName().equals(cookieName))
                .map(HttpCookie::getValue)
                .findFirst()
                .orElseThrow();
    }
    public void clear() {
        threadSafeCookieStore.remove();
    }

}
