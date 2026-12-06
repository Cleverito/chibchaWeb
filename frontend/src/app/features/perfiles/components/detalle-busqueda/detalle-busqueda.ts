import { Component, OnInit, inject, input, signal } from '@angular/core';
import { RouterLink } from '@angular/router';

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
  PerfilDetalle,
  direccionCompleta,
  documento,
} from '../../modelos/perfil';
import { BusquedaApiService } from '../../services/busqueda-api.service';

/** CONS-04 Consultar detalle de perfil, de solo lectura (figura 39). */
@Component({
  selector: 'app-detalle-busqueda',
  imports: [Icono, RouterLink],
  template: `
    <div class="contenido">
      <a class="volver" routerLink="/empleado/busquedas" [queryParams]="{ tipo: tipo(), criterio: criterio() }">
        <app-icono nombre="atras" [tamano]="16" /> Resultados de búsqueda
      </a>
      @if (perfil(); as p) {
        <header class="encabezado-pagina">
          <div>
            <h1 class="titulo-pagina titulo-correo">{{ p.titular }}</h1>
            <p class="subtitulo-pagina">Perfil de {{ nombreTipo[p.tipo].toLowerCase() }} · registrado el {{ fechaLarga(p.cuenta.fechaCreacion) }}</p>
          </div>
          <div class="insignias">
            <span class="insignia" [class.insignia--tenue]="p.estado !== 'ACTIVO'">{{ estado[p.estado] }}</span>
            <span class="insignia insignia--punteada">Solo lectura</span>
          </div>
        </header>

        <section class="tarjeta">
          <span class="rotulo">{{ p.tipo === 'DISTRIBUIDOR' ? 'Datos comerciales' : 'Datos personales' }}</span>
          <dl class="lista-datos">
            @if (p.distribuidor; as d) {
              <div class="dato"><dt>NIT</dt><dd>{{ p.datos?.numeroDocumento }}</dd></div>
              <div class="dato"><dt>Representante legal</dt><dd>{{ d.representanteLegal }}</dd></div>
              <div class="dato"><dt>Correo de contacto</dt><dd>{{ p.datos?.correoContacto }}</dd></div>
              <div class="dato"><dt>Teléfono</dt><dd>{{ p.datos?.telefono }}</dd></div>
            } @else {
              <div class="dato"><dt>Documento</dt><dd>{{ documento(p.datos?.tipoDocumento ?? null, p.datos?.numeroDocumento ?? null) }}</dd></div>
              <div class="dato"><dt>Teléfono</dt><dd>{{ p.datos?.telefono }}</dd></div>
              <div class="dato"><dt>Correo de contacto</dt><dd>{{ p.datos?.correoContacto }}</dd></div>
            }
            <div class="dato"><dt>Dirección</dt><dd>{{ direccion(p.datos) }}{{ p.datos?.pais && !direccion(p.datos).includes(p.datos!.pais!) ? ', ' + p.datos?.pais : '' }}</dd></div>
          </dl>
        </section>

        <div class="grilla-2 segunda-fila">
          @if (p.cliente; as c) {
            <section class="tarjeta">
              <span class="rotulo">Servicio de hosting</span>
              <dl class="lista-datos">
                <div class="dato"><dt>Plan</dt><dd>{{ c.plan ? plan[c.plan] : 'Sin plan' }}</dd></div>
                <div class="dato"><dt>Periodicidad</dt><dd>{{ c.periodicidad ? periodicidad[c.periodicidad] : '—' }}</dd></div>
                <div class="dato"><dt>Próximo vencimiento</dt><dd>{{ fechaCorta(c.fechaProximoVencimiento) }}</dd></div>
              </dl>
            </section>
            <section class="tarjeta">
              <span class="rotulo">Sitio web y pago</span>
              <dl class="lista-datos">
                <div class="dato">
                  <dt>Sitio web</dt>
                  <dd>
                    @for (s of c.sitios; track s.idSitio) { {{ s.nombreDominio }} · {{ plataforma[s.plataforma] }}<br /> } @empty { — }
                  </dd>
                </div>
                <div class="dato">
                  <dt>Medio de pago</dt>
                  <dd>{{ c.tarjeta ? c.tarjeta.franquicia + ' •••• ' + c.tarjeta.ultimosDigitos : 'Sin registrar' }}</dd>
                </div>
              </dl>
            </section>
          }
          @if (p.empleado; as e) {
            <section class="tarjeta">
              <span class="rotulo">Datos laborales</span>
              <dl class="lista-datos">
                <div class="dato"><dt>Cargo</dt><dd>{{ e.cargo }}</dd></div>
                <div class="dato"><dt>Nivel de soporte</dt><dd>{{ e.nivelSoporte ? nivel[e.nivelSoporte] : 'No aplica' }}</dd></div>
                <div class="dato"><dt>Fecha de ingreso</dt><dd>{{ fechaLarga(e.fechaIngreso) }}</dd></div>
              </dl>
            </section>
            <section class="tarjeta">
              <span class="rotulo">Cuenta de usuario</span>
              <dl class="lista-datos">
                <div class="dato"><dt>Usuario</dt><dd>{{ p.cuenta.correo }}</dd></div>
                <div class="dato"><dt>Estado de la cuenta</dt><dd>{{ p.cuenta.estado === 'ACTIVO' ? 'Activa' : 'Suspendida' }}</dd></div>
              </dl>
            </section>
          }
          @if (p.distribuidor; as d) {
            <section class="tarjeta">
              <span class="rotulo">Categoría vigente</span>
              <dl class="lista-datos">
                <div class="dato"><dt>Categoría</dt><dd>{{ categoria[d.categoria] }}</dd></div>
                <div class="dato"><dt>Comisión</dt><dd>{{ d.porcentajeComision }} %</dd></div>
                <div class="dato"><dt>Dominios tramitados</dt><dd>{{ d.totalDominios }}</dd></div>
                <div class="dato"><dt>Pendientes por facturar</dt><dd>{{ d.dominiosPendientesFacturar }}</dd></div>
              </dl>
            </section>
            <section class="tarjeta">
              <span class="rotulo">Tarjeta asociada</span>
              <dl class="lista-datos">
                <div class="dato">
                  <dt>Medio de pago</dt>
                  <dd>{{ d.tarjeta ? d.tarjeta.franquicia + ' •••• ' + d.tarjeta.ultimosDigitos : 'Sin registrar' }}</dd>
                </div>
                @if (d.tarjeta) {
                  <div class="dato"><dt>Vence</dt><dd>{{ d.tarjeta.vencimiento }}</dd></div>
                }
              </dl>
            </section>
          }
        </div>
      } @else if (error(); as mensaje) {
        <div class="vacio">{{ mensaje }}</div>
      }
    </div>
  `,
  styles: `
    .insignias { display: flex; gap: 10px; margin-top: 6px; }
    .segunda-fila { margin-top: 22px; }
  `,
})
export class DetalleBusqueda implements OnInit {
  private readonly api = inject(BusquedaApiService);

  readonly id = input.required<string>();
  /** Para volver a la misma búsqueda. */
  readonly tipo = input<string | undefined>();
  readonly criterio = input<string | undefined>();

  protected readonly perfil = signal<PerfilDetalle | null>(null);
  protected readonly error = signal<string | null>(null);
  protected readonly nombreTipo = NOMBRE_TIPO;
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
    this.api.consultarDetalle(Number(this.id())).subscribe({
      next: (perfil) => this.perfil.set(perfil),
      error: (error) => this.error.set(leerError(error).mensaje),
    });
  }
}
