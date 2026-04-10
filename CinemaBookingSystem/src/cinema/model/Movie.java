package cinema.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Represents a movie record.
 * Author: Radhe Kumar Mandal | ID: 2541151
 */
public class Movie {
    private static final DateTimeFormatter FMT =
            DateTimeFormatter.ofPattern("dd MMM yyyy  HH:mm");

    private int           movieId;
    private String        movieName;
    private int           duration;
    private String        language;
    private String        genre;
    private LocalDateTime showTime;

    public Movie() {}

    public Movie(int movieId, String movieName, int duration,
                 String language, String genre, LocalDateTime showTime) {
        this.movieId   = movieId;
        this.movieName = movieName;
        this.duration  = duration;
        this.language  = language;
        this.genre     = genre;
        this.showTime  = showTime;
    }

    // ── Getters ──────────────────────────────────────────────────────────────
    public int           getMovieId()   { return movieId;   }
    public String        getMovieName() { return movieName; }
    public int           getDuration()  { return duration;  }
    public String        getLanguage()  { return language;  }
    public String        getGenre()     { return genre;     }
    public LocalDateTime getShowTime()  { return showTime;  }

    // ── Setters ──────────────────────────────────────────────────────────────
    public void setMovieId(int movieId)          { this.movieId   = movieId;   }
    public void setMovieName(String movieName)   { this.movieName = movieName; }
    public void setDuration(int duration)        { this.duration  = duration;  }
    public void setLanguage(String language)     { this.language  = language;  }
    public void setGenre(String genre)           { this.genre     = genre;     }
    public void setShowTime(LocalDateTime t)     { this.showTime  = t;         }

    public String getFormattedShowTime() {
        return showTime != null ? showTime.format(FMT) : "N/A";
    }

    @Override
    public String toString() {
        return String.format("%s  |  %s  |  %d min  |  %s",
                movieName, genre, duration, getFormattedShowTime());
    }
}
