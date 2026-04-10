package cinema.db;

import cinema.model.Booking;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data-access layer for the BOOKINGS table.
 * Author: Radhe Kumar Mandal | ID: 2541151
 */
public class BookingDAO {

    /** Persist a new booking record. */
    public boolean createBooking(Booking b) throws SQLException {
        String sql = "INSERT INTO bookings (user_id,seat_id,booking_date,payment_status,ticket_id) VALUES (?,?,NOW(),?,?)";
        try (PreparedStatement ps = DatabaseConnection.getInstance().prepareStatement(sql)) {
            ps.setInt(1, b.getUserId());
            ps.setInt(2, b.getSeatId());
            ps.setString(3, b.getPaymentStatus());
            ps.setString(4, b.getTicketId());
            return ps.executeUpdate() > 0;
        }
    }

    /** Return all bookings for a given user, enriched with movie/seat info. */
    public List<Booking> getBookingsByUser(int userId) throws SQLException {
        String sql = """
                SELECT b.*, s.seat_number, m.movie_name,
                       DATE_FORMAT(m.show_time,'%d %b %Y  %H:%i') AS show_time,
                       u.username
                FROM bookings b
                JOIN seats   s ON b.seat_id  = s.seat_id
                JOIN movies  m ON s.movie_id  = m.movie_id
                JOIN users   u ON b.user_id   = u.user_id
                WHERE b.user_id = ?
                ORDER BY b.booking_date DESC
                """;
        return queryBookings(sql, userId);
    }

    /** Return every booking (admin view). */
    public List<Booking> getAllBookings() throws SQLException {
        String sql = """
                SELECT b.*, s.seat_number, m.movie_name,
                       DATE_FORMAT(m.show_time,'%d %b %Y  %H:%i') AS show_time,
                       u.username
                FROM bookings b
                JOIN seats   s ON b.seat_id  = s.seat_id
                JOIN movies  m ON s.movie_id  = m.movie_id
                JOIN users   u ON b.user_id   = u.user_id
                ORDER BY b.booking_date DESC
                """;
        return queryBookings(sql, -1);
    }

    private List<Booking> queryBookings(String sql, int userId) throws SQLException {
        List<Booking> list = new ArrayList<>();
        PreparedStatement ps = DatabaseConnection.getInstance().prepareStatement(sql);
        if (userId >= 0) ps.setInt(1, userId);
        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Booking b = new Booking();
                b.setBookingId(rs.getInt("booking_id"));
                b.setUserId(rs.getInt("user_id"));
                b.setSeatId(rs.getInt("seat_id"));
                Timestamp ts = rs.getTimestamp("booking_date");
                if (ts != null) b.setBookingDate(ts.toLocalDateTime());
                b.setPaymentStatus(rs.getString("payment_status"));
                b.setTicketId(rs.getString("ticket_id"));
                b.setSeatNumber(rs.getString("seat_number"));
                b.setMovieName(rs.getString("movie_name"));
                b.setShowTime(rs.getString("show_time"));
                b.setUsername(rs.getString("username"));
                list.add(b);
            }
        }
        return list;
    }
}
