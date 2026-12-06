import { Component, input, output } from '@angular/core';

import { ErrorRespuesta, leerError } from '../../../../core/modelos/error-respuesta';
import { Modal } from '../../../../shared/components/modal/modal';
import { Errores } from '../../validacion';

export interface FilaResultado {
  etiqueta: string;
  valor: string;
  /** Muestra el valor como insignia negra ("Activo"). */
  insignia?: boolean;
}

/** Lo que muestra la ventana después de enviar un formulario de perfil. */
export type ResultadoPerfil =
  | { tipo: 'formato'; campos: Errores }
  | { tipo: 'guardado'; titulo: string; antes: string; titular: string; despues: string; filas: FilaResultado[] }
  | { tipo: 'sin-conexion'; titular: string }
  | { tipo: 'tarjeta'; mensaje: string; ultimosDigitos: string; intentosRestantes: number | null }
  | { tipo: 'bloqueada' }
  | { tipo: 'documento'; documento: string }
  | { tipo: 'error'; titulo: string; mensaje: string };

/** Convierte la respuesta de error del backend en el resultado que corresponde. */
export function resultadoDeError(error: unknown, titular: string): ResultadoPerfil {
  const respuesta: ErrorRespuesta = leerError(error);
  switch (respuesta.codigo) {
    case 'FORMATO_INVALIDO':
      return { tipo: 'formato', campos: (respuesta.datos['campos'] as Errores) ?? {} };
    case 'TARJETA_RECHAZADA':
      return {
        tipo: 'tarjeta',
        mensaje: respuesta.mensaje,
        ultimosDigitos: String(respuesta.datos['ultimosDigitos'] ?? ''),
        intentosRestantes: typeof respuesta.datos['intentosRestantes'] === 'number'
          ? (respuesta.datos['intentosRestantes'] as number) : null,
      };
    case 'CUENTA_BLOQUEADA':
      return { tipo: 'bloqueada' };
    case 'DOCUMENTO_EN_USO':
      return { tipo: 'documento', documento: String(respuesta.datos['documento'] ?? '') };
    case 'DOMINIO_EN_USO':
      return { tipo: 'error', titulo: 'El dominio ya está registrado', mensaje: respuesta.mensaje };
  }
  if (respuesta.codigo === 'SIN_CONEXION' || respuesta.estado >= 500) {
    return { tipo: 'sin-conexion', titular };
  }
  return { tipo: 'error', titulo: 'No fue posible guardar el perfil', mensaje: respuesta.mensaje };
}

/** Ventanas de resultado de GDP-01, 02, 05, 06, 09 y 10 (figuras 53, 54, 61 y 66). */
@Component({
  selector: 'app-resultado-perfil',
  imports: [Modal],
  template: `
    @switch (resultado().tipo) {
      @case ('formato') {
        <app-modal tipo="alerta" titulo="Hay datos con formato incorrecto" (aceptar)="cerrar.emit()">
          <p class="modal-mensaje">Revisa los campos marcados antes de enviar el formulario:</p>
          <div class="modal-filas">
            @for (campo of camposFormato(); track campo[0]) {
              <div><span>{{ campo[0] }}</span><strong>{{ campo[1] }}</strong></div>
            }
          </div>
        </app-modal>
      }
      @case ('guardado') {
        @let g = $any(resultado());
        <app-modal tipo="exito" [titulo]="g.titulo" (aceptar)="cerrar.emit()">
          <p class="modal-mensaje">{{ g.antes }} <strong>{{ g.titular }}</strong>{{ g.despues }}</p>
          @if (g.filas.length > 0) {
            <div class="modal-filas">
              @for (fila of g.filas; track fila.etiqueta) {
                <div>
                  <span>{{ fila.etiqueta }}</span>
                  @if (fila.insignia) {
                    <span class="insignia insignia--chica">{{ fila.valor }}</span>
                  } @else {
                    <strong>{{ fila.valor }}</strong>
                  }
                </div>
              }
            </div>
          }
        </app-modal>
      }
      @case ('sin-conexion') {
        <app-modal tipo="alerta" icono="equis" titulo="No fue posible guardar los cambios" (aceptar)="cerrar.emit()">
          <p class="modal-mensaje">
            Se perdió la conexión con la base de datos. El perfil de <strong>{{ $any(resultado()).titular }}</strong>
            no se modificó.
          </p>
          <p class="modal-nota">Inténtalo de nuevo en unos minutos.</p>
        </app-modal>
      }
      @case ('tarjeta') {
        @let t = $any(resultado());
        @if (cliente()) {
          <app-modal tipo="alerta" titulo="No pudimos validar tu tarjeta" (aceptar)="cerrar.emit()">
            <p class="modal-mensaje">
              La entidad financiera no aprobó los datos de la tarjeta terminada en <strong>{{ t.ultimosDigitos }}</strong>.
              Revisa el número, la fecha de vencimiento y el código de seguridad.
            </p>
            <p class="modal-nota">
              Tu perfil todavía no se ha guardado.
              @if (t.intentosRestantes !== null) {
                Te quedan <strong>{{ t.intentosRestantes }} {{ t.intentosRestantes === 1 ? 'intento' : 'intentos' }}</strong>.
              }
            </p>
          </app-modal>
        } @else {
          <app-modal tipo="alerta" titulo="No pudimos validar la tarjeta" (aceptar)="cerrar.emit()">
            <p class="modal-mensaje">{{ t.mensaje }} Revisa el número, la fecha de vencimiento o usa otra tarjeta.</p>
            <p class="modal-nota">El perfil no se guardó.</p>
          </app-modal>
        }
      }
      @case ('bloqueada') {
        <app-modal tipo="alerta" icono="candado" titulo="Cuenta suspendida temporalmente" (aceptar)="cerrar.emit()">
          <p class="modal-mensaje">
            Superaste el máximo de <strong>5 intentos fallidos</strong>. Podrás intentarlo de nuevo en 5 minutos.
          </p>
          <p class="modal-nota">Tu perfil todavía no se ha guardado.</p>
        </app-modal>
      }
      @case ('documento') {
        <app-modal tipo="alerta" titulo="El perfil ya existe" (aceptar)="cerrar.emit()">
          <p class="modal-mensaje">
            Ya hay un perfil registrado con el documento <strong>{{ $any(resultado()).documento }}</strong>.
            Revisa el número de documento.
          </p>
        </app-modal>
      }
      @case ('error') {
        <app-modal tipo="alerta" [titulo]="$any(resultado()).titulo" (aceptar)="cerrar.emit()">
          <p class="modal-mensaje">{{ $any(resultado()).mensaje }}</p>
        </app-modal>
      }
    }
  `,
})
export class ResultadoPerfilModal {
  readonly resultado = input.required<ResultadoPerfil>();
  /** Textos para el cliente sobre su propio perfil ("tu tarjeta"). */
  readonly cliente = input(false);
  readonly cerrar = output<void>();

  protected camposFormato(): [string, string][] {
    const r = this.resultado();
    return r.tipo === 'formato' ? Object.entries(r.campos) : [];
  }
}
