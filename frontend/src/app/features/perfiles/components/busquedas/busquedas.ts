import { Component, computed, effect, inject, input, signal, untracked } from '@angular/core';
import { Router, RouterLink } from '@angular/router';

import { leerError } from '../../../../core/modelos/error-respuesta';
import { Icono, NombreIcono } from '../../../../shared/components/icono/icono';
import { NOMBRE_NIVEL } from '../../../seguridad/modelos/usuario';
import {
  NOMBRE_CATEGORIA,
  NOMBRE_ESTADO,
  NOMBRE_PLAN,
  PerfilResumen,
  TipoPerfil,
  documento,
} from '../../modelos/perfil';
import { BusquedaApiService } from '../../services/busqueda-api.service';

interface OpcionBusqueda {
  tipo: TipoPerfil;
  pestana: string;
  icono: NombreIcono;
  titulo: string;
  descripcion: string;
  placeholder: string;
  singular: string;
  plural: string;
}

const OPCIONES: OpcionBusqueda[] = [
  { tipo: 'CLIENTE', pestana: 'Clientes', icono: 'persona', titulo: 'Buscar cliente',
    descripcion: 'Por nombre, documento o correo', placeholder: 'Buscar por nombre, documento o correo',
    singular: 'cliente', plural: 'clientes' },
  { tipo: 'EMPLEADO', pestana: 'Empleados', icono: 'servidor', titulo: 'Buscar empleado',
    descripcion: 'Por nombre, documento o cargo', placeholder: 'Buscar por nombre, documento o cargo',
    singular: 'empleado', plural: 'empleados' },
  { tipo: 'DISTRIBUIDOR', pestana: 'Distribuidores', icono: 'flechas', titulo: 'Buscar distribuidor',
    descripcion: 'Por razón social o NIT', placeholder: 'Buscar por razón social o NIT',
    singular: 'distribuidor', plural: 'distribuidores' },
];

/**
 * CONS-00 Desplegar interfaz de búsqueda y CONS-01 a 03 (figuras 34 a 38).
 * Sin tipo muestra las tres opciones; con tipo, las pestañas y el buscador.
 * El tipo y el criterio van en la URL para que "Resultados de búsqueda"
 * vuelva a la misma búsqueda.
 */
@Component({
  selector: 'app-busquedas',
  imports: [Icono, RouterLink],
  templateUrl: './busquedas.html',
  styleUrl: './busquedas.css',
})
export class Busquedas {
  private readonly api = inject(BusquedaApiService);
  private readonly router = inject(Router);

  readonly tipo = input<string | undefined>();
  readonly criterio = input<string | undefined>();

  protected readonly opciones = OPCIONES;
  protected readonly estado = NOMBRE_ESTADO;
  protected readonly nivel = NOMBRE_NIVEL;
  protected readonly categoria = NOMBRE_CATEGORIA;
  protected readonly plan = NOMBRE_PLAN;
  protected readonly documento = documento;

  protected readonly opcion = computed(() => OPCIONES.find((o) => o.tipo === this.tipo()) ?? null);
  protected readonly texto = signal('');
  protected readonly buscado = signal('');
  protected readonly resultados = signal<PerfilResumen[] | null>(null);
  protected readonly errorCriterio = signal<string | null>(null);
  protected readonly error = signal<string | null>(null);

  constructor() {
    effect(() => {
      const opcion = this.opcion();
      const criterio = this.criterio() ?? '';
      untracked(() => {
        this.texto.set(criterio);
        this.resultados.set(null);
        this.errorCriterio.set(null);
        if (opcion && criterio.trim()) this.ejecutarBusqueda(opcion.tipo, criterio);
      });
    });
  }

  protected seleccionarTipo(tipo: TipoPerfil): void {
    this.router.navigate(['/empleado/busquedas'], { queryParams: { tipo } });
  }

  protected leer(evento: Event): string {
    return (evento.target as HTMLInputElement).value;
  }

  /** "Validar que los criterios de búsqueda estén diligenciados". */
  protected buscar(evento: Event): void {
    evento.preventDefault();
    const opcion = this.opcion();
    if (!opcion) return;
    if (!this.texto().trim()) {
      this.errorCriterio.set('Ingresa un criterio de búsqueda.');
      return;
    }
    this.router.navigate(['/empleado/busquedas'], { queryParams: { tipo: opcion.tipo, criterio: this.texto().trim() } });
  }

  private ejecutarBusqueda(tipo: TipoPerfil, criterio: string): void {
    this.api.buscarPerfiles(tipo, criterio).subscribe({
      next: (resultados) => {
        this.error.set(null);
        this.buscado.set(criterio.trim());
        this.resultados.set(resultados);
      },
      error: (error) => this.error.set(leerError(error).mensaje),
    });
  }
}
