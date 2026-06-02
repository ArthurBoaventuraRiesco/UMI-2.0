package br.edu.pucgoias.umi.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConnectionFactory {

    private static final String URL = "jdbc:postgresql://localhost:5432/umi_db";
    private static final String USER = "postgres";
    private static final String PASSWORD = "SUASENHA";

    private ConnectionFactory() {
    }

    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("org.postgresql.Driver");
            return DriverManager.getConnection(URL, USER, PASSWORD);
        } catch (ClassNotFoundException exception) {
            throw new SQLException("Driver do PostgreSQL não encontrado.", exception);
        }
    }
}