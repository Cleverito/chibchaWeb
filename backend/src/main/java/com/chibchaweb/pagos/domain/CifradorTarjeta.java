package com.chibchaweb.pagos.domain;

/**
 * Strategy: forma de cifrar el número de la tarjeta. Cada algoritmo es una
 * clase; TarjetaCredito no sabe cuál usa, solo guarda su nombre para poder
 * descifrar después (por ejemplo, al cobrar).
 */
public interface CifradorTarjeta {

    AlgoritmoCifrado algoritmo();

    String cifrar(String numeroPlano);

    String descifrar(String numeroCifrado);
}
