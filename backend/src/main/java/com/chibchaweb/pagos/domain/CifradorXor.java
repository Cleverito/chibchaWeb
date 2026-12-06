package com.chibchaweb.pagos.domain;

import java.nio.charset.StandardCharsets;
import java.util.HexFormat;

/** Aplica XOR con una clave a cada carácter y guarda el resultado en hexadecimal. */
public class CifradorXor implements CifradorTarjeta {

    private static final byte[] CLAVE = "ChibchaWeb".getBytes(StandardCharsets.US_ASCII);

    @Override
    public AlgoritmoCifrado algoritmo() {
        return AlgoritmoCifrado.XOR;
    }

    @Override
    public String cifrar(String numeroPlano) {
        return HexFormat.of().formatHex(xor(numeroPlano.getBytes(StandardCharsets.US_ASCII)));
    }

    @Override
    public String descifrar(String numeroCifrado) {
        return new String(xor(HexFormat.of().parseHex(numeroCifrado)), StandardCharsets.US_ASCII);
    }

    private static byte[] xor(byte[] datos) {
        byte[] salida = new byte[datos.length];
        for (int i = 0; i < datos.length; i++) {
            salida[i] = (byte) (datos[i] ^ CLAVE[i % CLAVE.length]);
        }
        return salida;
    }
}
