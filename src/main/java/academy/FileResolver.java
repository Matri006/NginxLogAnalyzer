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
import java.util.List;

public class FileResolver {
    private final HttpClient httpClient = HttpClient.newHttpClient();

    public List<Log> resolveOne(String path) throws IOException {
        if(isUrl(path)) return loadFromUrl(path);
        else return loadFromFile(path);
    }

    public List<Log> resolveMany(String[] paths) throws IOException {
        List<Log> res = new ArrayList<>();
        for(String path: paths){
            res.addAll(resolveOne(path));
        }
        return res;
    }

    private boolean isUrl(String path) {
        return (path.startsWith("http://") || path.startsWith("https://"));
    }

    private List<Log> loadFromUrl(String url){
        try{
            HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .build();
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if(response.statusCode() != 200) throw new RuntimeException("Ошибка загрузки из " + url + ", код ошибки: " + response.statusCode());
            List<Log> res = new ArrayList<>();
            for(String line: response.body().split("\n")){
                res.add(new Log(line, url));
            }
            return res;
        } catch (IOException | InterruptedException e) {
            throw new RuntimeException("Ошибка загрузки файла из " + url, e);
        }
    }
    private List<Log> loadFromFile(String path) throws IOException {
        try {
            Path p = Path.of(path);
            List<String> lines = Files.readAllLines(p, StandardCharsets.UTF_8);
            List<Log> res = new ArrayList<>();
            for(String line: lines){
                res.add(new Log(line, path));
            }
            return res;
        } catch (IOException e){
            throw new IOException("Не удалось прочитать файл " + path, e);
        }
    }

}
