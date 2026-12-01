/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Conexion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
/**
 *
 * @author gipsy
 */
public class ConexionBD {

    //private static final String URL = "jdbc:mariadb://localhost:3306/sistema_bancario";
    private static final String URL = "jdbc:mariadb://localhost:3306/sistema_bancario?sslMode=disable";

    private static final String USER = "usuario_banco";
    private static final String PASSWORD = "Banco2026";

    public static Connection getConexion() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
