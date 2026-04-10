package cinema.db;

import cinema.model.Movie;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Data-access layer for the MOVIES table.
 * Author: Radhe Kumar Mandal | ID: 2541151
 */
public class MovieDAO {

    public List<Movie> getAllMovies() throws SQLException {
        List<Movie> list = new ArrayList<>();
        String sql = "SELECT * FROM movies ORDER BY show_time";
        try (Statement st = DatabaseConnection.getInstance().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    public Movie getMovieById(int movieId) throws SQLException {
        String sql = "SELECT * FROM movies WHERE movie_id = ?";
        try (PreparedStatement ps = DatabaseConnection.getInstance().prepareStatement(sql)) {
            ps.setInt(1, movieId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        }
        return null;
    }

    public boolean addMovie(Movie m) throws SQLException {
        String sql = "INSERT INTO movies (movie_name,duration,language,genre,show_time) VALUES (?,?,?,?,?)";
        try (PreparedStatement ps = DatabaseConnection.getInstance().prepareStatement(sql)) {
            ps.setString(1, m.getMovieName());
            ps.setInt(2, m.getDuration());
            ps.setString(3, m.getLanguage());
            ps.setString(4, m.getGenre());
            ps.setTimestamp(5, Timestamp.valueOf(m.getShowTime()));
            return ps.executeUpdate() > 0;
        }
    }

    public boolean updateMovie(Movie m) throws SQLException {
        String sql = "UPDATE movies SET movie_name=?,duration=?,language=?,genre=?,show_time=? WHERE movie_id=?";
        try (PreparedStatement ps = DatabaseConnection.getInstance().prepareStatement(sql)) {
            ps.setString(1, m.getMovieName());
            ps.setInt(2, m.getDuration());
            ps.setString(3, m.getLanguage());
            ps.setString(4, m.getGenre());
            ps.setTimestamp(5, Timestamp.valueOf(m.getShowTime()));
            ps.setInt(6, m.getMovieId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean deleteMovie(int movieId) throws SQLException {
        String sql = "DELETE FROM movies WHERE movie_id = ?";
        try (PreparedStatement ps = DatabaseConnection.getInstance().prepareStatement(sql)) {
            ps.setInt(1, movieId);
            return ps.executeUpdate() > 0;
        }
    }

    private Movie mapRow(ResultSet rs) throws SQLException {
        LocalDateTime showTime = rs.getTimestamp("show_time").toLocalDateTime();
        return new Movie(
                rs.getInt("movie_id"),
                rs.getString("movie_name"),
                rs.getInt("duration"),
                rs.getString("language"),
                rs.getString("genre"),
                showTime
        );
    }
}
