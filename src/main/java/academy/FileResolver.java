package academy;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class FileResolver {
    private final HttpClient httpClient = HttpClient.newHttpClient();

    public List<String> resolveOne(String path) throws IOException {
        if (isUrl(path)) return loadFromUrl(path);
        else return loadFromFile(path);
    }

    public Map<String, List<String>> resolveMany(List<String> paths) throws IOException {
        Map<String, List<String>> res = new HashMap<>();
        for (String path : paths) {
            if (path.contains("*")) res.putAll(resolveMask(path));
            else {
                List<String> lines = resolveOne(path);
                res.put(path, lines);
            }
        }
        return res;
    }

    private Map<String, List<String>> resolveMask(String pattern) throws IOException {
        Map<String, List<String>> out = new HashMap<>();
        Path path = Path.of(pattern);
        Path dir = Optional.ofNullable(path.getParent()).orElse(Path.of("."));
        String mask = path.getFileName().toString();
        boolean found = false;
        try (DirectoryStream<Path> stream = Files.newDirectoryStream(dir, mask)) {
            for (Path file : stream) {
                if (file == null) continue;
                List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
                out.put(file.getFileName().toString(), lines);
                found = true;
            }
        } catch (IOException e) {
            throw new IOException("Не удалось прочитать файлы по шаблону " + pattern, e);
        }
        if (!found) {
            throw new IOException("Не удалось прочитать файл " + pattern);
        }
        return out;
    }

    private boolean isUrl(String path) {
        return path.startsWith("http://") || path.startsWith("https://");
    }

    private List<String> loadFromUrl(String url) throws IOException {
        try {
            HttpRequest request = HttpRequest.newBuilder().uri(URI.create(url)).build();
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200)
                throw new IOException("Ошибка загрузки из " + url + ", код ошибки: " + response.statusCode());
            List<String> res = new ArrayList<>();
            for (String line : response.body().split("\n")) {
                res.add(line);
            }
            return res;
        } catch (InterruptedException e) {
            throw new IOException("Ошибка загрузки файла из " + url, e);
        }
    }

    private List<String> loadFromFile(String path) throws IOException {
        Path p = Path.of(path);
        List<String> lines = Files.readAllLines(p, StandardCharsets.UTF_8);
        List<String> res = new ArrayList<>();
        for (String line : lines) {
            res.add(line);
        }
        return res;
    }
}
