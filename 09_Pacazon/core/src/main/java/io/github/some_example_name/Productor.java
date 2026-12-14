package io.github.some_example_name;

import java.util.concurrent.ThreadLocalRandom;


public class Productor implements Runnable {
    // Almacen donde se guardan los paquetes
    private final Almacen almacen;
    // Indica si este productor hace paquetes amarillos
    private final boolean esAmarillo;

    //Productor
    public Productor(Almacen almacen) {
        this.almacen = almacen;
        this.esAmarillo = false;
    }

    // Constructo
    public Productor(Almacen almacen, boolean esAmarillo) {
        this.almacen = almacen;
        this.esAmarillo = esAmarillo;
    }


    @Override
    public void run() {
        try {
            // Sigue produciendo mientras no lo detengan
            while (!Thread.currentThread().isInterrupted()) {
                // Calcula una pausa al azar entre 1 y 3 segundos
                int espera = ThreadLocalRandom.current().nextInt(1000, 3001);
                // Espera esa pausa antes de crear el siguiente paquete
                Thread.sleep(espera);
                // Guarda paquete amarillo o normal segun corresponda
                if (esAmarillo) {
                    almacen.almacenarAmarillo();
                } else {
                    almacen.almacenar();
                }
            }
        } catch (InterruptedException e) {
            // Marca que el proceso fue interrumpido para cerrarlo bien
            Thread.currentThread().interrupt();
        }
    }
}
