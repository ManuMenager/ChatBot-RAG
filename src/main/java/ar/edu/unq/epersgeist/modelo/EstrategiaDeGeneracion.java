package ar.edu.unq.epersgeist.modelo;

import java.util.Random;

public class EstrategiaDeGeneracion {

    private static Random random = new Random();
    private static Boolean esFijo = false;
    private static int siguienteInt = 0;
    private static int siguienteFloat = 0;

    public static int nextInt(int x){
        int resultado;
        if (!esFijo){ resultado = random.nextInt(x); }
        else {
            siguienteInt = (siguienteInt + 1) % x;
            resultado = siguienteInt;
        }
        return resultado;
    }

    public static float nextFloat() {
        if (!esFijo) {
            return random.nextFloat();
        }

        float resultado = siguienteFloat / 10.0f;
        siguienteFloat = (siguienteFloat + 1) % 10;

        return resultado;
    }

    public static void fijarEstrategia(){
        esFijo = true;
        siguienteInt = 0;
        siguienteFloat = 0;
    }

    public static void aleatorizarEstrategia(){
        esFijo = false;
    }
}
