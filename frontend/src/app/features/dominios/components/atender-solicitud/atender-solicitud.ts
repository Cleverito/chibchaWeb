import { Component, OnInit, computed, inject, input, signal } from '@angular/core';
import { Router, RouterLink } from '@angular/router';
import { forkJoin, timer } from 'rxjs';
import { map } from 'rxjs/operators';

import { leerError } from '../../../../core/modelos/error-respuesta';
import { Icono } from '../../../../shared/components/icono/icono';
import { Modal } from '../../../../shared/components/modal/modal';
import { fechaLarga } from '../../../../shared/util/formato';
import { NOMBRE_TRAMITE, OpcionDominio, SolicitudDetalle } from '../../modelos/solicitud';
import { SolicitudDominioApiService } from '../../services/solicitud-dominio-api.service';
import { OpcionDominioFila } from '../comun/opcion-dominio';

const CANTIDAD = ['', 'una', 'dos', 'tres'];

/** Lista "1", "1 y 2", "1, 2 y 3". */
function enumerar(numeros: number[]): string {
  return numeros.length <= 1 ? numeros.join('') : `${numeros.slice(0, -1).join(', ')} y ${numeros.at(-1)}`;
}

/**
 * DOM-05 Atender solicitud (figuras 42 a 46). En un registro el empleado
 * verifica las opciones en orden de prioridad; en una transferencia indica
 * si el dominio es transferible. Al aceptar, el backend genera el XML
 * (DOM-07) y lo envía al registrador (DOM-06); al rechazar pide el motivo.
 */
@Component({
  selector: 'app-atender-solicitud',
  imports: [Icono, Modal, OpcionDominioFila, RouterLink],
  templateUrl: './atender-solicitud.html',
})
export class AtenderSolicitud implements OnInit {
  private readonly api = inject(SolicitudDominioApiService);
  private readonly router = inject(Router);

  readonly id = input.required<string>();

  protected readonly solicitud = signal<SolicitudDetalle | null>(null);
  protected readonly error = signal<string | null>(null);
  protected readonly verificando = signal(false);
  /** Transferencia: respuesta a "¿El dominio es transferible?". */
  protected readonly transferible = signal<boolean | null>(null);

  protected readonly rechazando = signal(false);
  protected readonly motivo = signal('');
  protected readonly errorMotivo = signal<string | null>(null);
  protected readonly enviando = signal(false);
  protected readonly rechazada = signal<SolicitudDetalle | null>(null);
  protected readonly enviada = signal<SolicitudDetalle | null>(null);
  protected readonly falloEnvio = signal<string | null>(null);

  protected readonly tramite = NOMBRE_TRAMITE;
  protected readonly fechaLarga = fechaLarga;

  /** Siguiente opción por verificar, o null si ya hay una seleccionada o se agotaron. */
  protected readonly siguiente = computed<OpcionDominio | null>(() => {
    const opciones = this.solicitud()?.opciones ?? [];
    if (opciones.some((o) => o.seleccionada)) return null;
    return opciones.find((o) => o.estadoVerificacion === 'PENDIENTE') ?? null;
  });

  protected readonly seleccionada = computed(() => this.solicitud()?.opciones?.find((o) => o.seleccionada) ?? null);

  protected readonly agotadas = computed(() => {
    const s = this.solicitud();
    return s?.tipo === 'REGISTRO' && !this.seleccionada() && !this.siguiente();
  });

  protected readonly puedeAceptar = computed(() => {
    const s = this.solicitud();
    if (!s) return false;
    return s.tipo === 'REGISTRO' ? this.seleccionada() !== null : this.transferible() === true;
  });

  ngOnInit(): void {
    this.cargarDetalle(Number(this.id()));
  }

  private cargarDetalle(idSolicitud: number): void {
    this.api.consultarSolicitud(idSolicitud).subscribe({
      next: (s) => {
        if (s.estado !== 'PENDIENTE') {
          this.router.navigate(['/empleado/dominios', s.idSolicitud], { replaceUrl: true });
          return;
        }
        this.solicitud.set(s);
      },
      error: (e) => this.error.set(leerError(e).mensaje),
    });
  }

  protected verificarOpcion(opcion: OpcionDominio, disponible: boolean): void {
    const s = this.solicitud();
    if (!s || this.verificando()) return;
    this.verificando.set(true);
    this.api.verificarOpcion(s.idSolicitud, opcion.idOpcion, disponible).subscribe({
      next: (actualizada) => {
        this.verificando.set(false);
        this.solicitud.set(actualizada);
      },
      error: (e) => {
        this.verificando.set(false);
        this.falloEnvio.set(leerError(e).mensaje);
      },
    });
  }

  /** Texto bajo las opciones (figuras 42 y 44). */
  protected notaVerificacion(): { antes: string; dominio: string | null; despues: string } {
    const opciones = this.solicitud()?.opciones ?? [];
    const descartadas = opciones.filter((o) => o.estadoVerificacion === 'NO_DISPONIBLE').map((o) => o.prioridad);
    const elegida = this.seleccionada();
    const siguiente = this.siguiente();
    if (elegida) {
      const previo = descartadas.length === 0 ? ''
        : descartadas.length === 1 ? `la opción ${descartadas[0]} fue descartada y `
        : `las opciones ${enumerar(descartadas)} fueron descartadas y `;
      return {
        antes: `Verificación completada: ${previo}la opción ${elegida.prioridad}, `,
        dominio: elegida.nombreDominio,
        despues: ', quedó seleccionada. Al aceptar, el sistema generará el XML y lo enviará al registrador.',
      };
    }
    if (siguiente) {
      return {
        antes: `Verifica en el registrador si la opción ${siguiente.prioridad}, `,
        dominio: siguiente.nombreDominio,
        despues: ', está disponible.',
      };
    }
    return {
      antes: 'No quedan opciones disponibles. Rechaza la solicitud e indica el motivo al cliente.',
      dominio: null,
      despues: '',
    };
  }

  protected elegirTransferible(valor: boolean): void {
    this.transferible.set(valor);
  }

  protected abrirRechazo(): void {
    const s = this.solicitud();
    if (!s) return;
    const total = s.opciones?.length ?? 0;
    let sugerido = '';
    if (this.agotadas()) {
      sugerido = total === 1 ? 'La opción solicitada no está disponible.'
        : `Ninguna de las ${CANTIDAD[total]} opciones solicitadas está disponible.`;
    } else if (s.tipo === 'TRANSFERENCIA' && this.transferible() === false) {
      sugerido = 'El dominio no es transferible: revisa con tu proveedor actual que esté desbloqueado.';
    }
    this.motivo.set(sugerido);
    this.errorMotivo.set(null);
    this.rechazando.set(true);
  }

  protected leer(evento: Event): string {
    return (evento.target as HTMLTextAreaElement).value;
  }

  protected rechazarSolicitud(): void {
    const s = this.solicitud();
    if (!s) return;
    const motivo = this.motivo().trim();
    if (!motivo) {
      this.errorMotivo.set('Escribe el motivo del rechazo.');
      return;
    }
    if (motivo.length > 300) {
      this.errorMotivo.set('Máximo 300 caracteres.');
      return;
    }
    this.api.rechazarSolicitud(s.idSolicitud, motivo).subscribe({
      next: (r) => {
        this.rechazando.set(false);
        this.rechazada.set(r);
      },
      error: (e) => {
        const error = leerError(e);
        const campos = error.datos['campos'] as Record<string, string> | undefined;
        if (campos?.['Motivo del rechazo']) this.errorMotivo.set(campos['Motivo del rechazo']);
        else {
          this.rechazando.set(false);
          this.falloEnvio.set(error.mensaje);
        }
      },
    });
  }

  /** El modal "Enviando al registrador" se ve al menos un momento, aunque el registrador responda al instante. */
  protected aceptarSolicitud(): void {
    const s = this.solicitud();
    if (!s || !this.puedeAceptar() || this.enviando()) return;
    this.enviando.set(true);
    forkJoin([this.api.enviarSolicitud(s.idSolicitud), timer(900)]).pipe(map(([r]) => r)).subscribe({
      next: (r) => {
        this.enviando.set(false);
        this.enviada.set(r);
      },
      error: (e) => {
        this.enviando.set(false);
        this.falloEnvio.set(leerError(e).mensaje);
      },
    });
  }

  protected irALista(): void {
    this.router.navigateByUrl('/empleado/dominios');
  }
}
