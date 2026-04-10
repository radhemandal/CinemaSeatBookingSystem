package cinema.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Represents a seat booking record.
 * Author: Radhe Kumar Mandal | ID: 2541151
 */
public class Booking {
    private static final DateTimeFormatter FMT =
            DateTimeFormatter.ofPattern("dd MMM yyyy  HH:mm");

    private int           bookingId;
    private int           userId;
    private int           seatId;
    private LocalDateTime bookingDate;
    private String        paymentStatus;  // "pending" | "completed" | "failed"
    private String        ticketId;

    // Joined display fields
    private String seatNumber;
    private String movieName;
    private String showTime;
    private String username;

    public Booking() {}

    public Booking(int bookingId, int userId, int seatId,
                   LocalDateTime bookingDate, String paymentStatus, String ticketId) {
        this.bookingId     = bookingId;
        this.userId        = userId;
        this.seatId        = seatId;
        this.bookingDate   = bookingDate;
        this.paymentStatus = paymentStatus;
        this.ticketId      = ticketId;
    }

    // ── Getters ──────────────────────────────────────────────────────────────
    public int           getBookingId()     { return bookingId;     }
    public int           getUserId()        { return userId;        }
    public int           getSeatId()        { return seatId;        }
    public LocalDateTime getBookingDate()   { return bookingDate;   }
    public String        getPaymentStatus() { return paymentStatus; }
    public String        getTicketId()      { return ticketId;      }
    public String        getSeatNumber()    { return seatNumber;    }
    public String        getMovieName()     { return movieName;     }
    public String        getShowTime()      { return showTime;      }
    public String        getUsername()      { return username;      }

    // ── Setters ──────────────────────────────────────────────────────────────
    public void setBookingId(int id)           { this.bookingId     = id;     }
    public void setUserId(int id)              { this.userId        = id;     }
    public void setSeatId(int id)              { this.seatId        = id;     }
    public void setBookingDate(LocalDateTime d) { this.bookingDate  = d;      }
    public void setPaymentStatus(String s)     { this.paymentStatus = s;      }
    public void setTicketId(String t)          { this.ticketId      = t;      }
    public void setSeatNumber(String s)        { this.seatNumber    = s;      }
    public void setMovieName(String m)         { this.movieName     = m;      }
    public void setShowTime(String s)          { this.showTime      = s;      }
    public void setUsername(String u)          { this.username      = u;      }

    public String getFormattedBookingDate() {
        return bookingDate != null ? bookingDate.format(FMT) : "N/A";
    }
}
