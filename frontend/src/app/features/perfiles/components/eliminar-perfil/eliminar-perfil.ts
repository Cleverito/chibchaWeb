import { Component, OnInit, computed, inject, input, output, signal } from '@angular/core';

import { leerError } from '../../../../core/modelos/error-respuesta';
import { Icono } from '../../../../shared/components/icono/icono';
import { Modal } from '../../../../shared/components/modal/modal';
import { fechaHora } from '../../../../shared/util/formato';
import { NOMBRE_NIVEL } from '../../../seguridad/modelos/usuario';
import {
  NOMBRE_CATEGORIA,
  NOMBRE_PERIODICIDAD,
  NOMBRE_PLAN,
  NOMBRE_TIPO,
  OrigenBaja,
  PerfilDetalle,
  PerfilInhabilitado,
  documento,
} from '../../modelos/perfil';
import { PerfilApiService } from '../../services/perfil-api.service';
import { Opciones } from '../comun/opciones';

/**
 * GDP-04, GDP-08 y GDP-12 "Eliminar perfil" (figuras 57, 58, 63 y 68): pide
 * confirmación, inhabilita el perfil y suspende la cuenta. La cuenta no se borra.
 */
@Component({
  selector: 'app-eliminar-perfil',
  imports: [Icono, Modal, Opciones],
  template: `
    @if (resultado(); as r) {
      <app-modal tipo="exito" [titulo]="'Perfil de ' + nombreTipo().toLowerCase() + ' eliminado'" (aceptar)="terminado.emit(true)">
        <p class="modal-mensaje">El perfil de <strong>{{ r.titular }}</strong> fue desactivado.</p>
        <div class="modal-filas">
          <div><span>Estado del perfil</span><span class="insignia insignia--tenue insignia--chica">Inactivo</span></div>
          <div><span>Cuenta de usuario</span><strong>{{ r.estadoCuenta === 'SUSPENDIDO' ? 'Suspendida' : 'Activa' }}</strong></div>
          <div><span>Sesiones cerradas</span><strong>{{ r.sesionesCerradas }}</strong></div>
          <div><span>Registro en el historial</span><strong>{{ fecha(r.fechaRegistro) }}</strong></div>
        </div>
      </app-modal>
    } @else if (error(); as mensaje) {
      <app-modal tipo="alerta" titulo="No se pudo eliminar el perfil" (aceptar)="terminado.emit(false)">
        <p class="modal-mensaje">{{ mensaje }}</p>
      </app-modal>
    } @else if (perfil(); as p) {
      <app-modal tipo="confirmar" [titulo]="'¿Eliminar el perfil de ' + p.titular + '?'" textoAceptar="Eliminar perfil"
                 (aceptar)="eliminar()" (cancelar)="terminado.emit(false)">
        <div class="modal-filas">
          @for (fila of filas(); track fila[0]) {
            <div><span>{{ fila[0] }}</span><strong>{{ fila[1] }}</strong></div>
          }
        </div>
        @if (p.tipo === 'CLIENTE') {
          <div class="origen">
            <span class="etiqueta">Origen de la baja</span>
            <app-opciones etiqueta="Origen de la baja" [opciones]="origenes" [valor]="origen()"
                          (valorChange)="origen.set($any($event))" />
            <label class="etiqueta" for="referencia">Referencia de la solicitud (medio externo)</label>
            <input id="referencia" type="text" maxlength="200" [value]="referencia()"
                   placeholder="Correo del cliente recibido el …" (input)="referencia.set($any($event.target).value)" />
          </div>
        }
        <p class="modal-aviso">
          <app-icono nombre="info" [tamano]="14" />
          <span>
            El perfil quedará <strong>{{ p.tipo === 'EMPLEADO' ? 'inactivo' : 'inhabilitado' }}</strong> y la cuenta
            de usuario se <strong>suspenderá automáticamente</strong>{{ p.tipo === 'EMPLEADO' ? ', cerrando sus sesiones abiertas' : '' }}.
            La cuenta de usuario no se elimina.
          </span>
        </p>
      </app-modal>
    }
  `,
  styles: `
    .origen { display: flex; flex-direction: column; gap: 10px; margin-top: 18px; text-align: left; }
    .origen .etiqueta { font-size: 15px; font-weight: 600; }
    .origen label.etiqueta { margin-top: 6px; }
    .origen input {
      height: 46px; padding: 0 15px; border: 1px solid var(--borde-fuerte); border-radius: var(--radio-chico);
      font: inherit; font-size: 15px; outline: none;
    }
    .origen input:focus { border-color: var(--negro); }
    .modal-aviso app-icono { margin-top: 3px; }
  `,
})
export class EliminarPerfil implements OnInit {
  private readonly api = inject(PerfilApiService);

  readonly idPerfil = input.required<number>();
  /** true si el perfil quedó inhabilitado; false si se canceló o falló. */
  readonly terminado = output<boolean>();

  protected readonly perfil = signal<PerfilDetalle | null>(null);
  protected readonly resultado = signal<PerfilInhabilitado | null>(null);
  protected readonly error = signal<string | null>(null);
  protected readonly origen = signal<OrigenBaja>('SOLICITUD_CLIENTE');
  protected readonly referencia = signal('');
  protected readonly origenes = [
    { valor: 'SOLICITUD_CLIENTE', nombre: 'Solicitud del cliente' },
    { valor: 'DECISION_ADMINISTRADOR', nombre: 'Decisión del administrador' },
  ];
  protected readonly fecha = fechaHora;
  protected readonly nombreTipo = computed(() => NOMBRE_TIPO[this.perfil()?.tipo ?? 'EMPLEADO']);
  private enviando = false;

  /** Datos que identifican el perfil, según su tipo. */
  protected readonly filas = computed<[string, string][]>(() => {
    const p = this.perfil();
    if (!p) return [];
    const doc = documento(p.datos?.tipoDocumento ?? null, p.datos?.numeroDocumento ?? null);
    switch (p.tipo) {
      case 'EMPLEADO': {
        const nivel = p.empleado?.nivelSoporte ? ` · ${NOMBRE_NIVEL[p.empleado.nivelSoporte]}` : '';
        return [['Documento', doc], ['Cargo', `${p.empleado?.cargo ?? '—'}${nivel}`], ['Cuenta de usuario', p.cuenta.correo]];
      }
      case 'DISTRIBUIDOR': {
        const d = p.distribuidor!;
        return [['NIT', doc], ['Categoría', `${NOMBRE_CATEGORIA[d.categoria]} · ${d.totalDominios} dominios`],
          ['Cuenta de usuario', p.cuenta.correo]];
      }
      case 'CLIENTE': {
        const c = p.cliente!;
        const plan = c.plan && c.periodicidad
          ? `${NOMBRE_PLAN[c.plan]} · ${NOMBRE_PERIODICIDAD[c.periodicidad].toLowerCase()}` : 'Sin plan';
        return [['Documento', doc], ['Plan', plan], ['Sitio web', c.sitios[0]?.nombreDominio ?? '—']];
      }
    }
  });

  ngOnInit(): void {
    this.api.consultarPerfil(this.idPerfil()).subscribe({
      next: (perfil) => this.perfil.set(perfil),
      error: (error) => this.error.set(leerError(error).mensaje),
    });
  }

  protected eliminar(): void {
    if (this.enviando) return;
    this.enviando = true;
    const cliente = this.perfil()?.tipo === 'CLIENTE';
    this.api.inhabilitarPerfil(this.idPerfil(), cliente ? this.origen() : null, cliente ? this.referencia() : '')
      .subscribe({
        next: (respuesta) => this.resultado.set(respuesta),
        error: (error) => this.error.set(leerError(error).mensaje),
      });
  }
}
