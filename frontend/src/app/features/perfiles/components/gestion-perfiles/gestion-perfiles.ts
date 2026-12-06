import { Component, computed, effect, inject, input, signal, untracked } from '@angular/core';
import { Router, RouterLink } from '@angular/router';

import { leerError } from '../../../../core/modelos/error-respuesta';
import { Icono } from '../../../../shared/components/icono/icono';
import { NOMBRE_NIVEL } from '../../../seguridad/modelos/usuario';
import {
  NOMBRE_CATEGORIA,
  NOMBRE_ESTADO,
  NOMBRE_PERIODICIDAD,
  NOMBRE_PLAN,
  NOMBRE_TIPO_PLURAL,
  PerfilResumen,
  TipoPerfil,
  documento,
} from '../../modelos/perfil';
import { PerfilApiService } from '../../services/perfil-api.service';
import { EliminarPerfil } from '../eliminar-perfil/eliminar-perfil';

const TIPOS: TipoPerfil[] = ['EMPLEADO', 'DISTRIBUIDOR', 'CLIENTE'];

/** GDP-00 Desplegar interfaz de gestión de perfiles: pestañas por tipo, búsqueda y tabla (figura 51). */
@Component({
  selector: 'app-gestion-perfiles',
  imports: [EliminarPerfil, Icono, RouterLink],
  templateUrl: './gestion-perfiles.html',
  styleUrl: './gestion-perfiles.css',
})
export class GestionPerfiles {
  private readonly api = inject(PerfilApiService);
  private readonly router = inject(Router);

  /** Pestaña elegida (?tipo=DISTRIBUIDOR). */
  readonly tipo = input<string | undefined>();

  protected readonly tipos = TIPOS;
  protected readonly plural = NOMBRE_TIPO_PLURAL;
  protected readonly estado = NOMBRE_ESTADO;
  protected readonly nivel = NOMBRE_NIVEL;
  protected readonly categoria = NOMBRE_CATEGORIA;
  protected readonly plan = NOMBRE_PLAN;
  protected readonly periodicidad = NOMBRE_PERIODICIDAD;
  protected readonly documento = documento;

  protected readonly tipoSeleccionado = computed<TipoPerfil>(() =>
    TIPOS.includes(this.tipo() as TipoPerfil) ? (this.tipo() as TipoPerfil) : 'EMPLEADO');
  protected readonly texto = signal('');
  protected readonly perfiles = signal<PerfilResumen[] | null>(null);
  protected readonly error = signal<string | null>(null);
  protected readonly porEliminar = signal<number | null>(null);

  protected readonly pendientes = computed(
    () => (this.perfiles() ?? []).filter((p) => p.estado === 'PENDIENTE_COMPLETAR').length);

  protected readonly placeholder = computed(() => ({
    EMPLEADO: 'Buscar por nombre, documento o cargo',
    DISTRIBUIDOR: 'Buscar por razón social o NIT',
    CLIENTE: 'Buscar por nombre, documento o correo',
  })[this.tipoSeleccionado()]);

  protected readonly nombreSingular = computed(() => ({
    EMPLEADO: 'empleado', DISTRIBUIDOR: 'distribuidor', CLIENTE: 'cliente',
  })[this.tipoSeleccionado()]);

  constructor() {
    // Cada vez que cambia la pestaña se limpia la búsqueda y se vuelve a cargar.
    effect(() => {
      this.tipoSeleccionado();
      untracked(() => {
        this.texto.set('');
        this.buscar();
      });
    });
  }

  protected seleccionarTipo(tipo: TipoPerfil): void {
    this.router.navigate([], { queryParams: { tipo } });
  }

  protected leer(evento: Event): string {
    return (evento.target as HTMLInputElement).value;
  }

  protected buscar(evento?: Event): void {
    evento?.preventDefault();
    this.api.listarPerfiles(this.tipoSeleccionado(), this.texto()).subscribe({
      next: (perfiles) => {
        this.error.set(null);
        this.perfiles.set(perfiles);
      },
      error: (error) => this.error.set(leerError(error).mensaje),
    });
  }

  protected finEliminar(eliminado: boolean): void {
    this.porEliminar.set(null);
    if (eliminado) this.buscar();
  }
}
