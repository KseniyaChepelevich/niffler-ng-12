package guru.qa.niffler.utils;

import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.nio.charset.Charset;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.regex.Pattern;

@Slf4j
public class OAuthUtils {
    private static final SecureRandom secureRandom = new SecureRandom();
    private static final int VERIFIER_BYTE_LENGTH = 32;
    private static final String ALGORITHM = "SHA-256";
    private static final Pattern SAFE_PATTERN = Pattern.compile("^[A-Za-z0-9._~-]+$");


    private OAuthUtils() {
    }

    public static String generateCodeVerifier() {
        byte[] values = new byte[VERIFIER_BYTE_LENGTH];
        secureRandom.nextBytes(values);
        String codeVerifier = Base64.getUrlEncoder().withoutPadding().encodeToString(values);
        return codeVerifier;

    }

    @SneakyThrows
    public static String generateCodeChallenge(String codeVerifier) {
        MessageDigest messageDigest = MessageDigest.getInstance(ALGORITHM);
        byte[] bytes = codeVerifier.getBytes(Charset.forName("US-ASCII"));
        messageDigest.update(bytes, 0, bytes.length);
        byte[] digest = messageDigest.digest();
        String codeChallenge = Base64.getUrlEncoder().withoutPadding().encodeToString(digest);
        return codeChallenge;

    }

    public static String extractCodeFromUrl(String location) {
        String code = StringUtils.substringAfter(location, "code=");
        if (code.contains("&")) {
            code = StringUtils.substringBefore(code, "&");
        }
        return code;
    }
}
