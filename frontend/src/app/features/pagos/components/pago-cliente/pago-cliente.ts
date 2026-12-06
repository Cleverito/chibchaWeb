import { Component, OnInit, inject, input, signal } from '@angular/core';
import { Router, RouterLink } from '@angular/router';

import { ErrorRespuesta, leerError } from '../../../../core/modelos/error-respuesta';
import { Icono } from '../../../../shared/components/icono/icono';
import { Modal } from '../../../../shared/components/modal/modal';
import { fechaCorta, fechaHoraLarga, fechaLarga, numero } from '../../../../shared/util/formato';
import { NOMBRE_PERIODICIDAD, NOMBRE_PLAN } from '../../../perfiles/modelos/perfil';
import { Monto, ResultadoPago, SIGLA_FRANQUICIA } from '../../modelos/pago';
import { PagoApiService } from '../../services/pago-api.service';

/**
 * PAG-01 Consultar monto a pagar y PAG-02 Realizar pago del cliente
 * (figuras 17 a 21). En modo "resumen" muestra el monto de una vez; en modo
 * "confirmar" pide la confirmación, desactiva el botón mientras la entidad
 * financiera responde (para no cobrar dos veces) y muestra el resultado.
 */
@Component({
  selector: 'app-pago-cliente',
  imports: [Icono, Modal, RouterLink],
  templateUrl: './pago-cliente.html',
})
export class PagoCliente implements OnInit {
  private readonly api = inject(PagoApiService);
  private readonly router = inject(Router);

  readonly modo = input<'resumen' | 'confirmar'>('resumen');

  protected readonly monto = signal<Monto | null>(null);
  protected readonly error = signal<ErrorRespuesta | null>(null);
  protected readonly procesando = signal(false);
  protected readonly resultado = signal<ResultadoPago | null>(null);
  protected readonly falloEnvio = signal<string | null>(null);

  protected readonly numero = numero;
  protected readonly fechaCorta = fechaCorta;
  protected readonly fechaLarga = fechaLarga;
  protected readonly fechaHora = fechaHoraLarga;
  protected readonly plan = NOMBRE_PLAN;
  protected readonly periodicidad = NOMBRE_PERIODICIDAD;
  protected readonly sigla = SIGLA_FRANQUICIA;

  ngOnInit(): void {
    this.desplegarInterfaz();
  }

  /** Muestra el monto apenas se abre la pantalla, como pide el diagrama de PAG-01. */
  private desplegarInterfaz(): void {
    this.api.consultarMontoHosting().subscribe({
      next: (monto) => {
        if (this.modo() === 'confirmar' && !monto.puedePagar) {
          this.router.navigateByUrl('/cliente/pagos');
          return;
        }
        this.monto.set(monto);
      },
      error: (error) => this.error.set(leerError(error)),
    });
  }

  protected pagarAhora(): void {
    this.router.navigateByUrl('/cliente/pagos/confirmar');
  }

  protected confirmarPago(): void {
    if (this.procesando()) return;
    this.procesando.set(true);
    this.api.pagarHosting().subscribe({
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

  protected periodo(m: Monto): string {
    return `${fechaCorta(m.periodoInicio)} – ${fechaCorta(m.periodoFin)}`;
  }

  protected irA(ruta: string): void {
    this.router.navigateByUrl(ruta);
  }
}
