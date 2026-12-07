package com.chibchaweb.pagos.service;

import java.util.List;
import java.util.Optional;

import com.chibchaweb.pagos.domain.DatosTarjeta;
import com.chibchaweb.pagos.domain.TarjetaCredito;
import com.chibchaweb.pagos.dto.MedioPagoResponse;
import com.chibchaweb.pagos.dto.TarjetaRequest;

/** Medios de pago de clientes y distribuidores. registrarTarjeta ejecuta GDC-04. */
public interface MedioPagoService {

    /**
     * GDC-04: valida el formato, pide la verificación a la entidad financiera
     * y, si la aprueba, cifra y guarda la tarjeta. La tarjeta nueva reemplaza
     * a la anterior (que queda inactiva). Si algo falla no se guarda nada.
     */
    Long registrarTarjeta(Long idPerfil, TarjetaRequest solicitud);

    void desactivarMedioPago(Long idMedioPago);

    List<MedioPagoResponse> listarMediosPago(Long idPerfil);

    /** La tarjeta activa del perfil, si tiene. */
    Optional<MedioPagoResponse> medioPagoActivo(Long idPerfil);

    /**
     * La tarjeta activa del perfil con su número descifrado, para cobrar.
     * El número plano nunca sale del backend.
     */
    TarjetaCobro tarjetaParaCobro(Long idPerfil);

    /** Tarjeta con la que se cobra y los datos que se envían a la entidad financiera. */
    record TarjetaCobro(TarjetaCredito tarjeta, DatosTarjeta datos) {
    }
}
