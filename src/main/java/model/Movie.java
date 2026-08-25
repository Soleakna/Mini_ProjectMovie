package model;

public class Movie {

    private int id;
    private String title;
    private String releaseDate;
    private double rating;
    private String genres;
    private String origin;
    private String trailerUrl;

    public Movie(int id, String title, String releaseDate, double rating, String genres, String origin, String trailerUrl) {
        this.id = id;
        this.title = title;
        this.releaseDate = releaseDate;
        this.rating = rating;
        this.genres = genres;
        this.origin = origin;
        this.trailerUrl = trailerUrl;
    }

    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getReleaseDate() {
        return releaseDate;
    }

    public double getRating() {
        return rating;
    }

    public String getGenres() {
        return genres;
    }

    public String getOrigin() {
        return origin;
    }

    public String getTrailerUrl() {
        return trailerUrl;
    }
}