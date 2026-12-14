package io.github.some_example_name;

public class Almacen {
    // Capacidad maxima del almacen
    private static final int MAX_PAQUETES = 5;
    // Cantidad actual de paquetes guardados
    private int paquetesAlmacenados;
    // Avisos de paquetes amarillos aun sin atender
    private int paquetesAmarillosPendientes;

    // Guarda un paquete normal
    public synchronized void almacenar() throws InterruptedException {
        // Control de produccion, espera si el almacen esta lleno
        while (paquetesAlmacenados >= MAX_PAQUETES) {
            wait();
        }
        // Suma un paquete al total
        paquetesAlmacenados++;
        System.out.println("Paquete almacenado.");
        // Avisa a los demas procesos que hay cambios
        notifyAll();
    }

    // Guarda un paquete amarillo y deja un aviso pendiente
    public synchronized void almacenarAmarillo() throws InterruptedException {
        // Control de produccion: espera si el almacen esta lleno
        while (paquetesAlmacenados >= MAX_PAQUETES) {
            wait();
        }
        // Suma el paquete y anota el aviso amarillo
        paquetesAlmacenados++;
        paquetesAmarillosPendientes++;
        System.out.println("Paquete amarillo almacenado.");
        notifyAll();
    }

    // Saca un paquete del almacen para enviarlo
    public synchronized void servir() throws InterruptedException {
        // Control de logistica, espera si no hay paquetes
        while (paquetesAlmacenados == 0) {
            wait();
        }
        // Resta un paquete del total
        paquetesAlmacenados--;
        System.out.println("Paquete servido.");
        notifyAll();
    }

    // Revisa y gasta un aviso amarillo si hay alguno pendiente
    public synchronized boolean consumirAvisoAmarillo() {
        // Si hay aviso, lo descuenta y confirma
        if (paquetesAmarillosPendientes > 0) {
            paquetesAmarillosPendientes--;
            return true;
        }
        // Si no hay avisos, devuelve falso
        return false;
    }

    // Devuelve cuantos paquetes hay ahora mismo
    public synchronized int getPaquetesAlmacenados() {
        return paquetesAlmacenados;
    }
}
