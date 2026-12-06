import { Component, OnInit, inject, input, signal } from '@angular/core';
import { Router, RouterLink } from '@angular/router';

import { leerError } from '../../../../core/modelos/error-respuesta';
import { Icono } from '../../../../shared/components/icono/icono';
import { fechaCorta, fechaLarga } from '../../../../shared/util/formato';
import { NOMBRE_NIVEL } from '../../../seguridad/modelos/usuario';
import {
  NOMBRE_CATEGORIA,
  NOMBRE_ESTADO,
  NOMBRE_PERIODICIDAD,
  NOMBRE_PLAN,
  NOMBRE_PLATAFORMA,
  NOMBRE_TIPO,
  NOMBRE_TIPO_PLURAL,
  PerfilDetalle,
  direccionCompleta,
  documento,
} from '../../modelos/perfil';
import { PerfilApiService } from '../../services/perfil-api.service';
import { EliminarPerfil } from '../eliminar-perfil/eliminar-perfil';

/** GDP-03, GDP-07 y GDP-11: detalle de un perfil con opción de modificar o eliminar (figuras 56, 62 y 67). */
@Component({
  selector: 'app-consultar-perfil',
  imports: [EliminarPerfil, Icono, RouterLink],
  templateUrl: './consultar-perfil.html',
  styleUrl: './consultar-perfil.css',
})
export class ConsultarPerfil implements OnInit {
  private readonly api = inject(PerfilApiService);
  private readonly router = inject(Router);

  readonly id = input.required<string>();

  protected readonly perfil = signal<PerfilDetalle | null>(null);
  protected readonly error = signal<string | null>(null);
  protected readonly eliminando = signal(false);

  protected readonly tipo = NOMBRE_TIPO;
  protected readonly plural = NOMBRE_TIPO_PLURAL;
  protected readonly estado = NOMBRE_ESTADO;
  protected readonly nivel = NOMBRE_NIVEL;
  protected readonly categoria = NOMBRE_CATEGORIA;
  protected readonly plan = NOMBRE_PLAN;
  protected readonly periodicidad = NOMBRE_PERIODICIDAD;
  protected readonly plataforma = NOMBRE_PLATAFORMA;
  protected readonly documento = documento;
  protected readonly direccion = direccionCompleta;
  protected readonly fechaCorta = fechaCorta;
  protected readonly fechaLarga = fechaLarga;

  ngOnInit(): void {
    this.cargar();
  }

  private cargar(): void {
    this.api.consultarPerfil(Number(this.id())).subscribe({
      next: (perfil) => this.perfil.set(perfil),
      error: (error) => this.error.set(leerError(error).mensaje),
    });
  }

  protected finEliminar(eliminado: boolean): void {
    this.eliminando.set(false);
    if (eliminado) {
      this.router.navigate(['/gestor/perfiles'], { queryParams: { tipo: this.perfil()?.tipo } });
    }
  }
}
