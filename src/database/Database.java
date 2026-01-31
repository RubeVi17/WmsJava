package database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Database{
    private static final String URL = "jdbc:mysql://localhost:3306/piloto1";
    private static final String USER = "root";
    private static final String PASSWORD = "";

    private static Connection connection = null;

    public static Connection getConnection() throws SQLException {
        if(connection == null || connection.isClosed()){
            try{
                Class.forName("com.mysql.cj.jdbc.Driver");
                connection = DriverManager.getConnection(URL, USER, PASSWORD);
                //System.out.println("Conexion exitosa a la base de datos.");
            } catch (ClassNotFoundException e) {
                System.err.println("Error al cargar el driver de MySQL: " + e.getMessage());
            }
        }

        return connection;
    }

    public static void closeConnection(){
        if(connection != null){
            try{
                connection.close();
                //System.out.println("Conexion cerrada correctamente.");
            } catch(SQLException e){
                System.err.println("Error al cerrar la conexion: " + e.getMessage());
            }
        }
    }
}