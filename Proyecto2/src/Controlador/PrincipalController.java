/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Controlador;

import Vistas.FrmClientes;
import Vistas.FrmCuentas;
import Vistas.FrmHistorial;
import Vistas.FrmOperaciones;
import Vistas.FrmPrincipal;
import Vistas.PnlSolicitudes;
import java.awt.BorderLayout;
import javax.swing.JFrame;

/**
 * Controlador del menu principal: crea los modulos, conecta cada vista
 * con su controlador y mantiene actualizados los datos entre modulos.
 *
 * @author Diana
 */
public class PrincipalController {

    private final FrmPrincipal vista;

    private final FrmClientes clientes;
    private final FrmCuentas cuentas;
    private final FrmOperaciones operaciones;
    private final FrmHistorial historial;
    private final PnlSolicitudes solicitudes;

    private final CuentaController cuentaController;
    private final OperacionController operacionController;
    private final HistorialController historialController;

    public PrincipalController(FrmPrincipal vista) {

        this.vista = vista;

        // Crear vistas
        clientes = new FrmClientes();
        cuentas = new FrmCuentas();
        operaciones = new FrmOperaciones();
        historial = new FrmHistorial();
        solicitudes = new PnlSolicitudes();

        clientes.setDefaultCloseOperation(JFrame.HIDE_ON_CLOSE);
        cuentas.setDefaultCloseOperation(JFrame.HIDE_ON_CLOSE);
        operaciones.setDefaultCloseOperation(JFrame.HIDE_ON_CLOSE);
        historial.setDefaultCloseOperation(JFrame.HIDE_ON_CLOSE);

        // El panel de solicitudes se muestra dentro de Operaciones
        operaciones.pnlContenedor.add(solicitudes, BorderLayout.CENTER);
        operaciones.pack();

        // Crear controladores
        cuentaController = new CuentaController(cuentas, this::actualizar);

        historialController = new HistorialController(historial);

        operacionController = new OperacionController(
                operaciones,
                solicitudes,
                this::actualizar
        );

        new ClienteController(clientes, this::actualizarClientes);

        new SolicitudController(
                solicitudes,
                operaciones,
                operacionController,
                this::actualizar,
                this::bloquear
        );

        // Navegacion del menu
        vista.getBtnClientes().addActionListener(e -> abrirClientes());
        vista.getBtnCuentas().addActionListener(e -> abrirCuentas());
        vista.getBtnOperaciones().addActionListener(e -> abrirOperaciones());
        vista.getBtnHistorial().addActionListener(e -> abrirHistorial());
    }

    private void abrirClientes() {

        clientes.setVisible(true);
    }

    private void abrirCuentas() {

        cuentaController.cargarClientes();
        cuentaController.cargar();

        cuentas.setVisible(true);
    }

    private void abrirOperaciones() {

        operacionController.cargarCuentas();

        operaciones.setVisible(true);
    }

    private void abrirHistorial() {

        historialController.cargar();

        historial.setVisible(true);
    }

    // Refresca saldos, cuentas e historial despues de cada cambio
    private void actualizar() {

        cuentaController.cargar();
        operacionController.cargarCuentas();
        historialController.cargar();
    }

    private void actualizarClientes() {

        cuentaController.cargarClientes();
        actualizar();
    }

    // Mientras los hilos procesan, no se permite modificar
    // clientes, cuentas ni cerrar las ventanas.
    private void bloquear(boolean estado) {

        boolean habilitado = !estado;

        vista.habilitarBotones(habilitado);
        clientes.habilitarBotones(habilitado);
        cuentas.habilitarBotones(habilitado);

        operaciones.setDefaultCloseOperation(
                estado ? JFrame.DO_NOTHING_ON_CLOSE
                        : JFrame.HIDE_ON_CLOSE);

        vista.setDefaultCloseOperation(
                estado ? JFrame.DO_NOTHING_ON_CLOSE
                        : JFrame.EXIT_ON_CLOSE);
    }
}
