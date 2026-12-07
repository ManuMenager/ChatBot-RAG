package ar.edu.unq.epersgeist.modelo;

import java.util.Random;

public class EstrategiaDePelea {

    private static Integer valorAtaque = null;
    private static Integer valorDefensa = null;
    private static Random random = new Random();

    public static int getNivelDeDefensa() {
        Integer nivelDeDefensa = valorDefensa;
        if(valorDefensa == null) {
            nivelDeDefensa = random.nextInt(100) + 1;
        }
        return nivelDeDefensa;
    }

    public static int getNivelDeAtaque(int nivelDeConexion) {
        Integer nivelDeAtaque = valorAtaque;
        if(valorAtaque == null) {
            nivelDeAtaque = Math.min(random.nextInt(10) + 1 + nivelDeConexion, 100);
        }
        return nivelDeAtaque;
    }

    public static void setNivelDeAtaque(Integer valorAtaqueSeteado) {
        valorAtaque = valorAtaqueSeteado;
    }

    public static void setNivelDeDefensa(Integer valorDefensaSeteado) {
        valorDefensa = valorDefensaSeteado;
    }

    public static void reset() {
        setNivelDeAtaque(null);
        setNivelDeDefensa(null);
    }
}
