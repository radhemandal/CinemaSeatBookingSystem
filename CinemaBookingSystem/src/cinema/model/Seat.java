package cinema.model;

/**
 * Represents a cinema seat.
 * Author: Radhe Kumar Mandal | ID: 2541151
 */
public class Seat {
    private int    seatId;
    private int    movieId;
    private String seatNumber;
    private String status;    // "available" | "reserved" | "booked"

    public Seat() {}

    public Seat(int seatId, int movieId, String seatNumber, String status) {
        this.seatId     = seatId;
        this.movieId    = movieId;
        this.seatNumber = seatNumber;
        this.status     = status;
    }

    // ── Getters ──────────────────────────────────────────────────────────────
    public int    getSeatId()     { return seatId;     }
    public int    getMovieId()    { return movieId;    }
    public String getSeatNumber() { return seatNumber; }
    public String getStatus()     { return status;     }

    // ── Setters ──────────────────────────────────────────────────────────────
    public void setSeatId(int id)         { this.seatId     = id;     }
    public void setMovieId(int id)        { this.movieId    = id;     }
    public void setSeatNumber(String s)   { this.seatNumber = s;      }
    public void setStatus(String status)  { this.status     = status; }

    public boolean isAvailable() { return "available".equals(status); }
    public boolean isBooked()    { return "booked".equals(status);    }

    @Override public String toString() { return seatNumber + " [" + status + "]"; }
}
