/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package DAO;

import Conexion.ConexionBD;
import java.util.ArrayList;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import modelo.Cliente;

/**
 *
 * @author Diana
 */
public class ClienteDAO {

    public ArrayList<Cliente> listar() throws SQLException {
        return buscar("");
    }

    public ArrayList<Cliente> buscar(String texto) throws SQLException {

        ArrayList<Cliente> lista = new ArrayList<>();

        String sql = "SELECT * FROM clientes "
                + "WHERE identificacion LIKE ? OR nombre LIKE ? "
                + "ORDER BY id_cliente";

        try (Connection con = ConexionBD.getConexion(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, "%" + texto + "%");
            ps.setString(2, "%" + texto + "%");

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    Cliente cliente = new Cliente();

                    cliente.setIdCliente(rs.getInt("id_cliente"));
                    cliente.setIdentificacion(rs.getString("identificacion"));
                    cliente.setNombre(rs.getString("nombre"));
                    cliente.setTelefono(rs.getString("telefono"));
                    cliente.setCorreo(rs.getString("correo"));

                    lista.add(cliente);
                }
            }
        }

        return lista;
    }

    public boolean insertar(Cliente cliente) throws SQLException {

        String sql = "INSERT INTO clientes "
                + "(identificacion, nombre, telefono, correo) "
                + "VALUES (?, ?, ?, ?)";

        try (Connection con = ConexionBD.getConexion(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, cliente.getIdentificacion());
            ps.setString(2, cliente.getNombre());
            ps.setString(3, cliente.getTelefono());
            ps.setString(4, cliente.getCorreo());

            return ps.executeUpdate() == 1;
        }
    }

    public boolean actualizar(Cliente cliente) throws SQLException {

        String sql = "UPDATE clientes SET identificacion=?, "
                + "nombre=?, telefono=?, correo=? "
                + "WHERE id_cliente=?";

        try (Connection con = ConexionBD.getConexion(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, cliente.getIdentificacion());
            ps.setString(2, cliente.getNombre());
            ps.setString(3, cliente.getTelefono());
            ps.setString(4, cliente.getCorreo());
            ps.setInt(5, cliente.getIdCliente());

            return ps.executeUpdate() == 1;
        }
    }

    public boolean eliminar(int idCliente) throws SQLException {

        String sql = "DELETE FROM clientes WHERE id_cliente=?";

        try (Connection con = ConexionBD.getConexion(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idCliente);

            return ps.executeUpdate() == 1;
        }
    }

}
