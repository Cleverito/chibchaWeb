package com.chibchaweb.pagos.domain;

/** Desplaza cada dígito 3 posiciones (9 → 2). */
public class CifradorCesar implements CifradorTarjeta {

    private static final int DESPLAZAMIENTO = 3;

    @Override
    public AlgoritmoCifrado algoritmo() {
        return AlgoritmoCifrado.CESAR;
    }

    @Override
    public String cifrar(String numeroPlano) {
        return desplazar(numeroPlano, DESPLAZAMIENTO);
    }

    @Override
    public String descifrar(String numeroCifrado) {
        return desplazar(numeroCifrado, 10 - DESPLAZAMIENTO);
    }

    private static String desplazar(String digitos, int cuanto) {
        StringBuilder salida = new StringBuilder(digitos.length());
        for (char c : digitos.toCharArray()) {
            salida.append((char) ('0' + (c - '0' + cuanto) % 10));
        }
        return salida.toString();
    }
}
