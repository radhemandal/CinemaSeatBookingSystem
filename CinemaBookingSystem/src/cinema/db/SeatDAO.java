package cinema.db;

import cinema.model.Seat;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data-access layer for the SEATS table.
 * Author: Radhe Kumar Mandal | ID: 2541151
 */
public class SeatDAO {

    /** Return all seats for the given movie. */
    public List<Seat> getSeatsByMovie(int movieId) throws SQLException {
        List<Seat> list = new ArrayList<>();
        String sql = "SELECT * FROM seats WHERE movie_id = ? ORDER BY seat_number";
        try (PreparedStatement ps = DatabaseConnection.getInstance().prepareStatement(sql)) {
            ps.setInt(1, movieId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        }
        return list;
    }

    /** Attempt to atomically reserve a seat (status: available → reserved).
     *  Returns true only if exactly one row was updated. */
    public boolean reserveSeat(int seatId) throws SQLException {
        String sql = "UPDATE seats SET status='reserved' WHERE seat_id=? AND status='available'";
        try (PreparedStatement ps = DatabaseConnection.getInstance().prepareStatement(sql)) {
            ps.setInt(1, seatId);
            return ps.executeUpdate() == 1;
        }
    }

    /** Mark a seat as booked (after payment succeeds). */
    public boolean confirmSeat(int seatId) throws SQLException {
        String sql = "UPDATE seats SET status='booked' WHERE seat_id=? AND status='reserved'";
        try (PreparedStatement ps = DatabaseConnection.getInstance().prepareStatement(sql)) {
            ps.setInt(1, seatId);
            return ps.executeUpdate() == 1;
        }
    }

    /** Release a reserved seat back to available (on payment failure). */
    public boolean releaseSeat(int seatId) throws SQLException {
        String sql = "UPDATE seats SET status='available' WHERE seat_id=? AND status='reserved'";
        try (PreparedStatement ps = DatabaseConnection.getInstance().prepareStatement(sql)) {
            ps.setInt(1, seatId);
            return ps.executeUpdate() == 1;
        }
    }

    private Seat mapRow(ResultSet rs) throws SQLException {
        return new Seat(
                rs.getInt("seat_id"),
                rs.getInt("movie_id"),
                rs.getString("seat_number"),
                rs.getString("status")
        );
    }
}
