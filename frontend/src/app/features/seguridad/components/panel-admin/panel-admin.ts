import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';

import { leerError } from '../../../../core/modelos/error-respuesta';
import { SesionService } from '../../../../core/services/sesion.service';
import { Icono } from '../../../../shared/components/icono/icono';
import { numero } from '../../../../shared/util/formato';
import { ResumenUsuarios, Usuario } from '../../modelos/usuario';
import { UsuarioApiService } from '../../services/usuario-api.service';
import { EliminarUsuario } from '../eliminar-usuario/eliminar-usuario';
import { TablaUsuarios } from '../tabla-usuarios/tabla-usuarios';

/** Panel principal del administrador del sistema: resumen de cuentas y accesos rápidos. */
@Component({
  selector: 'app-panel-admin',
  imports: [EliminarUsuario, Icono, RouterLink, TablaUsuarios],
  templateUrl: './panel-admin.html',
})
export class PanelAdmin implements OnInit {
  private readonly api = inject(UsuarioApiService);

  private readonly sesion = inject(SesionService);

  protected readonly nombre = computed(() => this.sesion.actual()?.nombreMostrado.split(' ')[0] ?? '');
  protected readonly resumen = signal<ResumenUsuarios | null>(null);
  protected readonly error = signal<string | null>(null);
  protected readonly porEliminar = signal<Usuario | null>(null);
  protected readonly numero = numero;

  ngOnInit(): void {
    this.cargar();
  }

  protected cargar(): void {
    this.api.resumen().subscribe({
      next: (resumen) => this.resumen.set(resumen),
      error: (error) => this.error.set(leerError(error).mensaje),
    });
  }

  protected finEliminar(eliminado: boolean): void {
    this.porEliminar.set(null);
    if (eliminado) this.cargar();
  }
}
