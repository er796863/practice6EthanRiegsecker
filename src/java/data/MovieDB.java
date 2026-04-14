package data;

import business.Movie;
import business.Review;
import java.sql.*;
import java.time.Year;
import java.util.LinkedHashMap;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.naming.NamingException;

public class MovieDB {

    private static final Logger LOG = Logger.getLogger(MovieDB.class.getName());

    public static int insertReview(Review review) throws SQLException, NamingException {
        ConnectionPool pool = ConnectionPool.getInstance();
        Connection connection = pool.getConnection();
        PreparedStatement ps = null;

        String query = "INSERT INTO ratings (ratingID, movieID, userID, rating) VALUES (?, ?, ?, ?) ";
        ps = connection.prepareStatement(query, Statement.RETURN_GENERATED_KEYS);
        ps.setInt(1, review.getRatingID());
        ps.setInt(2, review.getMovieID());
        ps.setInt(3, review.getUserID());
        ps.setInt(4, review.getRating());

        int rows = ps.executeUpdate();
		ResultSet rs = ps.getGeneratedKeys();
		
		int idFromDB = -1;
		if (rs.next()) {
			idFromDB = rs.getInt(1);
		}

        ps.close();
        pool.freeConnection(connection);

        return idFromDB;

    }
    
// This app isn't concerned about who owns a review when deleting so use the
// other delete method that only takes in a review ID.
    
//    public static int deleteReview(int ratingID, int userID) throws SQLException, NamingException {
//        ConnectionPool pool = ConnectionPool.getInstance();
//        Connection connection = pool.getConnection();
//        PreparedStatement ps = null;
//
//        String query = "DELETE FROM ratings "
//                + "WHERE ratingID = ? AND userID = ?";
//        ps = connection.prepareStatement(query);
//        ps.setInt(1, ratingID);
//        ps.setInt(2, userID);
//
//        int rows = ps.executeUpdate();
//
//        ps.close();
//        pool.freeConnection(connection);
//
//        return rows;
//    }

    public static int deleteReview(int ratingID) throws SQLException, NamingException {
        ConnectionPool pool = ConnectionPool.getInstance();
        Connection connection = pool.getConnection();
        PreparedStatement ps = null;

        String query = "DELETE FROM ratings "
                + "WHERE ratingID = ?";
        ps = connection.prepareStatement(query);
        ps.setInt(1, ratingID);

        int rows = ps.executeUpdate();

        ps.close();
        pool.freeConnection(connection);

        return rows;

    }
	
	public static LinkedHashMap<Integer, Review> selectAllReviews() throws SQLException, NamingException {
		ConnectionPool pool = ConnectionPool.getInstance();
        Connection connection = pool.getConnection();
        PreparedStatement ps = null;
        ResultSet rs = null;
        LinkedHashMap<Integer, Review> reviews = new LinkedHashMap<>();
		
		String query = "SELECT * FROM ratings";
		
		ps = connection.prepareStatement(query);
		rs = ps.executeQuery();
        Review review = null;
        while (rs.next()) {
            review = new Review();
            review.setRatingID(rs.getInt("ratingID"));
            review.setMovieID(rs.getInt("movieID"));
            review.setUserID(rs.getInt("userID"));
            review.setRating(rs.getInt("rating"));
            reviews.put(review.getRatingID(), review);
        }
		
		rs.close();
        ps.close();
        pool.freeConnection(connection);

        return reviews;
	}

    public static LinkedHashMap<Integer, Review> getReviewsForID(int id) throws SQLException, NamingException {
        ConnectionPool pool = ConnectionPool.getInstance();
        Connection connection = pool.getConnection();
        PreparedStatement ps = null;
        ResultSet rs = null;
        LinkedHashMap<Integer, Review> reviews = new LinkedHashMap<Integer, Review>();

        String query = "SELECT * FROM ratings "
                + "WHERE userID = ?";

        ps = connection.prepareStatement(query);
        ps.setInt(1, id);
        rs = ps.executeQuery();
        Review review = null;
        while (rs.next()) {
            review = new Review();
            review.setRatingID(rs.getInt("ratingID"));
            review.setMovieID(rs.getInt("movieID"));
            review.setUserID(rs.getInt("userID"));
            review.setRating(rs.getInt("rating"));
            reviews.put(review.getRatingID(), review);

        }

        rs.close();
        ps.close();
        pool.freeConnection(connection);

        return reviews;
    }

    public static LinkedHashMap<Integer, Movie> selectAllMovies() throws SQLException, NamingException {
        ConnectionPool pool = ConnectionPool.getInstance();
        Connection connection = pool.getConnection();
        PreparedStatement ps = null;
        ResultSet rs = null;
        LinkedHashMap<Integer, Movie> movies = new LinkedHashMap<Integer, Movie>();
        String query = "SELECT * FROM movies ";

        ps = connection.prepareStatement(query);
        rs = ps.executeQuery();

        Movie movie = null;
        while (rs.next()) {
            movie = new Movie();
            movie.setId(rs.getInt("movieID"));
            movie.setTitle(rs.getString("title"));
            movie.setDirector(rs.getString("director"));
            movie.setYear(rs.getInt("year"));
            movies.put(movie.getId(), movie);

        }

        rs.close();
        ps.close();
        pool.freeConnection(connection);

        return movies;

    }

    public static Movie selectMovieByID(int id) throws SQLException, NamingException {
        ConnectionPool pool = ConnectionPool.getInstance();
        Connection connection = pool.getConnection();
        PreparedStatement ps = null;
        ResultSet rs = null;
        Movie movie = new Movie();

        String query = "SELECT * FROM movies where movieID = ?";

        ps = connection.prepareStatement(query);
        ps.setInt(1, id);
        rs = ps.executeQuery();

        if (rs.next()) {
            movie.setId(rs.getInt("movieID"));
            movie.setTitle(rs.getString("title"));
            movie.setDirector(rs.getString("director"));
            movie.setYear((rs.getInt("year")));

        } else {
            throw new SQLException("Movie not found.");
        }

        rs.close();
        ps.close();
        pool.freeConnection(connection);

        return movie;

    }

    public static int insertMovie(Movie movie) throws SQLException, NamingException {
        ConnectionPool pool = ConnectionPool.getInstance();
        Connection connection = pool.getConnection();
        PreparedStatement ps = null;

        String query
                = "INSERT INTO movies (movieID, title, director, year) "
                + "VALUES (?, ?, ?, ?)";
        ps = connection.prepareStatement(query, Statement.RETURN_GENERATED_KEYS);
        ps.setInt(1, movie.getId());
        ps.setString(2, movie.getTitle());
        ps.setString(3, movie.getDirector());
        ps.setInt(4, movie.getYear());

        int rows = ps.executeUpdate();
        int idFromDB = -1;
        ResultSet rs = ps.getGeneratedKeys();
        if (rs.next()) {
            idFromDB = rs.getInt(1);
        }

        ps.close();
        pool.freeConnection(connection);

        return idFromDB;

    }

}
