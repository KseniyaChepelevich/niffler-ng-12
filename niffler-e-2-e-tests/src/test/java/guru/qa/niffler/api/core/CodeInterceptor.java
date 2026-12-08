package guru.qa.niffler.api.core;

import guru.qa.niffler.config.Config;
import guru.qa.niffler.jupiter.extension.ApiLoginExtension;
import okhttp3.Interceptor;
import okhttp3.Response;
import org.apache.commons.lang3.StringUtils;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;
import java.io.IOException;
import java.util.Objects;
import java.util.regex.Pattern;

public class CodeInterceptor implements Interceptor{
    private static final ThreadLocal<String> codeHolder = new ThreadLocal<>();
    private static final Config CFG = Config.getInstance();

    private static final Pattern CODE_PATTERN = Pattern.compile("[?&]code=([^&]+)");

    @NotNull
    @Override
    public Response intercept(@NotNull Chain chain) throws IOException {
        final Response response = chain.proceed(chain.request());

        if (response.isRedirect()) {
            String location = Objects.requireNonNull(response.header("Location"));

            if (location.contains("code=")) {
                ApiLoginExtension.setCode(
                        StringUtils.substringAfter(
                                location, "code="
                        )
                );

                codeHolder.set(
                        StringUtils.substringAfter(
                                location, "code="
                        )
                );
                }
            }

        return response;
    }

    @Nullable
    public static String getCodeAndClear() {
        String code = codeHolder.get();
        codeHolder.remove();
        return code;
    }
}
