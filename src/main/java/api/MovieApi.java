
package api;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class MovieApi {

    private static final String BASE_URL = "https://api.themoviedb.org/3";
    private static final String ACCESS_TOKEN = "eyJhbGciOiJIUzI1NiJ9.eyJhdWQiOiI0ODg3NGFhZDljNzdlZWJkMDkzYWY5MWNkNzUxNzZlMCIsIm5iZiI6MTc4NjMwMDE2MC42MzUsInN1YiI6IjZhNzhjNzAwMmIyMTYzYTM0MzRmZjFmMyIsInNjb3BlcyI6WyJhcGlfcmVhZCJdLCJ2ZXJzaW9uIjoxfQ.AQwae1pBs78sMVE8cKXxgau2Zgh-9MvWyhb646MeMnU";
    private final HttpClient httpClient;

    public MovieApi() {
        httpClient = HttpClient.newHttpClient();
    }

    public String getMovies(int page) {
        String url = BASE_URL + "/movie/popular" + "?page=" + page;
        return sendGetRequest(url);
    }

    public String getMovieDetail(int movieId) {
        String url = BASE_URL + "/movie/" + movieId;
        return sendGetRequest(url);
    }

    public String getMovieVideos(int movieId) {
        String url = BASE_URL + "/movie/" + movieId + "/videos";
        return sendGetRequest(url);
    }

    private String sendGetRequest(String url) {
        try {
            HttpRequest request =
                    HttpRequest.newBuilder()
                            .uri(URI.create(url))
                            .header("Authorization", "Bearer " + ACCESS_TOKEN)
                            .header("accept", "application/json")
                            .GET()
                            .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() >= 200 && response.statusCode() < 300) {
                return response.body();
            }
            System.out.println();
            System.out.println("HTTP Error: " + response.statusCode());
            System.out.println(response.body());
        } catch (IOException e) {
            System.out.println();
            System.out.println("Connection error: " + e.getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println();
            System.out.println("Request interrupted.");
        }
        return null;
    }
}
