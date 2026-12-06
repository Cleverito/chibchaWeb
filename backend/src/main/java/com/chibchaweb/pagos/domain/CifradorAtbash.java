package com.chibchaweb.pagos.domain;

/** Cambia cada dígito por su opuesto (0 ↔ 9, 1 ↔ 8, ...). */
public class CifradorAtbash implements CifradorTarjeta {

    @Override
    public AlgoritmoCifrado algoritmo() {
        return AlgoritmoCifrado.ATBASH;
    }

    @Override
    public String cifrar(String numeroPlano) {
        return espejo(numeroPlano);
    }

    @Override
    public String descifrar(String numeroCifrado) {
        return espejo(numeroCifrado);
    }

    private static String espejo(String digitos) {
        StringBuilder salida = new StringBuilder(digitos.length());
        for (char c : digitos.toCharArray()) {
            salida.append((char) ('9' - (c - '0')));
        }
        return salida.toString();
    }
}
