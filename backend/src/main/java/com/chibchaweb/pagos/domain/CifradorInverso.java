package com.chibchaweb.pagos.domain;

/** Invierte el orden de los dígitos. */
public class CifradorInverso implements CifradorTarjeta {

    @Override
    public AlgoritmoCifrado algoritmo() {
        return AlgoritmoCifrado.INVERSO;
    }

    @Override
    public String cifrar(String numeroPlano) {
        return new StringBuilder(numeroPlano).reverse().toString();
    }

    @Override
    public String descifrar(String numeroCifrado) {
        return new StringBuilder(numeroCifrado).reverse().toString();
    }
}
