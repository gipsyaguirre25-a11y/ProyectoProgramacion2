/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.SolicitudController to edit this template
 */
package Controlador;

import Hilos.Trabajador;
import Modelo.Solicitud;
import Vistas.FrmOperaciones;
import Vistas.PnlSolicitudes;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Objects;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.CountDownLatch;
import java.util.function.Consumer;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author Diana
 */
public class SolicitudController {

    private final PnlSolicitudes panel;
    private final FrmOperaciones vista;
    private final OperacionController operaciones;
    private final Runnable actualizar;
    private final Consumer<Boolean> bloquear;
    private final DefaultTableModel modelo;

    private final ArrayList<Solicitud> solicitudes = new ArrayList<>();

    private int consecutivo = 1;
    private boolean procesando = false;

    public SolicitudController(PnlSolicitudes panel,
            FrmOperaciones vista,
            OperacionController operaciones,
            Runnable actualizar,
            Consumer<Boolean> bloquear) {

        this.panel = panel;
        this.vista = vista;
        this.operaciones = operaciones;
        this.actualizar = actualizar;
        this.bloquear = bloquear;

        modelo = new DefaultTableModel(new String[]{
            "ID", "Tipo", "Origen", "Destino",
            "Monto", "Estado", "Resultado", "Hilo"
        }, 0) {

            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };

        panel.tblSolicitudes.setModel(modelo);

        panel.btnAgregar.addActionListener(e -> agregar());
        panel.btnEliminar.addActionListener(e -> eliminar());
        panel.btnProcesar.addActionListener(e -> procesar());
    }

    private void agregar() {

        if (procesando || vista.cnkError.isSelected()) {
            return;
        }

        try {

            Solicitud solicitud
                    = operaciones.leerSolicitud(consecutivo);

            solicitudes.add(solicitud);

            consecutivo++;

            mostrar();

        } catch (IllegalArgumentException e) {

            panel.mostrarMensaje(e.getMessage());
        }
    }

    private void eliminar() {

        if (procesando) {
            return;
        }

        int fila = panel.tblSolicitudes.getSelectedRow();

        if (fila < 0) {

            panel.mostrarMensaje("Seleccione una solicitud");

            return;
        }

        fila = panel.tblSolicitudes.convertRowIndexToModel(fila);

        Solicitud solicitud = solicitudes.get(fila);

        if (!"PENDIENTE".equals(solicitud.getEstado())) {

            panel.mostrarMensaje(
                    "Solo se pueden eliminar solicitudes pendientes");

            return;
        }

        solicitudes.remove(fila);

        mostrar();
    }

    private void procesar() {

        if (procesando) {
            return;
        }

        ConcurrentLinkedQueue<Solicitud> cola
                = new ConcurrentLinkedQueue<>();

        for (Solicitud solicitud : solicitudes) {

            if ("PENDIENTE".equals(solicitud.getEstado())) {

                cola.add(solicitud);
            }
        }

        if (cola.isEmpty()) {

            panel.mostrarMensaje("No existen solicitudes pendientes");

            return;
        }

        CountDownLatch inicio = null;

        if (esPruebaConcurrente(cola)) {

            int respuesta = panel.preguntar(
                    "¿Esta es la prueba controlada de concurrencia?\n"
                    + "La cuenta debe tener un saldo de ₡10000.",
                    "Prueba de concurrencia"
            );

            if (respuesta == JOptionPane.CANCEL_OPTION
                    || respuesta == JOptionPane.CLOSED_OPTION) {

                return;
            }

            if (respuesta == JOptionPane.YES_OPTION) {

                inicio = new CountDownLatch(2);
            }
        }

        procesando = true;

        cambiarControles(false);

        Thread hilo1 = new Thread(
                new Trabajador(cola, inicio, this::mostrar),
                "Trabajador 1");

        Thread hilo2 = new Thread(
                new Trabajador(cola, inicio, this::mostrar),
                "Trabajador 2");

        hilo1.start();
        hilo2.start();

        // El coordinador espera a los trabajadores con join(),
        // asi el hilo de eventos de Swing nunca queda bloqueado.
        Thread coordinador = new Thread(() -> {

            boolean interrumpido = false;

            while (hilo1.isAlive() || hilo2.isAlive()) {

                try {

                    hilo1.join();
                    hilo2.join();

                } catch (InterruptedException e) {

                    interrumpido = true;
                }
            }

            if (interrumpido) {

                Thread.currentThread().interrupt();
            }

            SwingUtilities.invokeLater(() -> {

                try {

                    actualizar.run();

                } finally {

                    procesando = false;

                    cambiarControles(true);

                    mostrar();
                }

                panel.mostrarMensaje("Procesamiento finalizado");
            });

        }, "Coordinador");

        coordinador.start();
    }

    private boolean esPruebaConcurrente(
            ConcurrentLinkedQueue<Solicitud> cola) {

        if (cola.size() != 2) {

            return false;
        }

        Solicitud[] lista = cola.toArray(new Solicitud[0]);

        Solicitud s1 = lista[0];
        Solicitud s2 = lista[1];

        BigDecimal monto = new BigDecimal("10000");

        return "RETIRO".equals(s1.getTipo())
                && "RETIRO".equals(s2.getTipo())
                && Objects.equals(s1.getOrigen(), s2.getOrigen())
                && s1.getMonto().compareTo(monto) == 0
                && s2.getMonto().compareTo(monto) == 0;
    }

    private void cambiarControles(boolean estado) {

        vista.cmbTipo.setEnabled(estado);
        vista.cmbOrigen.setEnabled(estado);
        vista.cmbDestino.setEnabled(estado);
        vista.txtMonto.setEnabled(estado);
        vista.cnkError.setEnabled(estado);
        vista.btnEjecutar.setEnabled(estado);

        panel.habilitarBotones(estado);

        // No se agregan solicitudes con "Simular error" marcado
        panel.btnAgregar.setEnabled(
                estado && !vista.cnkError.isSelected());

        bloquear.accept(!estado);
    }

    private void mostrar() {

        modelo.setRowCount(0);

        for (Solicitud solicitud : solicitudes) {

            modelo.addRow(new Object[]{
                solicitud.getId(),
                solicitud.getTipo(),
                operaciones.numeroCuenta(solicitud.getOrigen()),
                operaciones.numeroCuenta(solicitud.getDestino()),
                "₡" + solicitud.getMonto().toPlainString(),
                solicitud.getEstado(),
                solicitud.getResultado(),
                solicitud.getHilo()
            });
        }
    }

}
