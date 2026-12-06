import { Component, OnInit, computed, inject, input, signal } from '@angular/core';
import { RouterLink } from '@angular/router';

import { leerError } from '../../../../core/modelos/error-respuesta';
import { Icono } from '../../../../shared/components/icono/icono';
import { NOMBRE_TIPO, NOMBRE_TIPO_PLURAL, PerfilDetalle } from '../../modelos/perfil';
import { PerfilApiService } from '../../services/perfil-api.service';
import { ModoFormulario } from '../comun/formulario-perfil';
import { FormCliente } from '../form-cliente/form-cliente';
import { FormDistribuidor } from '../form-distribuidor/form-distribuidor';
import { FormEmpleado } from '../form-empleado/form-empleado';

/**
 * Pantallas "Crear perfil de …" y "Modificar perfil de …": carga el perfil y
 * muestra el formulario de su tipo (empleado, distribuidor o cliente).
 */
@Component({
  selector: 'app-editar-perfil',
  imports: [FormCliente, FormDistribuidor, FormEmpleado, Icono, RouterLink],
  template: `
    <div class="contenido contenido--angosto">
      @if (perfil(); as p) {
        <a class="volver" routerLink="/gestor/perfiles" [queryParams]="{ tipo: p.tipo }">
          <app-icono nombre="atras" [tamano]="16" /> Gestión de perfiles de negocio · {{ plural[p.tipo] }}
        </a>
        <header class="encabezado-pagina">
          <div>
            <h1 class="titulo-pagina">{{ modo() === 'completar' ? 'Crear' : 'Modificar' }} perfil de {{ tipo().toLowerCase() }}</h1>
            <p class="subtitulo-pagina">
              @if (modo() === 'completar') {
                Completa el perfil de negocio de la cuenta creada por el administrador.
              } @else {
                {{ p.titular }} · el formulario muestra los datos actuales del perfil.
              }
            </p>
          </div>
        </header>

        @switch (p.tipo) {
          @case ('EMPLEADO') { <app-form-empleado [perfil]="p" [modo]="modo()" /> }
          @case ('DISTRIBUIDOR') { <app-form-distribuidor [perfil]="p" [modo]="modo()" /> }
          @case ('CLIENTE') { <app-form-cliente [perfil]="p" [modo]="modo()" /> }
        }
      } @else if (error(); as mensaje) {
        <a class="volver" routerLink="/gestor/perfiles"><app-icono nombre="atras" [tamano]="16" /> Gestión de perfiles de negocio</a>
        <div class="vacio">{{ mensaje }}</div>
      }
    </div>
  `,
})
export class EditarPerfil implements OnInit {
  private readonly api = inject(PerfilApiService);

  /** Parámetro :id de la ruta y modo de la ruta (data). */
  readonly id = input.required<string>();
  readonly modo = input.required<ModoFormulario>();

  protected readonly perfil = signal<PerfilDetalle | null>(null);
  protected readonly error = signal<string | null>(null);
  protected readonly plural = NOMBRE_TIPO_PLURAL;
  protected readonly tipo = computed(() => NOMBRE_TIPO[this.perfil()?.tipo ?? 'EMPLEADO']);

  ngOnInit(): void {
    this.api.consultarPerfil(Number(this.id())).subscribe({
      next: (perfil) => {
        const pendiente = perfil.estado === 'PENDIENTE_COMPLETAR';
        if (this.modo() === 'completar' && !pendiente) {
          this.error.set('Este perfil ya fue completado. Usa la opción Modificar.');
        } else if (this.modo() === 'modificar' && pendiente) {
          this.error.set('Este perfil aún no se ha completado. Usa la opción Completar perfil.');
        } else if (this.modo() === 'modificar' && perfil.estado === 'INACTIVO') {
          this.error.set('Este perfil está inhabilitado y no se puede modificar.');
        } else {
          this.perfil.set(perfil);
        }
      },
      error: (error) => this.error.set(leerError(error).mensaje),
    });
  }
}
