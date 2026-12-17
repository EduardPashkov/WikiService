package app.wikisearch.service;

import app.wikisearch.wikiexception.*;
import com.fasterxml.jackson.core.JsonProcessingException;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.List;

public class WikiService {
  private static final HttpClient client = HttpClient.newHttpClient();
  private static final ParseResponse parseResponse = new ParseResponse();

  public List<String> search(String query) throws IOException, InterruptedException, WikiException {
    HttpResponse<String> response;

    response = getResponse(query);
    checkStatus(response);

    List<String> articles;

    try {
      articles = parseResponse.getArticles(response.body());
    } catch (JsonProcessingException e) {
      throw new WikiException("WikiException: Invalid Json response");
    }

    return articles;
  }

  private HttpResponse<String> getResponse(String query) throws IOException, InterruptedException {
    String url =
        "https://ru.wikipedia.org/w/api.php?action=query&list=search&utf8=&format=json&srsearch="
            + URLEncoder.encode(query, StandardCharsets.UTF_8);

    HttpRequest request =
        HttpRequest.newBuilder()
            .uri(URI.create(url))
            .GET()
            .header("User-Agent", "WIKISearch")
            .build();

    return client.send(request, HttpResponse.BodyHandlers.ofString());
  }

  private void checkStatus(HttpResponse<String> response) throws WikiException {
    int code = response.statusCode();
    if (code == 200) {
      return;
    }
    if (code == 403) {
      throw new WikiException("WikiException: 403 Forbidden");
    }
    if (code == 404) {
      throw new WikiException("WikiException: 404 Not Found");
    }
    if (code == 429) {
      throw new WikiException("WikiException: Too Many Requests");
    }
    if (code >= 500) {
      throw new WikiException("WikiException: 5xx Server Error");
    }
    throw new WikiException("WikiException: Unknown Error");
  }
}
