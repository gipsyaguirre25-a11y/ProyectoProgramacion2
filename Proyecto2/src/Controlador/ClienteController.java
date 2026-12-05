/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Controlador;

import DAO.ClienteDAO;
import Modelo.Cliente;
import Vistas.FrmClientes;
import java.sql.SQLException;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author Diana
 */
public class ClienteController {

    private final FrmClientes vista;
    private final ClienteDAO dao;
    private final Runnable actualizar;
    private int idSeleccionado = 0;

    public ClienteController(FrmClientes vista) {

        this(vista, () -> {
        });
    }

    public ClienteController(FrmClientes vista, Runnable actualizar) {

        this.vista = vista;
        this.actualizar = actualizar;
        this.dao = new ClienteDAO();

        vista.getBtnRegistrar().addActionListener(e -> registrar());
        vista.getBtnEditar().addActionListener(e -> editar());
        vista.getBtnEliminar().addActionListener(e -> eliminar());
        vista.getBtnLimpiar().addActionListener(e -> limpiar());
        vista.getBtnBuscar().addActionListener(e -> cargarTabla());

        vista.getTblClientes().getSelectionModel()
                .addListSelectionListener(e -> {
                    if (!e.getValueIsAdjusting()) {
                        seleccionar();
                    }
                });

        cargarTabla();
    }

    private void cargarTabla() {

        DefaultTableModel modelo = new DefaultTableModel(
                new String[]{
                    "ID", "Identificacion", "Nombre",
                    "Telefono", "Correo"
                }, 0) {

            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };

        try {

            for (Cliente c : dao.buscar(
                    vista.getTxtBuscar().getText().trim())) {

                modelo.addRow(new Object[]{
                    c.getIdCliente(),
                    c.getIdentificacion(),
                    c.getNombre(),
                    c.getTelefono(),
                    c.getCorreo()
                });
            }

            vista.getTblClientes().setModel(modelo);

        } catch (SQLException e) {

            mostrarMensaje(e.getMessage());
        }
    }

    private Cliente obtenerDatos() {

        Cliente c = new Cliente();

        c.setIdCliente(idSeleccionado);
        c.setIdentificacion(
                vista.getTxtIdentificacion().getText().trim());
        c.setNombre(
                vista.getTxtNombre().getText().trim());
        c.setTelefono(
                vista.getTxtTelefono().getText().trim());
        c.setCorreo(
                vista.getTxtCorreo().getText().trim());

        if (c.getIdentificacion().isEmpty()
                || c.getNombre().isEmpty()
                || c.getTelefono().isEmpty()
                || c.getCorreo().isEmpty()) {

            throw new IllegalArgumentException(
                    "Complete todos los campos");
        }

        if (c.getIdentificacion().length() > 20
                || c.getNombre().length() > 120
                || c.getTelefono().length() > 20
                || c.getCorreo().length() > 120) {

            throw new IllegalArgumentException(
                    "Los datos superan el tamaño permitido");
        }

        if (!c.getCorreo().matches(
                "^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {

            throw new IllegalArgumentException(
                    "Ingrese un correo electronico valido");
        }

        return c;
    }

    private void registrar() {

        try {

            if (dao.insertar(obtenerDatos())) {

                mostrarMensaje(
                        "Cliente registrado correctamente");

                limpiar();
                cargarTabla();
                actualizar.run();
            }

        } catch (SQLException | IllegalArgumentException e) {

            mostrarError(e);
        }
    }

    private void editar() {

        if (idSeleccionado == 0) {

            mostrarMensaje("Seleccione un cliente");
            return;
        }

        try {

            if (dao.actualizar(obtenerDatos())) {

                mostrarMensaje("Cliente actualizado");

                limpiar();
                cargarTabla();
                actualizar.run();
            }

        } catch (SQLException | IllegalArgumentException e) {

            mostrarError(e);
        }
    }

    private void eliminar() {

        if (idSeleccionado == 0) {

            mostrarMensaje("Seleccione un cliente");
            return;
        }

        if (vista.confirmar("¿Desea eliminar el cliente?")) {

            try {

                if (dao.eliminar(idSeleccionado)) {

                    mostrarMensaje("Cliente eliminado");

                    limpiar();
                    cargarTabla();
                    actualizar.run();
                }

            } catch (SQLException e) {

                mostrarError(e);
            }
        }
    }

    private void seleccionar() {

        int fila = vista.getTblClientes().getSelectedRow();

        if (fila == -1) {

            idSeleccionado = 0;
            return;
        }

        idSeleccionado = Integer.parseInt(
                vista.getTblClientes()
                        .getValueAt(fila, 0).toString());

        vista.getTxtIdentificacion().setText(
                vista.getTblClientes()
                        .getValueAt(fila, 1).toString());

        vista.getTxtNombre().setText(
                vista.getTblClientes()
                        .getValueAt(fila, 2).toString());

        vista.getTxtTelefono().setText(
                vista.getTblClientes()
                        .getValueAt(fila, 3).toString());

        vista.getTxtCorreo().setText(
                vista.getTblClientes()
                        .getValueAt(fila, 4).toString());
    }

    private void limpiar() {

        idSeleccionado = 0;

        vista.limpiarCampos();
    }

    private void mostrarError(Exception e) {

        if (e instanceof SQLException) {

            SQLException error = (SQLException) e;

            if (error.getErrorCode() == 1062) {

                mostrarMensaje("La identificacion ya existe");
                return;
            }

            if (error.getErrorCode() == 1451) {

                mostrarMensaje(
                        "No se puede eliminar un cliente "
                        + "con cuentas activas o cerradas");

                return;
            }
        }

        mostrarMensaje(e.getMessage());
    }

    private void mostrarMensaje(String mensaje) {

        vista.mostrarMensaje(mensaje);
    }
}
