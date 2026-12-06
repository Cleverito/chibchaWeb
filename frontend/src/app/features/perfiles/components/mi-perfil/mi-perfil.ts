import { Component, OnInit, inject, signal } from '@angular/core';
import { Router, RouterLink } from '@angular/router';

import { leerError } from '../../../../core/modelos/error-respuesta';
import { Icono } from '../../../../shared/components/icono/icono';
import {
  NOMBRE_PERIODICIDAD,
  NOMBRE_PLAN,
  NOMBRE_PLATAFORMA,
  PerfilDetalle,
  documento,
} from '../../modelos/perfil';
import { MiPerfilApiService } from '../../services/mi-perfil-api.service';

/** GDC-03 Consultar perfil propio de cliente (figura 15). */
@Component({
  selector: 'app-mi-perfil',
  imports: [Icono, RouterLink],
  template: `
    <div class="contenido">
      @if (perfil(); as p) {
        <header class="encabezado-pagina">
          <div>
            <h1 class="titulo-pagina">Mi perfil</h1>
            <p class="subtitulo-pagina">Información de tu cuenta en ChibchaWeb.</p>
          </div>
          <div class="acciones-encabezado">
            <span class="insignia" [class.insignia--contorno]="p.estado !== 'ACTIVO'">
              {{ p.estado === 'ACTIVO' ? 'Perfil activo' : 'Perfil inactivo' }}
            </span>
            @if (p.estado === 'ACTIVO') {
              <a class="btn btn--secundario btn--chico" routerLink="/cliente/perfil/modificar">
                <app-icono nombre="lapiz" [tamano]="16" /> Modificar perfil
              </a>
            }
          </div>
        </header>

        <section class="tarjeta">
          <span class="rotulo">Datos personales</span>
          <dl class="lista-datos">
            <div class="dato"><dt>Nombres</dt><dd>{{ p.datos?.nombres }}</dd></div>
            <div class="dato"><dt>Apellidos</dt><dd>{{ p.datos?.apellidos }}</dd></div>
            <div class="dato"><dt>Documento</dt><dd>{{ documento(p.datos?.tipoDocumento ?? null, p.datos?.numeroDocumento ?? null) }}</dd></div>
            <div class="dato"><dt>Teléfono</dt><dd>{{ p.datos?.telefono }}</dd></div>
            <div class="dato"><dt>Correo de contacto</dt><dd>{{ p.datos?.correoContacto }}</dd></div>
          </dl>
        </section>

        <section class="tarjeta">
          <span class="rotulo">Dirección</span>
          <dl class="lista-datos">
            <div class="dato"><dt>Dirección</dt><dd>{{ p.datos?.direccion }}</dd></div>
            <div class="dato">
              <dt>Ciudad</dt>
              <dd>{{ p.datos?.ciudad }}{{ p.datos?.departamento ? ', ' + p.datos?.departamento : '' }}</dd>
            </div>
            <div class="dato"><dt>País</dt><dd>{{ p.datos?.pais }}</dd></div>
            <div class="dato"><dt>Código postal</dt><dd>{{ p.datos?.codigoPostal || '—' }}</dd></div>
          </dl>
        </section>

        <div class="grilla-2 fila-tarjetas">
          <section class="tarjeta">
            <span class="rotulo">Sitio web</span>
            @for (s of p.cliente?.sitios ?? []; track s.idSitio) {
              <dl class="lista-datos">
                <div class="dato"><dt>Dominio</dt><dd>{{ s.nombreDominio }}</dd></div>
                <div class="dato"><dt>Plataforma</dt><dd>{{ plataforma[s.plataforma] }}</dd></div>
              </dl>
            } @empty {
              <p class="texto-suave">Sin sitio web registrado.</p>
            }
          </section>
          <section class="tarjeta">
            <span class="rotulo">Medio de pago</span>
            @if (p.cliente?.tarjeta; as t) {
              <div class="tarjeta-pago">
                <span class="franquicia">{{ t.franquicia }}</span>
                <span class="texto-tarjeta">
                  <strong>•••• •••• •••• {{ t.ultimosDigitos }}</strong>
                  <small>Vence {{ t.vencimiento }}</small>
                </span>
              </div>
            } @else {
              <p class="texto-suave">Sin tarjeta registrada.</p>
            }
          </section>
        </div>

        <section class="tarjeta tarjeta--suave">
          <span class="rotulo">Plan de hosting</span>
          @if (p.cliente?.plan; as plan) {
            <dl class="lista-datos">
              <div class="dato"><dt>Plan</dt><dd>{{ nombrePlan[plan] }}</dd></div>
              <div class="dato"><dt>Periodicidad</dt><dd>{{ p.cliente?.periodicidad ? periodicidad[p.cliente!.periodicidad!] : '—' }}</dd></div>
            </dl>
          } @else {
            <p class="texto-suave">El gestor de perfiles aún no te ha asignado un plan de hosting.</p>
          }
        </section>
      } @else if (error(); as mensaje) {
        <div class="vacio">{{ mensaje }}</div>
      }
    </div>
  `,
  styles: `
    .acciones-encabezado { display: flex; align-items: center; gap: 12px; margin-top: 2px; }
    .fila-tarjetas { margin: 22px 0; }
    .tarjeta-pago { display: flex; align-items: center; gap: 16px; }
  `,
})
export class MiPerfil implements OnInit {
  private readonly api = inject(MiPerfilApiService);
  private readonly router = inject(Router);

  protected readonly perfil = signal<PerfilDetalle | null>(null);
  protected readonly error = signal<string | null>(null);
  protected readonly documento = documento;
  protected readonly plataforma = NOMBRE_PLATAFORMA;
  protected readonly nombrePlan = NOMBRE_PLAN;
  protected readonly periodicidad = NOMBRE_PERIODICIDAD;

  ngOnInit(): void {
    this.api.consultarPerfil().subscribe({
      next: (perfil) => {
        if (perfil.estado === 'PENDIENTE_COMPLETAR') {
          this.router.navigateByUrl('/cliente/completar-perfil');
        } else {
          this.perfil.set(perfil);
        }
      },
      error: (error) => this.error.set(leerError(error).mensaje),
    });
  }
}
