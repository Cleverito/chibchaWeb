package com.chibchaweb.pagos.domain;

import java.util.EnumMap;
import java.util.Map;

/**
 * Elige la estrategia de cifrado de cada tarjeta y devuelve la que se usó
 * para descifrarla. El algoritmo depende del último dígito del número, así
 * que no todas las tarjetas quedan cifradas igual.
 */
public class SelectorCifrador {

    private final Map<AlgoritmoCifrado, CifradorTarjeta> cifradores = new EnumMap<>(AlgoritmoCifrado.class);

    public SelectorCifrador() {
        for (CifradorTarjeta cifrador : new CifradorTarjeta[] {
                new CifradorCesar(), new CifradorInverso(), new CifradorAtbash(), new CifradorXor() }) {
            cifradores.put(cifrador.algoritmo(), cifrador);
        }
    }

    public CifradorTarjeta elegir(String numeroPlano) {
        int ultimo = numeroPlano.charAt(numeroPlano.length() - 1) - '0';
        AlgoritmoCifrado[] algoritmos = AlgoritmoCifrado.values();
        return cifradores.get(algoritmos[ultimo % algoritmos.length]);
    }

    public CifradorTarjeta porAlgoritmo(AlgoritmoCifrado algoritmo) {
        return cifradores.get(algoritmo);
    }
}
