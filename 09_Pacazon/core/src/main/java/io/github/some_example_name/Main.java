package io.github.some_example_name;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.utils.ScreenUtils;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;

/** {@link com.badlogic.gdx.ApplicationListener} implementation shared by all platforms. */

public class Main extends ApplicationAdapter {
    // Dibuja imagenes en pantalla por lotes
    private SpriteBatch batch;
    // Velocidad de movimiento de la camioneta (en horizontal)
    private float velocidadCamioneta = 400f;
    // Imagen de la camioneta mirando a la derecha
    private Texture camionetaImgD;
    // Imagen de la camioneta mirando a la izquierda
    private Texture camionetaImgI;
    // Elemento visual de la camioneta en pantalla
    private Sprite camionetaSprite;

    // Imagen del paquete normal
    private Texture paqueteImg;
    // Imagen del paquete amarillo
    private Texture paqueteAmImg;
    // Lista de paquetes que estan cayendo ahora mismo
    private final List<Sprite> paquetes = new ArrayList<>();

    // Velocidad de caida de los paquetes
    private static final float GRAVEDAD = -250f; // Pixeles por segundo

    // Imagenes de los distintos niveles del almacen
    private final Texture[] almacenImagenes = new Texture[6];
    // Dibujo actual de la barra del almacen
    private Sprite almacenSprite;

    // Vidas restantes
    private int vidas = 3;
    // Imagenes de las barras de vida
    private final Texture[] vidaImagenes = new Texture[4];
    // Dibujo actual de la barra de vida
    private Sprite vidaSprite;
    // Evita seguir jugando cuando se esta cerrando el juego
    private boolean cerrando = false;
    // Evita limpiar las imagenes mas de una vez
    private boolean recursosLiberados = false;

    // Almacen compartido entre produccion y logistica
    Almacen almacen;
    // Hilo que crea paquetes normales
    private Thread hiloProductor;
    // Hilo que crea paquetes amarillos
    private Thread hiloProductorAmarillo;
    // Hilo que saca paquetes del almacen
    private Thread hiloLogistica;
    // Cola para pasar avisos de paquetes al juego
    private final Queue<Boolean> avisosPaquetes = new ConcurrentLinkedQueue<>();


    @Override
    public void create() {
        batch = new SpriteBatch();
        camionetaImgD = new Texture("camionetaD.png");
        camionetaSprite = new Sprite(camionetaImgD);
        camionetaImgI = new Texture("camionetaI.png");

        // Ajusta el tamaño y la posicion inicial de la camioneta
        camionetaSprite.setSize(128, 128);
        camionetaSprite.setPosition(10, 10);

        paqueteImg = new Texture("paquete.png");
        paqueteAmImg = new Texture("paqueteAm.png");

        // Carga las imagenes del almacen del 0 al 5
        for (int i = 0; i < almacenImagenes.length; i++) {
            almacenImagenes[i] = new Texture(
                "animaciones/estadoalmacen/almacen-" + i + ".png"
            );
        }
        almacenSprite = new Sprite(almacenImagenes[0]);
        // Mantiene la proporcion original al fijar el ancho en 160
        almacenSprite.setSize(
            160f,
            160f * almacenImagenes[0].getHeight() / almacenImagenes[0].getWidth()
        );

        for (int i = 0; i < vidaImagenes.length; i++) {
            vidaImagenes[i] = new Texture(
                "animaciones/estadovida/vida-" + i + ".png"
            );
        }
        vidaSprite = new Sprite(vidaImagenes[vidas]);
        vidaSprite.setSize(
            160f,
            160f * vidaImagenes[vidas].getHeight() / vidaImagenes[vidas].getWidth()
        );

        almacen = new Almacen();
        hiloProductor = new Thread(new Productor(almacen), "Productor");
        hiloProductorAmarillo = new Thread(new Productor(almacen, true), "ProductorAmarillo");
        hiloLogistica = new Thread(new Logistica(almacen, avisosPaquetes), "Logistica");

        // Inicia los hilos en segundo plano
        hiloProductor.start();
        hiloProductorAmarillo.start();
        hiloLogistica.start();
    }


    @Override
    public void render() {
        // Sale pronto si el juego ya esta cerrandose
        if (cerrando) {
            return;
        }

        // Limpia la pantalla con un color de fondo oscuro
        ScreenUtils.clear(0.15f, 0.15f, 0.2f, 1f);

        Boolean esAmarillo;
        // Crea en pantalla todos los paquetes pendientes que aviso logistica
        while ((esAmarillo = avisosPaquetes.poll()) != null) {
            crearPaquete(esAmarillo);
        }

        int paquetesAlmacenados = almacen.getPaquetesAlmacenados();
        // Cambia el dibujo segun cuantos paquetes haya guardados
        almacenSprite.setRegion(almacenImagenes[paquetesAlmacenados]);
        // Coloca la barra arriba a la izquierda
        almacenSprite.setPosition(
            10f,
            Math.max(0f, Gdx.graphics.getHeight() - almacenSprite.getRegionHeight() - 10f)
        );

        vidaSprite.setRegion(vidaImagenes[Math.max(0, vidas)]);
        // Coloca la barra de vida
        vidaSprite.setPosition(
            Math.max(0f, Gdx.graphics.getWidth() - vidaSprite.getRegionWidth() - 10f),
            Math.max(0f, Gdx.graphics.getHeight() - vidaSprite.getRegionHeight() - 10f)
        );

        // Tiempo transcurrido desde el ultimo fotograma
        float delta = Gdx.graphics.getDeltaTime();
        // Distancia a mover este fotograma
        float desplazamiento = velocidadCamioneta * delta;

        // Mueve a la derecha si se pulsa la flecha derecha
        if (Gdx.input.isKeyPressed(Input.Keys.RIGHT)) {
            // Evita salirse del borde derecho de la pantalla
            if (camionetaSprite.getX() + camionetaSprite.getWidth() + desplazamiento < Gdx.graphics.getWidth()) {
                camionetaSprite.setRegion(camionetaImgD);
                camionetaSprite.translateX(desplazamiento);
            }
        }
        // Mueve a la izquierda si se pulsa la flecha izquierda
        if (Gdx.input.isKeyPressed(Input.Keys.LEFT)) {
            if (camionetaSprite.getX() - desplazamiento > 0) {
                camionetaSprite.setRegion(camionetaImgI);
                camionetaSprite.translateX(-desplazamiento);
            }
        }

        // Recorre los paquetes para moverlos y comprobar choques
        Iterator<Sprite> iterador = paquetes.iterator();
        while (iterador.hasNext()) {
            Sprite paquete = iterador.next();
            // Hace caer el paquete
            paquete.translateY(GRAVEDAD * delta);

            // Si llega al suelo, lo quita y resta una vida
            if (paquete.getY() < 0f) {
                iterador.remove();
                vidas--;
                // Si se acaban las vidas, detiene hilos y cierra el juego
                if (vidas <= 0) {
                    vidas = 0;
                    cerrando = true;
                    if (hiloProductor != null) hiloProductor.interrupt();
                    if (hiloProductorAmarillo != null) hiloProductorAmarillo.interrupt();
                    if (hiloLogistica != null) hiloLogistica.interrupt();
                    dispose();
                    Gdx.app.exit();
                    return;
                }
            }
            // Si toca la camioneta, lo recoge y lo quita de pantalla
            else if (camionetaSprite.getBoundingRectangle()
                .overlaps(paquete.getBoundingRectangle())) {
                iterador.remove();
            }
        }

        // Empieza a dibujar todo en pantalla
        batch.begin();
        almacenSprite.draw(batch);
        vidaSprite.draw(batch);
        camionetaSprite.draw(batch);
        for (Sprite paquete : paquetes) {
            paquete.draw(batch);
        }
        // Termina y muestra lo dibujado
        batch.end();
    }

    // Libera memoria de imagenes y recursos al cerrar
    @Override
    public void dispose() {
        if (recursosLiberados) {
            return;
        }
        recursosLiberados = true;

        if (batch != null) batch.dispose();
        if (camionetaImgD != null) camionetaImgD.dispose();
        if (camionetaImgI != null) camionetaImgI.dispose();
        if (paqueteImg != null) paqueteImg.dispose();
        if (paqueteAmImg != null) paqueteAmImg.dispose();
        for (Texture imagen : almacenImagenes) {
            if (imagen != null) imagen.dispose();
        }
        for (Texture imagen : vidaImagenes) {
            if (imagen != null) imagen.dispose();
        }
    }

    // Crea un nuevo paquete arriba y lo añade a la lista
    public void crearPaquete(boolean esAmarillo) {
        // Elige imagen amarilla o normal segun el aviso
        Texture textura = esAmarillo ? paqueteAmImg : paqueteImg;
        Sprite paquete = new Sprite(textura);
        paquete.setSize(48, 48);
        float limiteX = Math.max(0f, Gdx.graphics.getWidth() - paquete.getWidth());
        // Lo coloca arriba en una posicion  aleatoria
        paquete.setPosition(
            MathUtils.random(limiteX),
            Math.max(0f, Gdx.graphics.getHeight() - paquete.getHeight())
        );
        paquetes.add(paquete);
    }
}
