/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package DAO;

import Conexion.ConexionBD;
import Modelo.Movimiento;
import java.util.ArrayList;
import java.sql.SQLException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

/**
 *
 * @author gipsy
 */
public class MovimientoDAO {

    public ArrayList<Movimiento> listar() throws SQLException {
        return buscar("");
    }

    public ArrayList<Movimiento> buscar(String numeroCuenta) throws SQLException {
        ArrayList<Movimiento> lista = new ArrayList<>();
        String sql = "SELECT m.id_movimiento, m.fecha, m.tipo, "
                + "co.numero_cuenta AS origen, "
                + "cd.numero_cuenta AS destino, "
                + "m.monto, m.estado, m.detalle "
                + "FROM movimientos m "
                + "LEFT JOIN cuentas co "
                + "ON m.cuenta_origen = co.id_cuenta "
                + "LEFT JOIN cuentas cd "
                + "ON m.cuenta_destino = cd.id_cuenta ";
        if (!numeroCuenta.isEmpty()) {
            sql += "WHERE co.numero_cuenta LIKE ? "
                    + "OR cd.numero_cuenta LIKE ? ";

        }
        sql += "ORDER BY m.fecha DESC, m.id_movimiento DESC";
        try (Connection con = ConexionBD.getConexion(); PreparedStatement ps = con.prepareStatement(sql)) {

            if (!numeroCuenta.isEmpty()) {
                ps.setString(1, "%" + numeroCuenta + "%");
                ps.setString(2, "%" + numeroCuenta + "%");
            }
            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    Movimiento movimiento = new Movimiento(
                            rs.getInt("id_movimiento"),
                            rs.getString("origen"),
                            rs.getString("destino"),
                            rs.getString("tipo"),
                            rs.getBigDecimal("monto"),
                            rs.getTimestamp("fecha").toLocalDateTime(),
                            rs.getString("estado"),
                            rs.getString("detalle"));

                    lista.add(movimiento);

                }
            }
        }
        return lista;
    }

}
