
package model;

public class MovieDetail {

    private String title;
    private String originalTitle;
    private String releaseDate;
    private int runtime;
    private double voteAverage;
    private String genres;
    private String origin;

    public MovieDetail(String title, String originalTitle, String releaseDate, int runtime, double voteAverage, String genres, String origin) {;
        this.title = title;
        this.originalTitle = originalTitle;
        this.releaseDate = releaseDate;
        this.runtime = runtime;
        this.voteAverage = voteAverage;
        this.genres = genres;
        this.origin = origin;
    }

    public String getTitle() {
        return title;
    }

    public String getOriginalTitle() {
        return originalTitle;
    }

    public String getReleaseDate() {
        return releaseDate;
    }

    public int getRuntime() {
        return runtime;
    }

    public double getVoteAverage() {
        return voteAverage;
    }

    public String getGenres() {
        return genres;
    }

    public String getOrigin() {
        return origin;
    }
}

