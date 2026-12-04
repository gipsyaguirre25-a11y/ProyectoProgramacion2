/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Controlador;

import DAO.MovimientoDAO;
import Modelo.Movimiento;
import Vistas.FrmHistorial;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import java.sql.SQLException;
import java.util.ArrayList;

/**
 *
 * @author gipsy
 */
public class HistorialController {

    private final FrmHistorial vista;
    private final MovimientoDAO dao;
    private final DefaultTableModel modelo;

    public HistorialController(FrmHistorial vista) {

        this.vista = vista;
        dao = new MovimientoDAO();

        modelo = new DefaultTableModel(new String[]{
            "ID", "Fecha", "Tipo", "Origen", "Destino", "Monto (₡)", "Estado", "Detalle"
        }, 0) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };
        vista.tblMovimientos.setModel(modelo);

        vista.btnBuscar.addActionListener(e -> buscar());

        vista.btnTodos.addActionListener(e -> {
            vista.txtCuenta.setText("");
            cargar();
        });
        cargar();
    }

    public void cargar() {
        try {
            mostrar(dao.listar());

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(vista, e.getMessage());
        }

    }

    public void buscar() {
        try {
            String numero = vista.txtCuenta.getText().trim();
            mostrar(dao.buscar(numero));

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(vista, e.getMessage());
        }
    }

    private void mostrar(ArrayList<Movimiento> lista) {
        modelo.setRowCount(0);

        for (Movimiento movimiento : lista) {
            modelo.addRow(new Object[]{
                movimiento.getIdMovimiento(),
                movimiento.getFecha(),
                movimiento.getTipo(),
                movimiento.getCuentaOrigen(),
                movimiento.getCuentaDestino(),
                "₡" + movimiento.getMonto().toPlainString(),
                movimiento.getEstado(),
                movimiento.getDetalle()
            });
        }

    }
}
