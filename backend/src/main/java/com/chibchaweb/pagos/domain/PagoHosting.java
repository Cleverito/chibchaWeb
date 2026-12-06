package com.chibchaweb.pagos.domain;

import java.util.Objects;

import com.chibchaweb.perfiles.domain.PerfilCliente;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

/** Pago del plan de hosting de un cliente (PAG-02). */
@Entity
@DiscriminatorValue("HOSTING")
public class PagoHosting extends Pago {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_perfil_cliente")
    private PerfilCliente cliente;

    /** Para JPA. */
    protected PagoHosting() {
    }

    public PagoHosting(PerfilCliente cliente, TarjetaCredito tarjeta) {
        super(tarjeta, cliente.calcularMontoAPagar());
        this.cliente = Objects.requireNonNull(cliente);
    }

    /** El vencimiento del cliente avanza un periodo. */
    @Override
    protected void aplicarEfectos() {
        cliente.registrarPago();
    }

    public PerfilCliente getCliente() {
        return cliente;
    }
}
