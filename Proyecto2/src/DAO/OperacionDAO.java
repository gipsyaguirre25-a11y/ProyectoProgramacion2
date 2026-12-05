/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package DAO;

import Conexion.ConexionBD;
import Modelo.Cuenta;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.CallableStatement;
import java.sql.Types;

/**
 *
 * @author gipsy
 */
public class OperacionDAO {

    private BigDecimal maximo = new BigDecimal("9999999999999.99");

    public void validarDatos(String tipo, Integer origen, Integer destino, BigDecimal monto) {
        if (monto == null
                || monto.compareTo(BigDecimal.ZERO) <= 0
                || monto.scale() > 2
                || monto.compareTo(maximo) > 0) {
            throw new IllegalArgumentException("Monto invalido");

        }
        if (tipo == null) {
            throw new IllegalArgumentException("Seleccione una opreacion");

        }
        switch (tipo) {
            case "DEPOSITO":
                if (origen != null || destino == null || destino <= 0) {
                    throw new IllegalArgumentException("Seleccione la cuenta de destino");
                }
                break;
            case "RETIRO":
                if (destino != null || origen == null || origen <= 0) {
                    throw new IllegalArgumentException("Seleccione la cuenra de origen");
                }
                break;
            case "TRANSFERENCIA":
                if (origen == null || destino == null || origen <= 0 || destino <= 0) {
                    throw new IllegalArgumentException("Sleccione ambas cuentas");
                }
                if (origen.equals(destino)) {
                    throw new IllegalArgumentException("Las cuentas deben ser diferente");
                }
                break;
            default:
                throw new IllegalArgumentException("Operacion Invalida");
        }
    }

    public String ejecutar(String tipo, Integer origen, Integer destino, BigDecimal monto, boolean simularError) throws SQLException {
        validarDatos(tipo, origen, destino, monto);
        if (simularError && !tipo.equals("TRANSFERENCIA")) {
            throw new IllegalArgumentException("Solo se permite simular trasnferencia");

        }
        try (Connection con = ConexionBD.getConexion()) {
            con.setAutoCommit(false);

            try {
                Cuenta cuentaOrigen = null;
                Cuenta cuentaDestino = null;
               if (tipo.equals("TRANSFERENCIA")) {

                    if (origen < destino) {
                        cuentaOrigen = bloquearCuenta(con, origen);
                        cuentaDestino = bloquearCuenta(con, destino);
                    } else {
                        cuentaDestino = bloquearCuenta(con, destino);
                        cuentaOrigen = bloquearCuenta(con, origen);
                    }
                } else if (tipo.equals("DEPOSITO")) {
                    cuentaDestino = bloquearCuenta(con, destino);

                } else {
                    cuentaOrigen = bloquearCuenta(con, origen);
                }
                String motivo = "";
                if (cuentaOrigen != null && !cuentaOrigen.getEstado().equals("ACTIVA")) {
                    motivo = "Cuenta de origen cerrada";
                } else if (cuentaDestino != null && !cuentaDestino.getEstado().equals("ACTIVA")) {
                    motivo = "Cuenta de destino cerrada";
                } else if (cuentaOrigen != null && cuentaOrigen.getSaldo().compareTo(monto) < 0) {
                    motivo = "Fondos insuficiente";
                } else if (cuentaDestino != null && cuentaDestino.getSaldo().add(monto).compareTo(maximo) > 0) {
                    motivo = "Saldo supera el limite permitido";
                }
                if (!motivo.isEmpty()) {
                    registrarMovimiento(con, origen, destino, tipo, monto, "RECHAZADO", motivo
                    );
                    con.commit();
                    return "RECHAZADO: " + motivo;
                }
                if (cuentaOrigen != null) {
                    BigDecimal saldoNuevo = cuentaOrigen.getSaldo().subtract(monto);
                    actualizarSaldo(con, origen, saldoNuevo);

                }
                if (simularError) {
                    throw new SQLException("Error simulado en la trasnferencia");

                }
                if (cuentaDestino != null) {
                    BigDecimal saldoNuevo = cuentaDestino.getSaldo().add(monto);
                    actualizarSaldo(con, destino, saldoNuevo);
                }
                registrarMovimiento(con, origen, destino, tipo, monto, "APLICADO", "Operacion realizada correctamente");
                con.commit();
                return "APLICADO: Operacion realizada correctamente";
            } catch (SQLException | RuntimeException e) {
                try {
                    con.rollback();
                } catch (SQLException error) {
                    e.addSuppressed(error);
                }
                throw e;
            }
        }
    }

    private Cuenta bloquearCuenta(Connection con, int idCuenta) throws SQLException {
        String sql = "SELECT saldo, estado FROM cuentas " + "WHERE id_cuenta = ? FOR UPDATE";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idCuenta);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Cuenta cuenta = new Cuenta();
                    cuenta.setIdCuenta(idCuenta);
                    cuenta.setSaldo(rs.getBigDecimal("saldo"));
                    cuenta.setEstado(rs.getString("estado"));
                    return cuenta;
                } else {
                    throw new IllegalArgumentException("la cuenta no existe");
                }
            }
        }

    }

    private void actualizarSaldo(Connection con, int idCuenta, BigDecimal saldo) throws SQLException {
        String sql = "UPDATE cuentas SET saldo=? " + "WHERE id_cuenta=? AND estado= 'ACTIVA'";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setBigDecimal(1, saldo);
            ps.setInt(2, idCuenta);

            if (ps.executeUpdate() != 1) {
                throw new SQLException("No se puede actualizar el saldo");
            }
        }
    }

    private void registrarMovimiento(Connection con, Integer origen, Integer destino, String tipo, BigDecimal monto, String estado, String detalle)
            throws SQLException {
        String sql = "{CALL sp_registrar_movimiento(?,?,?,?,?,?)}";
        try (CallableStatement cs = con.prepareCall(sql)) {
            if (origen == null) {
                cs.setNull(1, Types.INTEGER);

            } else {
               cs.setInt(1, origen);
               
            }
            if (destino == null) {
                cs.setNull(2, Types.INTEGER);
            } else {
                cs.setInt(2, destino);
            }
            cs.setString(3, tipo);
            cs.setBigDecimal(4, monto);
            cs.setString(5, estado);
            cs.setString(6, detalle);
            
            cs.execute();
        }
    }
}
