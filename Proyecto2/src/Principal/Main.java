/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Principal;
import Conexion.ConexionBD;
import Controlador.PrincipalController;
import Vistas.FrmPrincipal;
import java.sql.Connection;
import java.sql.SQLException;
import javax.swing.SwingUtilities;
/**
 *
 * @author gipsy
 */
public class Main {
    public static void main(String[] args) {
        try (Connection con = ConexionBD.getConexion()) {
            System.out.println("Conexion exitosa");
            
            SwingUtilities.invokeLater(() -> {

                FrmPrincipal vista = new FrmPrincipal();
                new PrincipalController(vista);
                vista.setVisible(true);
            });
            
            
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
            
        }
    }
}
