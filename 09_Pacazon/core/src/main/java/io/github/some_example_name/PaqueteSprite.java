package io.github.some_example_name;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.math.MathUtils;


public class PaqueteSprite {
    // Imagen del paquete
    public Sprite sprite;
    // Velocidad de caida (en vertical)
    public float velocidadY = 0f;

    // Crea el paqete con su imagen y lo coloca arriba al azar
    private PaqueteSprite(Sprite paqueteImg) {
        // Crea una copia visal a partir de la imagen recibida
        sprite = new Sprite(paqueteImg);
        // Tamaño de 48x48 al paquete
        sprite.setSize(48, 48);
        // Calcula el ancho maximo para que no se salga por la derecha
        float limiteX = Math.max(0f, Gdx.graphics.getWidth() - sprite.getWidth());
        // Coloca el paquete en una posicion aleatoria y arriba (en horizontal )F
        sprite.setPosition(
            MathUtils.random(limiteX),
            Math.max(0f, Gdx.graphics.getHeight() - sprite.getHeight())
        );
    }
}
