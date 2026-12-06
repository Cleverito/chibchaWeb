package com.chibchaweb.pagos.domain;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Objects;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;

/** Tarjeta de crédito. El número se guarda cifrado; solo se muestran los últimos 4 dígitos. */
@Entity
@DiscriminatorValue("TARJETA_CREDITO")
public class TarjetaCredito extends MedioPago {

    @Enumerated(EnumType.STRING)
    @Column(name = "franquicia", length = 12)
    private Franquicia franquicia;

    @Column(name = "numero_cifrado", length = 64)
    private String numeroCifrado;

    @Column(name = "ultimos_digitos", length = 4)
    private String ultimosDigitos;

    @Enumerated(EnumType.STRING)
    @Column(name = "algoritmo_cifrado", length = 10)
    private AlgoritmoCifrado algoritmoCifrado;

    /** YearMonth: se guarda el primer día del mes. */
    @Column(name = "fecha_expiracion")
    private LocalDate fechaExpiracion;

    @Column(name = "verificada", nullable = false)
    private boolean verificada;

    /** Para JPA. */
    protected TarjetaCredito() {
    }

    public TarjetaCredito(Long idPerfil, String titular, Franquicia franquicia, YearMonth fechaExpiracion) {
        super(idPerfil, titular);
        this.franquicia = Objects.requireNonNull(franquicia);
        this.fechaExpiracion = fechaExpiracion.atDay(1);
        this.verificada = false;
    }

    /** "Validar formato" (GDC-04): solo dígitos y la cantidad que exige la franquicia. */
    public static boolean esNumeroValido(String numeroPlano, Franquicia franquicia) {
        return numeroPlano != null && franquicia != null
                && numeroPlano.matches("\\d+") && numeroPlano.length() == franquicia.getDigitos();
    }

    /** Quita espacios y guiones: "4716 3302 8812 5503" → "4716330288125503". */
    public static String limpiarNumero(String numero) {
        return numero == null ? "" : numero.replaceAll("[\\s-]", "");
    }

    public static boolean estaVencida(YearMonth fechaExpiracion, YearMonth hoy) {
        return fechaExpiracion.isBefore(hoy);
    }

    /** Cifra y guarda el número con la estrategia que elija el selector. */
    public void registrarNumero(String numeroPlano, SelectorCifrador selector) {
        CifradorTarjeta cifrador = selector.elegir(numeroPlano);
        this.numeroCifrado = cifrador.cifrar(numeroPlano);
        this.algoritmoCifrado = cifrador.algoritmo();
        this.ultimosDigitos = numeroPlano.substring(numeroPlano.length() - 4);
    }

    /** Número original; solo lo usa el cobro. */
    public String numeroPlano(SelectorCifrador selector) {
        return selector.porAlgoritmo(algoritmoCifrado).descifrar(numeroCifrado);
    }

    /** "Registrar resultado exitoso de credenciales" (GDC-04). */
    public void marcarVerificada() {
        this.verificada = true;
    }

    @Override
    public String enmascarar() {
        return "•••• " + ultimosDigitos;
    }

    public Franquicia getFranquicia() {
        return franquicia;
    }

    public String getUltimosDigitos() {
        return ultimosDigitos;
    }

    public AlgoritmoCifrado getAlgoritmoCifrado() {
        return algoritmoCifrado;
    }

    public YearMonth getFechaExpiracion() {
        return YearMonth.from(fechaExpiracion);
    }

    public boolean isVerificada() {
        return verificada;
    }
}
