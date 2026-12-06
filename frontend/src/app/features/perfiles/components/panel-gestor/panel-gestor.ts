import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';

import { leerError } from '../../../../core/modelos/error-respuesta';
import { SesionService } from '../../../../core/services/sesion.service';
import { Icono } from '../../../../shared/components/icono/icono';
import { fechaCorta, numero } from '../../../../shared/util/formato';
import { NOMBRE_TIPO, ResumenPerfiles } from '../../modelos/perfil';
import { PerfilApiService } from '../../services/perfil-api.service';

/** Panel principal del gestor de perfiles (figura 50). */
@Component({
  selector: 'app-panel-gestor',
  imports: [Icono, RouterLink],
  templateUrl: './panel-gestor.html',
})
export class PanelGestor implements OnInit {
  private readonly api = inject(PerfilApiService);
  private readonly sesion = inject(SesionService);

  protected readonly nombre = computed(() => this.sesion.actual()?.nombreMostrado.split(' ')[0] ?? '');
  protected readonly resumen = signal<ResumenPerfiles | null>(null);
  protected readonly error = signal<string | null>(null);
  protected readonly numero = numero;
  protected readonly fecha = fechaCorta;
  protected readonly tipo = NOMBRE_TIPO;

  ngOnInit(): void {
    this.api.resumen().subscribe({
      next: (resumen) => this.resumen.set(resumen),
      error: (error) => this.error.set(leerError(error).mensaje),
    });
  }

  protected plural(n: number, uno: string, varios: string): string {
    return `${numero(n)} ${n === 1 ? uno : varios}`;
  }
}
