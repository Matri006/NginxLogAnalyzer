package academy;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FileResolver {
    private final HttpClient httpClient = HttpClient.newHttpClient();

    public List<String> resolveOne(String path) throws IOException {
        if(isUrl(path)) return loadFromUrl(path);
        else return loadFromFile(path);
    }

    public Map<String, List<String>> resolveMany(List<String> paths) throws IOException {
        Map<String, List<String>> res = new HashMap<>();
        for(String path: paths){
            List<String> lines = resolveOne(path);
            res.put(path, lines);
        }
        return res;
    }

    private boolean isUrl(String path) {
        return (path.startsWith("http://") || path.startsWith("https://"));
    }

    private List<String> loadFromUrl(String url){
        try{
            HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .build();
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if(response.statusCode() != 200) throw new RuntimeException("Ошибка загрузки из " + url + ", код ошибки: " + response.statusCode());
            List<String> res = new ArrayList<>();
            for(String line: response.body().split("\n")){
                res.add(line);
            }
            return res;
        } catch (IOException | InterruptedException e) {
            throw new RuntimeException("Ошибка загрузки файла из " + url, e);
        }
    }
    private List<String> loadFromFile(String path) throws IOException {
        try {
            Path p = Path.of(path);
            List<String> lines = Files.readAllLines(p, StandardCharsets.UTF_8);
            List<String> res = new ArrayList<>();
            for(String line: lines){
                res.add(line);
            }
            return res;
        } catch (IOException e){
            throw new IOException("Не удалось прочитать файл " + path, e);
        }
    }

}
