/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Controlador;

import DAO.ClienteDAO;
import DAO.CuentaDAO;
import Modelo.Cliente;
import Modelo.Cuenta;
import Vistas.FrmCuentas;
import java.util.ArrayList;
import java.sql.SQLException;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author Diana
 */
public class CuentaController {

    private final FrmCuentas vista;
    private final CuentaDAO dao;
    private final ClienteDAO clienteDAO;
    private final Runnable actualizar;
    private final DefaultTableModel modelo;

    private ArrayList<Cliente> clientes = new ArrayList<>();
    private ArrayList<Cuenta> cuentas = new ArrayList<>();

    public CuentaController(FrmCuentas vista, Runnable actualizar) {

        this.vista = vista;
        this.actualizar = actualizar;

        dao = new CuentaDAO();
        clienteDAO = new ClienteDAO();

        modelo = new DefaultTableModel(new String[]{
            "Numero de cuenta",
            "Propietario",
            "Saldo",
            "Fecha de apertura",
            "Estado"
        }, 0) {

            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };

        vista.getTblCuentas().setModel(modelo);

        vista.getBtnCrear().addActionListener(e -> crear());
        vista.getBtnBuscar().addActionListener(e -> buscar());
        vista.getBtnTodos().addActionListener(e -> cargar());
        vista.getBtnCerrar().addActionListener(e -> cerrar());

        cargarClientes();
        cargar();
    }

    public void cargarClientes() {

        vista.getCmbCliente().removeAllItems();
        clientes.clear();

        try {

            clientes = clienteDAO.listar();

            for (Cliente cliente : clientes) {

                vista.getCmbCliente().addItem(
                        cliente.getIdentificacion()
                        + " - " + cliente.getNombre());
            }

        } catch (SQLException e) {

            vista.mostrarMensaje(
                    "Error de base de datos: " + e.getMessage());
        }
    }

    public void cargar() {

        try {

            mostrar(dao.listar(null));

        } catch (SQLException e) {

            vista.mostrarMensaje(
                    "Error de base de datos: " + e.getMessage());
        }
    }

    private void buscar() {

        int posicion = vista.getCmbCliente().getSelectedIndex();

        if (posicion < 0) {

            vista.mostrarMensaje("Seleccione un cliente");
            return;
        }

        try {

            int idCliente = clientes.get(posicion).getIdCliente();

            mostrar(dao.listar(idCliente));

        } catch (SQLException e) {

            vista.mostrarMensaje(
                    "Error de base de datos: " + e.getMessage());
        }
    }

    private void crear() {

        int posicion = vista.getCmbCliente().getSelectedIndex();

        if (posicion < 0) {

            vista.mostrarMensaje("Seleccione un cliente");
            return;
        }

        try {

            int idCliente = clientes.get(posicion).getIdCliente();

            // CallableStatement: sp_crear_cuenta devuelve el ID generado
            int idCuenta = dao.crearCuenta(idCliente);

            cargar();
            actualizar.run();

            vista.mostrarMensaje(
                    "Cuenta creada correctamente. ID: " + idCuenta);

        } catch (SQLException e) {

            vista.mostrarMensaje(
                    "Error de base de datos: " + e.getMessage());
        }
    }

    private void cerrar() {

        int fila = vista.getTblCuentas().getSelectedRow();

        if (fila < 0) {

            vista.mostrarMensaje("Seleccione una cuenta");
            return;
        }

        fila = vista.getTblCuentas().convertRowIndexToModel(fila);

        Cuenta cuenta = cuentas.get(fila);

        if (!vista.confirmar("¿Desea cerrar la cuenta "
                + cuenta.getNumeroCuenta() + "?")) {

            return;
        }

        try {

            // El UPDATE solo afecta la cuenta si esta ACTIVA y con saldo 0
            if (dao.cerrarCuenta(cuenta.getIdCuenta())) {

                cargar();
                actualizar.run();

                vista.mostrarMensaje("Cuenta cerrada correctamente");

            } else {

                vista.mostrarMensaje(
                        "La cuenta debe estar activa y tener saldo cero");
            }

        } catch (SQLException e) {

            vista.mostrarMensaje(
                    "Error de base de datos: " + e.getMessage());
        }
    }

    private void mostrar(ArrayList<Cuenta> lista) {

        cuentas = lista;

        modelo.setRowCount(0);

        for (Cuenta cuenta : cuentas) {

            modelo.addRow(new Object[]{
                cuenta.getNumeroCuenta(),
                cuenta.getPropietario(),
                "₡" + cuenta.getSaldo().toPlainString(),
                cuenta.getFechaApertura(),
                cuenta.getEstado()
            });
        }
    }

}
