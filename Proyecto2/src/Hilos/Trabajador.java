/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Hilos;

import DAO.OperacionDAO;
import Modelo.Solicitud;
import java.sql.SQLException;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import javax.swing.SwingUtilities;

/**
 *
 * @author Diana
 */
public class Trabajador implements Runnable {

    private final ConcurrentLinkedQueue<Solicitud> cola;
    private final CountDownLatch inicio;
    private final Runnable actualizar;
    private final OperacionDAO dao;

    public Trabajador(ConcurrentLinkedQueue<Solicitud> cola,
            CountDownLatch inicio, Runnable actualizar) {

        this.cola = cola;
        this.inicio = inicio;
        this.actualizar = actualizar;

        dao = new OperacionDAO();
    }

    @Override
    public void run() {

        Solicitud solicitud;
        boolean primera = true;

        while ((solicitud = cola.poll()) != null) {

            Solicitud actual = solicitud;

            String nombre = Thread.currentThread().getName();

            SwingUtilities.invokeLater(() -> {

                actual.setEstado("PROCESANDO");
                actual.setHilo(nombre);

                actualizar.run();
            });

            try {

                if (primera && inicio != null) {

                    primera = false;

                    inicio.countDown();

                    if (!inicio.await(5, TimeUnit.SECONDS)) {

                        throw new IllegalStateException(
                                "No fue posible coordinar los hilos");
                    }
                }

                String resultado = dao.ejecutar(
                        actual.getTipo(),
                        actual.getOrigen(),
                        actual.getDestino(),
                        actual.getMonto(),
                        false
                );

                if (resultado.startsWith("APLICADO:")) {

                    finalizar(actual, "APLICADA", resultado);

                } else {

                    finalizar(actual, "RECHAZADA", resultado);
                }

            } catch (InterruptedException e) {

                Thread.currentThread().interrupt();

                finalizar(actual, "ERROR",
                        "Procesamiento interrumpido");

                return;

            } catch (SQLException | RuntimeException e) {

                finalizar(actual, "ERROR", e.getMessage());
            }
        }
    }

    private void finalizar(Solicitud solicitud,
            String estado, String resultado) {

        SwingUtilities.invokeLater(() -> {

            solicitud.setEstado(estado);
            solicitud.setResultado(resultado);

            actualizar.run();
        });
    }

}
