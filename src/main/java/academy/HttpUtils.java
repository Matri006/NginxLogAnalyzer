package academy;

import java.util.Map;

public class HttpUtils {
    private static final Map<Integer, String> codes = Map.of(
            200, "OK",
            400, "Bad Request",
            401, "Unauthorized",
            403, "Forbidden",
            404, "Not Found",
            500, "Internal Server Error",
            502, "Bad Gateway",
            503, "Service Unavailable");

    public static String getName(int code) {
        return codes.getOrDefault(code, "Unknown");
    }
}
