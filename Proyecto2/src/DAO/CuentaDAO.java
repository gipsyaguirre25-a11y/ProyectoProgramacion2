/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package DAO;

import Conexion.ConexionBD;
import Modelo.Cuenta;
import java.util.ArrayList;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.CallableStatement;
import java.sql.SQLException;
import java.sql.Types;

/**
 *
 * @author Diana
 */
public class CuentaDAO {

    public ArrayList<Cuenta> listar() throws SQLException {
        return buscar("");
    }

    public ArrayList<Cuenta> buscar(String texto) throws SQLException {

        ArrayList<Cuenta> lista = new ArrayList<>();

        String sql = "SELECT c.*, cl.nombre AS propietario "
                + "FROM cuentas c "
                + "INNER JOIN clientes cl "
                + "ON c.id_cliente = cl.id_cliente "
                + "WHERE c.numero_cuenta LIKE ? "
                + "OR cl.nombre LIKE ? "
                + "OR cl.identificacion LIKE ? "
                + "ORDER BY c.id_cuenta";

        try (Connection con = ConexionBD.getConexion(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, "%" + texto + "%");
            ps.setString(2, "%" + texto + "%");
            ps.setString(3, "%" + texto + "%");

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    Cuenta cuenta = new Cuenta();

                    cuenta.setIdCuenta(rs.getInt("id_cuenta"));
                    cuenta.setIdCliente(rs.getInt("id_cliente"));
                    cuenta.setNumeroCuenta(rs.getString("numero_cuenta"));
                    cuenta.setSaldo(rs.getBigDecimal("saldo"));
                    cuenta.setFechaApertura(
                            rs.getTimestamp("fecha_apertura")
                                    .toLocalDateTime());
                    cuenta.setEstado(rs.getString("estado"));
                    cuenta.setPropietario(rs.getString("propietario"));

                    lista.add(cuenta);
                }
            }
        }

        return lista;
    }

    public int crearCuenta(int idCliente) throws SQLException {

        String sql = "{CALL sp_crear_cuenta(?,?)}";

        try (Connection con = ConexionBD.getConexion(); CallableStatement cs = con.prepareCall(sql)) {

            cs.setInt(1, idCliente);
            cs.registerOutParameter(2, Types.INTEGER);

            cs.execute();

            return cs.getInt(2);
        }
    }

    public boolean cerrarCuenta(int idCuenta) throws SQLException {

        String sql = "UPDATE cuentas SET estado='CERRADA' "
                + "WHERE id_cuenta=? AND saldo=0 "
                + "AND estado='ACTIVA'";

        try (Connection con = ConexionBD.getConexion(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idCuenta);

            return ps.executeUpdate() == 1;
        }
    }

    public ArrayList<Cuenta> listarActivas() throws SQLException {

        ArrayList<Cuenta> lista = listar();

        lista.removeIf(cuenta
                -> !"ACTIVA".equals(cuenta.getEstado()));

        return lista;
    }

}
