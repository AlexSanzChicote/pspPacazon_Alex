package io.github.some_example_name;

import java.util.Queue;
import java.util.concurrent.ThreadLocalRandom;

public class Logistica implements Runnable {
    // Almacen de donde se sacan los paquetes
    private final Almacen almacen;
    // Cola para avisar al juego de los paquetes que salen
    private final Queue<Boolean> avisosPaquetes;

    //Constructor
    public Logistica(Almacen almacen, Queue<Boolean> avisosPaquetes) {
        this.almacen = almacen;
        this.avisosPaquetes = avisosPaquetes;
    }

    @Override
    public void run() {
        try {
            // Sigue trabajando mientras no lo detengan
            while (!Thread.currentThread().isInterrupted()) {
                // Calcula una pausa al azar entre 1.2 y 2.8 segundos
                int espera = ThreadLocalRandom.current().nextInt(1200, 2800);
                // Espera esa pausa antes de sacar otro paquete
                Thread.sleep(espera);
                // Saca un paquete del almacen
                almacen.servir();
                // Avisa l juego de que hay un paquete (true= amarillo, false= normal)
                avisosPaquetes.offer(almacen.consumirAvisoAmarillo());
            }
        } catch (InterruptedException e) {
            // Marcaque el proceso fue interrumpido para cerrarlo bien
            Thread.currentThread().interrupt();
        }
    }
}
