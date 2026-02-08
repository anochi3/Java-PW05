package fr.isen.java2.db.daos;

import java.util.ArrayList;
import java.util.List;
import java.sql.DriverManager;
import fr.isen.java2.db.entities.Genre;
import java.util.Optional;

import java.sql.Connection;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;


public class GenreDao {

	public List<Genre> listGenres() {
		List<Genre> genres = new ArrayList<>();
		String url = "jdbc:sqlite:sqlite.db";
		String sqlQuery = "SELECT * FROM genre";
		try(Connection connection = DriverManager.getConnection(url);
			PreparedStatement statement = connection.prepareStatement(sqlQuery);
			ResultSet resultSet = statement.executeQuery()){
					 while (resultSet.next()) {
				            int id = resultSet.getInt("idgenre");
				            String name = resultSet.getString("name");
				            Genre genre = new Genre(id, name);
				            genres.add(genre);
					 }
					 return genres;
					
				}
		catch(SQLException e) {
			throw new RuntimeException("Error while listing genre",e);
		}	

	}

	public Optional<Genre> getGenre(String name) {
		String sqlQuery = "SELECT * FROM genre WHERE name = ?";
		String url = "jdbc:sqlite:sqlite.db";
		try(Connection connection = DriverManager.getConnection(url);
			PreparedStatement statement = connection.prepareStatement(sqlQuery)){
			
			statement.setString(1, name);
			
			try(ResultSet resultSet = statement.executeQuery()){
				if (resultSet.next()) {
					Genre genre = new Genre();
					genre.setId(resultSet.getInt("idgenre")); 
					genre.setName(resultSet.getString("name"));
					return Optional.of(genre);
				}
			}
			catch(SQLException e) {
				throw new RuntimeException("Error while getting genre",e);
			}
		}
		catch (SQLException e) {
			throw new RuntimeException("Error while getting genre",e);
		}
		return Optional.empty();

	}

	public void addGenre(String name) {
		String url = "jdbc:sqlite:sqlite.db";
	    String sqlQuery = "INSERT INTO genre(name) VALUES (?)";

	    try(Connection connection = DriverManager.getConnection(url);
	    	PreparedStatement statement = connection.prepareStatement(sqlQuery)){
		        statement.setString(1, name);
		        statement.executeUpdate();

	    }
    	catch (SQLException e) {
	    	throw new RuntimeException("Error while adding genre",e);
	    }

	}
	

}
