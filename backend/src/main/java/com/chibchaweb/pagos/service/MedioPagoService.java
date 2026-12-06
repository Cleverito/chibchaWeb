package com.chibchaweb.pagos.service;

import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.chibchaweb.comun.excepcion.ErrorNegocio;
import com.chibchaweb.pagos.domain.DatosTarjeta;
import com.chibchaweb.pagos.domain.MedioPago;
import com.chibchaweb.pagos.domain.ProcesadorPago;
import com.chibchaweb.pagos.domain.ResultadoAutorizacion;
import com.chibchaweb.pagos.domain.SelectorCifrador;
import com.chibchaweb.pagos.domain.TarjetaCredito;
import com.chibchaweb.pagos.dto.MedioPagoResponse;
import com.chibchaweb.pagos.dto.TarjetaRequest;
import com.chibchaweb.pagos.repository.MedioPagoRepository;

/** Medios de pago de clientes y distribuidores. registrarTarjeta ejecuta GDC-04. */
@Service
public class MedioPagoService {

    private static final DateTimeFormatter MM_AA = DateTimeFormatter.ofPattern("MM/yy");

    private final MedioPagoRepository medioPagoRepository;
    private final ProcesadorPago procesadorPago;
    private final SelectorCifrador selectorCifrador = new SelectorCifrador();

    public MedioPagoService(MedioPagoRepository medioPagoRepository, ProcesadorPago procesadorPago) {
        this.medioPagoRepository = medioPagoRepository;
        this.procesadorPago = procesadorPago;
    }

    /**
     * GDC-04: valida el formato, pide la verificación a la entidad financiera
     * y, si la aprueba, cifra y guarda la tarjeta. La tarjeta nueva reemplaza
     * a la anterior (que queda inactiva). Si algo falla no se guarda nada.
     */
    @Transactional
    public Long registrarTarjeta(Long idPerfil, TarjetaRequest solicitud) {
        String numero = TarjetaCredito.limpiarNumero(solicitud.numero());
        YearMonth vencimiento = YearMonth.parse(solicitud.fechaExpiracion(), MM_AA);

        Map<String, String> campos = new LinkedHashMap<>();
        if (!TarjetaCredito.esNumeroValido(numero, solicitud.franquicia())) {
            campos.put("Número de tarjeta", solicitud.franquicia().getDigitos() + " dígitos");
        }
        if (TarjetaCredito.estaVencida(vencimiento, YearMonth.now())) {
            campos.put("Fecha de vencimiento", "Tarjeta vencida");
        }
        if (!campos.isEmpty()) {
            throw new ErrorNegocio("FORMATO_INVALIDO", "Revisa los datos de la tarjeta.", Map.of("campos", campos));
        }

        ResultadoAutorizacion resultado = procesadorPago.verificarTarjeta(
                new DatosTarjeta(solicitud.titular(), numero, solicitud.franquicia(), vencimiento,
                        solicitud.cvv()));
        if (!resultado.aprobada()) {
            throw new ErrorNegocio("TARJETA_RECHAZADA", resultado.motivo(),
                    Map.of("ultimosDigitos", numero.substring(numero.length() - 4)));
        }

        medioPagoRepository.findByIdPerfilAndActivoTrue(idPerfil).forEach(MedioPago::desactivar);
        TarjetaCredito tarjeta = new TarjetaCredito(idPerfil, solicitud.titular(), solicitud.franquicia(), vencimiento);
        tarjeta.registrarNumero(numero, selectorCifrador);
        tarjeta.marcarVerificada();
        return medioPagoRepository.save(tarjeta).getIdMedioPago();
    }

    @Transactional
    public void desactivarMedioPago(Long idMedioPago) {
        medioPagoRepository.findById(idMedioPago).ifPresent(MedioPago::desactivar);
    }

    @Transactional(readOnly = true)
    public List<MedioPagoResponse> listarMediosPago(Long idPerfil) {
        return medioPagoRepository.findByIdPerfilOrderByIdMedioPagoDesc(idPerfil).stream()
                .map(MedioPagoService::aRespuesta)
                .toList();
    }

    /** La tarjeta activa del perfil, si tiene. */
    @Transactional(readOnly = true)
    public Optional<MedioPagoResponse> medioPagoActivo(Long idPerfil) {
        return medioPagoRepository.findByIdPerfilAndActivoTrue(idPerfil).stream()
                .findFirst()
                .map(MedioPagoService::aRespuesta);
    }

    /**
     * La tarjeta activa del perfil con su número descifrado, para cobrar.
     * El número plano nunca sale del backend.
     */
    @Transactional(readOnly = true)
    public TarjetaCobro tarjetaParaCobro(Long idPerfil) {
        TarjetaCredito tarjeta = medioPagoRepository.findByIdPerfilAndActivoTrue(idPerfil).stream()
                .filter(TarjetaCredito.class::isInstance)
                .map(TarjetaCredito.class::cast)
                .findFirst()
                .orElseThrow(() -> new ErrorNegocio("SIN_TARJETA",
                        "No tienes una tarjeta de crédito asociada. Regístrala en tu perfil."));
        DatosTarjeta datos = new DatosTarjeta(tarjeta.getTitular(), tarjeta.numeroPlano(selectorCifrador),
                tarjeta.getFranquicia(), tarjeta.getFechaExpiracion(), null);
        return new TarjetaCobro(tarjeta, datos);
    }

    /** Tarjeta con la que se cobra y los datos que se envían a la entidad financiera. */
    public record TarjetaCobro(TarjetaCredito tarjeta, DatosTarjeta datos) {
    }

    static MedioPagoResponse aRespuesta(MedioPago medio) {
        if (medio instanceof TarjetaCredito tarjeta) {
            return new MedioPagoResponse(medio.getIdMedioPago(), medio.getTitular(), tarjeta.getFranquicia(),
                    tarjeta.getUltimosDigitos(), tarjeta.getFechaExpiracion().format(MM_AA),
                    tarjeta.isVerificada(), medio.isActivo());
        }
        return new MedioPagoResponse(medio.getIdMedioPago(), medio.getTitular(), null, null, null, false,
                medio.isActivo());
    }
}
