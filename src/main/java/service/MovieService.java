
package service;

import api.MovieApi;
import model.Movie;
import model.MovieDetail;
import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class MovieService {

    private final MovieApi movieApi;
    private int currentPage = 1;

    private static final int FIRST_PAGE = 1;
    private static final int LAST_PAGE = 10;

    private int totalResults = 0;

    public MovieService() {
        movieApi = new MovieApi();
    }

    public List<Movie> getCurrentMovies() {
        return getMoviesByPage(currentPage);
    }

    public List<Movie> getMoviesByPage(int page) {

        if (page < FIRST_PAGE) {
            page = FIRST_PAGE;
        }

        if (page > LAST_PAGE) {
            page = LAST_PAGE;
        }
        currentPage = page;
        String response = movieApi.getMovies(page);

        if (response == null || response.isEmpty()) {
            return new ArrayList<>();
        }

        JSONObject json = new JSONObject(response);

        totalResults = json.optInt("total_results", 0);

        JSONArray results = json.optJSONArray("results");

        List<Movie> movies = new ArrayList<>();

        if (results == null) {
            return movies;
        }

        for (int i = 0; i < results.length(); i++) {
            JSONObject movieJson = results.getJSONObject(i);
            movies.add(parseMovie(movieJson));
        }
        return movies;
    }

    public List<Movie> nextPage() {
        if (currentPage < LAST_PAGE) {
            currentPage++;
        }
        return getMoviesByPage(currentPage);
    }

    public List<Movie> previousPage() {
        if (currentPage > FIRST_PAGE) {
            currentPage--;
        }
        return getMoviesByPage(currentPage);
    }

    public List<Movie> goToPage(int page) {
        if (page < FIRST_PAGE || page > LAST_PAGE) {
            throw new IllegalArgumentException("Page must be between 1 and 10.");
        }
        currentPage = page;
        return getMoviesByPage(currentPage);
    }

    public int getCurrentPage() {
        return currentPage;
    }

    public int getTotalResults() {
        return totalResults;
    }

    public MovieDetail getMovieDetail(int movieId) {
        String response = movieApi.getMovieDetail(movieId);
        if (response == null || response.isEmpty()) {
            return null;
        }
        JSONObject json = new JSONObject(response);
        return parseMovieDetail(json);
    }

    public String getTrailerUrl(int movieId) {
        String response = movieApi.getMovieVideos(movieId);

        if (response == null || response.isEmpty()) {
            return null;
        }
        JSONObject json = new JSONObject(response);
        JSONArray results = json.optJSONArray("results");
        if (results == null || results.length() == 0) {
            return null;
        }

        for (int i = 0; i < results.length(); i++) {
            JSONObject video = results.getJSONObject(i);
            String site = video.optString("site", "");
            String type = video.optString("type", "");
            boolean official = video.optBoolean("official", false);
            String key = video.optString("key", "");

            if (site.equalsIgnoreCase("YouTube")
                    && type.equalsIgnoreCase("Trailer")
                    && official
                    && !key.isEmpty()) {
                return "https://www.youtube.com/watch?v=" + key;
            }
        }

        for (int i = 0; i < results.length(); i++) {
            JSONObject video = results.getJSONObject(i);
            String site = video.optString("site", "");
            String type = video.optString("type", "");
            String key = video.optString("key", "");

            if (site.equalsIgnoreCase("YouTube")
                    && type.equalsIgnoreCase("Trailer")
                    && !key.isEmpty()) {
                return "https://www.youtube.com/watch?v=" + key;
            }
        }

        for (int i = 0; i < results.length(); i++) {
            JSONObject video = results.getJSONObject(i);
            String site = video.optString("site", "");
            String key = video.optString("key", "");

            if (site.equalsIgnoreCase("YouTube") && !key.isEmpty()) {
                return "https://www.youtube.com/watch?v=" + key;
            }
        }
        return null;
    }

    private Movie parseMovie(JSONObject obj) {

        int id = obj.optInt("id", -1);
        String title = obj.optString("title", "N/A");
        String releaseDate = obj.optString("release_date", "N/A");
        double rating = obj.optDouble("vote_average", 0.0);
        String genres = parseGenres(obj);
        String origin = parseOrigin(obj);
        String trailerUrl = null;

        return new Movie(
                id,
                title,
                releaseDate,
                rating,
                genres,
                origin,
                trailerUrl
        );
    }

    private MovieDetail parseMovieDetail(JSONObject obj) {

        String title = obj.optString("title", "N/A");
        String originalTitle = obj.optString("original_title", "N/A");
        String releaseDate = obj.optString("release_date", "N/A");
        int runtime = obj.optInt("runtime", 0);
        double voteAverage = obj.optDouble("vote_average", 0.0);
        String genres = parseGenres(obj);
        String origin = parseOrigin(obj);

        return new MovieDetail(
                title,
                originalTitle,
                releaseDate,
                runtime,
                voteAverage,
                genres,
                origin
        );
    }

    private String parseGenres(JSONObject obj) {
        JSONArray genreArray = obj.optJSONArray("genres");

        if (genreArray == null || genreArray.length() == 0) {
            return "N/A";
        }
        StringBuilder genres = new StringBuilder();
        for (int i = 0; i < genreArray.length(); i++) {

            JSONObject genre = genreArray.getJSONObject(i);
            String name = genre.optString("name", "");

            if (name.isEmpty()) {
                continue;
            }
            if (genres.length() > 0) {
                genres.append(", ");
            }
            genres.append(name);
        }
        return genres.length() > 0 ? genres.toString() : "N/A";
    }

    private String parseOrigin(JSONObject obj) {
        JSONArray originArray = obj.optJSONArray("origin_country");

        if (originArray != null && originArray.length() > 0) {
            String origin = originArray.optString(0, "");

            if (!origin.isEmpty()) {
                return origin;
            }
        }

        String language = obj.optString("original_language", "N/A");

        if (language.equalsIgnoreCase("en")) {
            return "US";
        }
        if (language.equalsIgnoreCase("ko")) {
            return "KR";
        }
        if (language.equalsIgnoreCase("ja")) {
            return "JP";
        }
        if (language.equalsIgnoreCase("fr")) {
            return "FR";
        }
        if (language.equalsIgnoreCase("zh")) {
            return "CN";
        }
        if (language.equalsIgnoreCase("es")) {
            return "ES";
        }
        return language.toUpperCase();
    }
}

