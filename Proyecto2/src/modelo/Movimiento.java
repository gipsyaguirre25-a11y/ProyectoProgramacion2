/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Modelo;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 *
 * @author gipsy
 */
public class Movimiento {
    private int idMovimiento;
    private String cuentaOrigen;
    private String cuentaDestino;
    private String tipo;
    private BigDecimal monto;;
    private LocalDateTime fecha;
    private String estado;
    private String detalle;

    public Movimiento(int idMovimiento, String cuentaOrigen, String cuentaDestino, String tipo, BigDecimal monto, LocalDateTime fecha, String estado, String detalle) {
        this.idMovimiento = idMovimiento;
        this.cuentaOrigen = cuentaOrigen;
        this.cuentaDestino = cuentaDestino;
        this.tipo = tipo;
        this.monto = monto;
        this.fecha = fecha;
        this.estado = estado;
        this.detalle = detalle;
    }

    public int getIdMovimiento() {
        return idMovimiento;
    }

    public String getCuentaOrigen() {
        return cuentaOrigen;
    }

    public String getCuentaDestino() {
        return cuentaDestino;
    }

    public String getTipo() {
        return tipo;
    }

    public BigDecimal getMonto() {
        return monto;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    public String getEstado() {
        return estado;
    }

    public String getDetalle() {
        return detalle;
    }
    
}
