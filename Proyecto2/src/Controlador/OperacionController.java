package Controlador;

import DAO.OperacionDAO;
import DAO.CuentaDAO;
import Modelo.Cuenta;
import Modelo.Solicitud;
import Vistas.FrmOperaciones;
import Vistas.PnlSolicitudes;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.sql.SQLException;
import javax.swing.JOptionPane;
/**
 *
 * @author gipsy
 */

public class OperacionController {

    private final FrmOperaciones vista;
    private final PnlSolicitudes panel;
    private final OperacionDAO dao;
    private final CuentaDAO cuentaDAO;
    private final Runnable actualizar;

    private ArrayList<Cuenta> cuentas = new ArrayList<>();

    public OperacionController(FrmOperaciones vista,
            PnlSolicitudes panel, Runnable actualizar) {

        this.vista = vista;
        this.panel = panel;
        this.actualizar = actualizar;

        dao = new OperacionDAO();
        cuentaDAO = new CuentaDAO();

        vista.cmbTipo.removeAllItems();
        vista.cmbTipo.addItem("DEPOSITO");
        vista.cmbTipo.addItem("RETIRO");
        vista.cmbTipo.addItem("TRANSFERENCIA");

        vista.cmbTipo.addActionListener(e -> adaptarFormulario());

        vista.btnEjecutar.addActionListener(e -> ejecutarOperacion());

        vista.cnkError.addActionListener(e -> {

            panel.btnAgregar.setEnabled(
                    !vista.cnkError.isSelected());

        });

        cargarCuentas();
        adaptarFormulario();
    }

    public void cargarCuentas() {
        try {
            cuentas = cuentaDAO.listar(null);

            vista.cmbOrigen.removeAllItems();
            vista.cmbDestino.removeAllItems();

            for (Cuenta cuenta : cuentas) {

                String texto = cuenta.toString()
                        + " (" + cuenta.getEstado() + ")";

                vista.cmbOrigen.addItem(texto);
                vista.cmbDestino.addItem(texto);
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(vista, e.getMessage());
        }
    }

    public void adaptarFormulario() {

        String tipo = (String) vista.cmbTipo.getSelectedItem();

        boolean origen = !"DEPOSITO".equals(tipo);
        boolean destino = !"RETIRO".equals(tipo);
        boolean transferencia = "TRANSFERENCIA".equals(tipo);

        vista.lblOrigen.setVisible(origen);
        vista.cmbOrigen.setVisible(origen);

        vista.lblDestino.setVisible(destino);
        vista.cmbDestino.setVisible(destino);

        vista.cnkError.setVisible(transferencia);

        if (!transferencia) {
            vista.cnkError.setSelected(false);
        }

        panel.btnAgregar.setEnabled(
                !vista.cnkError.isSelected());
    }

    public Solicitud leerSolicitud(int id) {

        String tipo = (String) vista.cmbTipo.getSelectedItem();

        Integer origen = null;
        Integer destino = null;

        BigDecimal monto;

        try {

            monto = new BigDecimal(
                    vista.txtMonto.getText().trim());

        } catch (NumberFormatException e) {

            throw new IllegalArgumentException(
                    "Ingrese un monto valido");
        }

        if (!"DEPOSITO".equals(tipo)
                && vista.cmbOrigen.getSelectedIndex() >= 0) {

            origen = cuentas.get(
                    vista.cmbOrigen.getSelectedIndex())
                    .getIdCuenta();
        }

        if (!"RETIRO".equals(tipo)
                && vista.cmbDestino.getSelectedIndex() >= 0) {

            destino = cuentas.get(
                    vista.cmbDestino.getSelectedIndex())
                    .getIdCuenta();
        }

        dao.validarDatos(tipo, origen, destino, monto);

        return new Solicitud(id, tipo, origen, destino, monto);
    }

    private void ejecutarOperacion() {

        try {

            Solicitud solicitud = leerSolicitud(0);

            String resultado = dao.ejecutar(
                    solicitud.getTipo(),
                    solicitud.getOrigen(),
                    solicitud.getDestino(),
                    solicitud.getMonto(),
                    vista.cnkError.isSelected()
            );

            actualizar.run();

            JOptionPane.showMessageDialog(vista, resultado);

        } catch (SQLException | IllegalArgumentException e) {

            actualizar.run();

            JOptionPane.showMessageDialog(vista, e.getMessage());
        }
    }

    public String numeroCuenta(Integer id) {

        if (id == null) {
            return "";
        }

        for (Cuenta cuenta : cuentas) {

            if (cuenta.getIdCuenta() == id) {
                return cuenta.getNumeroCuenta();
            }
        }

        return String.valueOf(id);
    }
}