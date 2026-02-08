package fr.isen.java2.db.daos;

import java.util.ArrayList;
import java.util.List;
import java.sql.ResultSet;

import fr.isen.java2.db.entities.Genre;
import fr.isen.java2.db.entities.Movie;
import java.sql.PreparedStatement;
import java.sql.Connection;
import java.sql.Date;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class MovieDao {

	public List<Movie> listMovies() {
		List<Movie> movies = new ArrayList<>();
		String query = "SELECT * FROM movie JOIN genre ON movie.genre_id = genre.idgenre";
		String url = "jdbc:sqlite:sqlite.db";
		
		try (Connection connection = DriverManager.getConnection(url);
			 PreparedStatement statement = connection.prepareStatement(query);
			 ResultSet results = statement.executeQuery()) {
			
			while (results.next()) {
				Movie movie = new Movie(
					results.getInt("idmovie"),
					results.getString("title"),
					results.getDate("release_date") != null ? 
						results.getDate("release_date").toLocalDate() : null,
					new Genre(results.getInt("idgenre"), results.getString("name")),
					results.getInt("duration"),
					results.getString("director"),
					results.getString("summary")
				);
				movies.add(movie);
			}
		} catch (SQLException e) {
			throw new RuntimeException("Error while listing movies",e);
		}
		
		return movies;
	}


	public List<Movie> listMoviesByGenre(String genreName) {
		List<Movie> movies = new ArrayList<>();
		String query = "SELECT * FROM movie JOIN genre ON movie.genre_id = genre.idgenre WHERE genre.name = ?";
		String url = "jdbc:sqlite:sqlite.db";
		
		try (Connection connection = DriverManager.getConnection(url);
			 PreparedStatement statement = connection.prepareStatement(query)) {
			
			statement.setString(1, genreName);
			
			try (ResultSet results = statement.executeQuery()) {
				while (results.next()) {
					Movie movie = new Movie(
						results.getInt("idmovie"),
						results.getString("title"),
						results.getDate("release_date") != null ? 
							results.getDate("release_date").toLocalDate() : null,
						new Genre(results.getInt("idgenre"), results.getString("name")),
						results.getInt("duration"),
						results.getString("director"),
						results.getString("summary")
					);
					movies.add(movie);
				}
			}
		} catch (SQLException e) {
			throw new RuntimeException("Error while listing movies by genre",e);
		}
		
		return movies;
	}

	public Movie addMovie(Movie movie) {
		String query = "INSERT INTO movie(title, release_date, genre_id, duration, director, summary) "
				+ "VALUES(?, ?, ?, ?, ?, ?)";
		String url = "jdbc:sqlite:sqlite.db";
		
		try (Connection connection = DriverManager.getConnection(url);
			 PreparedStatement statement = connection.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {
			
			statement.setString(1, movie.getTitle());
			statement.setDate(2, movie.getReleaseDate() != null ? 
				Date.valueOf(movie.getReleaseDate()) : null);
			statement.setInt(3, movie.getGenre() != null ? movie.getGenre().getId() : null);
			statement.setInt(4, movie.getDuration());
			statement.setString(5, movie.getDirector());
			statement.setString(6, movie.getSummary());
			
			statement.executeUpdate();
			
			try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
				if (generatedKeys.next()) {
					movie.setId(generatedKeys.getInt(1));
				}
			}
		} catch (SQLException e) {
			throw new RuntimeException("Error while adding movie",e);
		}
		
		return movie;
	}
}
