
package ui;

import model.Movie;
import model.MovieDetail;
import service.MovieService;

import java.awt.Desktop;
import java.net.URI;
import java.util.List;
import java.util.Scanner;

public class MovieMenu {

    private final MovieService movieService;
    private final Scanner scanner;

    public MovieMenu() {
        movieService = new MovieService();
        scanner = new Scanner(System.in);
    }

    public void start() {
        printWelcome();
        displayMovies();
        while (true) {
            displayMenu();
            System.out.print("[-] Choose an option: ");
            String choice = scanner.nextLine().trim().toLowerCase();
            switch (choice) {
                case "n":
                    handleNextPage();
                    break;
                case "p":
                    handlePreviousPage();
                    break;
                case "g":
                    handleGoToPage();
                    break;
                case "md":
                    handleMovieDetail();
                    break;
                case "t":
                    handleTrailer();
                    break;
                case "b":
                    movieService.goToPage(1);
                    displayMovies();
                    break;
                case "e":
                    System.out.println();
                    System.out.println("Goodbye!");
                    scanner.close();
                    return;
                default:
                    System.out.println();
                    System.out.println("Invalid option, try again.");
            }
        }
    }


    private void printWelcome() {
        System.out.println(
                " _      ____  _     _  _____   ____  _____ ____  ____  ____ _    \n" +
                        "/ \\__/|/  _ \\/ \\ |\\/ \\/  __/  / ___\\/  __//  _ \\/  __\\/   _Y \\ /|\n" +
                        "| |\\/||| / \\|| | //| ||  \\    |    \\|  \\  | / \\||  \\/||  / | |_||\n" +
                        "| |  ||| \\_/|| \\// | ||  /_   \\___ ||  /_ | |-|||    /|  \\_| | ||\n" +
                        "\\_/  \\|\\____/\\__/  \\_/\\____\\  \\____/\\____\\\\_/ \\|\\_/\\_\\\\____|_/ \\|"
        );
        System.out.println();
    }

    private void displayMenu() {
        int currentPage = movieService.getCurrentPage();
        System.out.println();
        System.out.println(
                "Page " + currentPage
                        + " of 10"
                        + " | Total Results: "
                        + movieService.getTotalResults()
        );

        System.out.println("[n] Next Page        [b] Back");
        System.out.println("[p] Previous Page    [e] Exit");
        System.out.println("[g] Go To");
        System.out.println("[md] Movie Detail");
        System.out.println("[t] Trailer");
        System.out.println();
    }


    private void displayMovies() {
        List<Movie> movies =
                movieService.getCurrentMovies();
        if (movies == null || movies.isEmpty()) {
            System.out.println();
            System.out.println("No movies found.");
            return;
        }
        System.out.println();
        System.out.println(
                "+--------+---------------------------------------------+---------------+--------+---------------------------------------------+"
        );
        System.out.printf(
                "| %-6s | %-43s | %-13s | %-6s | %-43s |%n",
                "ID",
                "TITLE",
                "RELEASE",
                "RATING",
                "TRAILER"
        );
        System.out.println(
                "+--------+---------------------------------------------+---------------+--------+---------------------------------------------+"
        );

        for (Movie movie : movies) {
            String title = movie.getTitle();
            if (title == null || title.isEmpty()) {
                title = "N/A";
            }
            if (title.length() > 43) {
                title = title.substring(0, 40) + "...";
            }

            String trailerUrl = movieService.getTrailerUrl(movie.getId());
            if (trailerUrl == null || trailerUrl.isBlank()) {
                trailerUrl = "N/A";

            } else if (trailerUrl.length() > 43) {
                trailerUrl = trailerUrl.substring(0, 40) + "...";
            }
            System.out.printf(
                    "| %-6d | %-43s | %-13s | %-6.1f | %-43s |%n",
                    movie.getId(),
                    title,
                    movie.getReleaseDate(),
                    movie.getRating(),
                    trailerUrl
            );
        }
        System.out.println(
                "+--------+---------------------------------------------+---------------+--------+---------------------------------------------+"
        );
    }


    private void handleNextPage() {
        int currentPage = movieService.getCurrentPage();
        if (currentPage >= 10) {
            System.out.println();
            System.out.println("Already on the last page.");
            return;
        }
        movieService.nextPage();
        displayMovies();
    }

    private void handlePreviousPage() {
        int currentPage = movieService.getCurrentPage();

        if (currentPage <= 1) {
            System.out.println();
            System.out.println("Already on the first page.");
            return;
        }

        movieService.previousPage();
        displayMovies();
    }

    private void handleGoToPage() {
        System.out.println();
        System.out.print("[-] Enter page number (1-10): ");

        String input = scanner.nextLine().trim();
        try {
            int page = Integer.parseInt(input);
            if (page < 1 || page > 10) {
                System.out.println();
                System.out.println("Page out of range.");
                return;
            }

            movieService.goToPage(page);
            displayMovies();

        } catch (NumberFormatException e) {
            System.out.println();
            System.out.println("Please enter a valid number."
            );
        }
    }

    private void handleMovieDetail() {
        System.out.println();
        System.out.print("[-] Enter movie id: ");

        String input = scanner.nextLine().trim();
        try {
            int movieId = Integer.parseInt(input);
            MovieDetail movie = movieService.getMovieDetail(movieId);

            if (movie == null) {
                System.out.println();
                System.out.println("Movie not found.");
                return;
            }
            displayMovieDetail(movie);
        } catch (NumberFormatException e) {
            System.out.println();
            System.out.println("Please enter a valid movie ID.");

        } catch (RuntimeException e) {

            System.out.println();
            System.out.println("Could not fetch movie details.");
        }
    }

    private void displayMovieDetail(MovieDetail movie) {
        System.out.println();
        System.out.println("+------------------+--------------------------------+");

        System.out.printf("| %-16s | %-30s |%n", "MOVIE INFORMATION", "");

        System.out.println("+------------------+--------------------------------+");

        System.out.printf("| %-16s | %-30s |%n", "Title", movie.getTitle());
        System.out.printf("| %-16s | %-30s |%n", "Original Title", movie.getOriginalTitle());
        System.out.printf("| %-16s | %-30s |%n", "Release Date", movie.getReleaseDate());
        System.out.printf("| %-16s | %-30s |%n", "Runtime", movie.getRuntime() + " minutes");
        System.out.printf("| %-16s | %-30.3f |%n", "Rating", movie.getVoteAverage());
        System.out.printf("| %-16s | %-30s |%n", "Genres", movie.getGenres());
        System.out.printf("| %-16s | %-30s |%n", "Origin", movie.getOrigin());

        System.out.println("+------------------+--------------------------------+");
        System.out.println();
    }

    private void handleTrailer() {

        System.out.println();
        System.out.print("[-] Enter movie id: ");

        String input = scanner.nextLine().trim();

        try {
            int movieId = Integer.parseInt(input);
            String trailerUrl = movieService.getTrailerUrl(movieId);

            if (trailerUrl == null || trailerUrl.isBlank()) {
                System.out.println();
                System.out.println("Trailer not found.");
                return;
            }
            System.out.println();
            System.out.println("Trailer: " + trailerUrl);

            if (Desktop.isDesktopSupported()) {
                Desktop.getDesktop().browse(new URI(trailerUrl));
            } else {
                System.out.println("Please copy the URL above.");
            }

        } catch (NumberFormatException e) {

            System.out.println();
            System.out.println("Please enter a valid movie ID.");

        } catch (Exception e) {
            System.out.println();
            System.out.println("Could not open trailer.");
        }
    }
}

