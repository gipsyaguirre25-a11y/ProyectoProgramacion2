/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Modelo;

import java.math.BigDecimal;


/**
 *
 * @author gipsy
 */
public class Solicitud {
    private int id;
    private String tipo;
    private Integer origen;
    private Integer destino;
    private BigDecimal monto;
    private String estado;
    private String resultado;
    private String hilo;

    public Solicitud(int id, String tipo, Integer origen, Integer destino, BigDecimal monto) {
        this.id = id;
        this.tipo = tipo;
        this.origen = origen;
        this.destino = destino;
        this.monto = monto;
        this.estado = "PENDIENTE";
        this.resultado = "";
        this.hilo = "";
    }

    public int getId() {
        return id;
    }

    public String getTipo() {
        return tipo;
    }

    public Integer getOrigen() {
        return origen;
    }

    public Integer getDestino() {
        return destino;
    }

    public BigDecimal getMonto() {
        return monto;
    }

    public String getEstado() {
        return estado;
    }

    public String getResultado() {
        return resultado;
    }

    public String getHilo() {
        return hilo;
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public void setOrigen(Integer origen) {
        this.origen = origen;
    }

    public void setDestino(Integer destino) {
        this.destino = destino;
    }

    public void setMonto(BigDecimal monto) {
        this.monto = monto;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public void setResultado(String resultado) {
        this.resultado = resultado;
    }

    public void setHilo(String hilo) {
        this.hilo = hilo;
    }
  
             
}
