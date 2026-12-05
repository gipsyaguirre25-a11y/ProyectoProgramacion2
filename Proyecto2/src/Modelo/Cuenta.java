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
public class Cuenta {
    
    private int idCuenta;
    private int idCliente;
    private String numeroCuenta;
    private BigDecimal saldo;
    private LocalDateTime fechaApertura;
    private String estado;
    private String propietario;
    
    public Cuenta(){
        
    }

    public int getIdCuenta() {
        return idCuenta;
    }

    public int getIdCliente() {
        return idCliente;
    }

    public String getNumeroCuenta() {
        return numeroCuenta;
    }

    public BigDecimal getSaldo() {
        return saldo;
    }

    public LocalDateTime getFechaApertura() {
        return fechaApertura;
    }

    public String getEstado() {
        return estado;
    }

    public String getPropietario() {
        return propietario;
    }

    public void setIdCuenta(int idCuenta) {
        this.idCuenta = idCuenta;
    }

    public void setIdCliente(int idCliente) {
        this.idCliente = idCliente;
    }

    public void setNumeroCuenta(String numeroCuenta) {
        this.numeroCuenta = numeroCuenta;
    }

    public void setSaldo(BigDecimal saldo) {
        this.saldo = saldo;
    }

    public void setFechaApertura(LocalDateTime fechaApertura) {
        this.fechaApertura = fechaApertura;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public void setPropietario(String propietario) {
        this.propietario = propietario;
    }
    @Override 
    public String toString() {
        return propietario + " - " + numeroCuenta + " - ₡" + saldo;
    }
    
}
