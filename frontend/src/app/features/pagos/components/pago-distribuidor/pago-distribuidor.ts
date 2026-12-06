import { Component, OnInit, inject, signal } from '@angular/core';

import { ErrorRespuesta, leerError } from '../../../../core/modelos/error-respuesta';
import { Icono } from '../../../../shared/components/icono/icono';
import { Modal } from '../../../../shared/components/modal/modal';
import { fechaCorta, numero } from '../../../../shared/util/formato';
import { NOMBRE_FRANQUICIA } from '../../../perfiles/modelos/perfil';
import { Monto, ResultadoPago, SIGLA_FRANQUICIA } from '../../modelos/pago';
import { PagoApiService } from '../../services/pago-api.service';

/**
 * PAG-03 Consultar monto a pagar y PAG-04 Realizar pago del distribuidor
 * (figuras 27 a 31): dominios pendientes por facturar × tarifa vigente,
 * cobrados a la tarjeta asociada (decisión 16).
 */
@Component({
  selector: 'app-pago-distribuidor',
  imports: [Icono, Modal],
  templateUrl: './pago-distribuidor.html',
})
export class PagoDistribuidor implements OnInit {
  private readonly api = inject(PagoApiService);

  protected readonly monto = signal<Monto | null>(null);
  protected readonly error = signal<ErrorRespuesta | null>(null);
  protected readonly confirmando = signal(false);
  protected readonly procesando = signal(false);
  protected readonly resultado = signal<ResultadoPago | null>(null);
  protected readonly falloEnvio = signal<string | null>(null);

  protected readonly numero = numero;
  protected readonly fechaCorta = fechaCorta;
  protected readonly sigla = SIGLA_FRANQUICIA;
  protected readonly franquicia = NOMBRE_FRANQUICIA;

  ngOnInit(): void {
    this.desplegarInterfaz();
  }

  private desplegarInterfaz(): void {
    this.api.consultarMontoDominios().subscribe({
      next: (monto) => this.monto.set(monto),
      error: (error) => this.error.set(leerError(error)),
    });
  }

  protected confirmarPago(): void {
    if (this.procesando()) return;
    this.confirmando.set(false);
    this.procesando.set(true);
    this.api.pagarDominios().subscribe({
      next: (resultado) => {
        this.procesando.set(false);
        this.resultado.set(resultado);
      },
      error: (error) => {
        this.procesando.set(false);
        this.falloEnvio.set(leerError(error).mensaje);
      },
    });
  }

  protected cerrarResultado(): void {
    this.resultado.set(null);
    this.desplegarInterfaz();
  }
}
