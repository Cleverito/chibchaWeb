import { Component, OnDestroy, computed, inject, signal } from '@angular/core';
import { Router, RouterLink } from '@angular/router';

import { leerError } from '../../../../core/modelos/error-respuesta';
import { NOMBRE_ROL } from '../../../../core/modelos/rol-usuario';
import { Sesion } from '../../../../core/modelos/sesion';
import { rutaInicio } from '../../../../core/navegacion/menu-por-rol';
import { SesionService } from '../../../../core/services/sesion.service';
import { Modal } from '../../../../shared/components/modal/modal';
import { minutosSegundos } from '../../../../shared/util/formato';
import { AutenticacionApiService } from '../../services/autenticacion-api.service';

const CORREO_VALIDO = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;

/** Resultado que se muestra en la ventana modal después de enviar el formulario. */
type Resultado =
  | { tipo: 'credenciales'; intentosRestantes?: number; maxIntentos?: number; minutosBloqueo?: number }
  | { tipo: 'bloqueada'; maxIntentos: number }
  | { tipo: 'suspendida'; mensaje: string }
  | { tipo: 'error'; mensaje: string }
  | { tipo: 'bienvenida'; sesion: Sesion };

/**
 * AUTH-01 Desplegar interfaz de inicio de sesión y AUTH-02 Iniciar sesión
 * (con bloqueo temporal de la cuenta por intentos fallidos).
 * Valida los campos, pide el token al backend y, si las credenciales son
 * correctas, guarda la sesión y lleva al inicio del rol.
 */
@Component({
  selector: 'app-iniciar-sesion',
  imports: [Modal, RouterLink],
  templateUrl: './iniciar-sesion.html',
})
export class IniciarSesion implements OnDestroy {
  private readonly api = inject(AutenticacionApiService);
  private readonly sesion = inject(SesionService);
  private readonly router = inject(Router);

  protected readonly correo = signal('');
  protected readonly contrasena = signal('');
  protected readonly intentoEnviar = signal(false);
  protected readonly enviando = signal(false);
  protected readonly resultado = signal<Resultado | null>(null);
  protected readonly segundosBloqueo = signal(0);

  protected readonly nombreRol = NOMBRE_ROL;
  protected readonly cuentaRegresiva = computed(() => minutosSegundos(this.segundosBloqueo()));

  protected readonly errorCorreo = computed(() => {
    if (!this.intentoEnviar()) return null;
    const correo = this.correo().trim();
    if (!correo) return 'Ingresa tu correo electrónico.';
    return CORREO_VALIDO.test(correo) ? null : 'Ingresa un correo electrónico válido.';
  });

  protected readonly errorContrasena = computed(() =>
    this.intentoEnviar() && !this.contrasena() ? 'Ingresa tu contraseña.' : null,
  );

  private reloj?: ReturnType<typeof setInterval>;
  private espera?: ReturnType<typeof setTimeout>;

  protected leer(evento: Event): string {
    return (evento.target as HTMLInputElement).value;
  }

  protected iniciarSesion(evento: Event): void {
    evento.preventDefault();
    this.intentoEnviar.set(true);
    if (this.errorCorreo() || this.errorContrasena() || this.enviando()) return;

    this.enviando.set(true);
    this.api.iniciarSesion(this.correo().trim(), this.contrasena()).subscribe({
      next: (sesion) => this.ingresar(sesion),
      error: (error) => {
        this.enviando.set(false);
        this.mostrarError(error);
      },
    });
  }

  protected cerrarModal(): void {
    this.detenerReloj();
    this.resultado.set(null);
  }

  /** Muestra la bienvenida un momento y entra al panel principal del rol. */
  private ingresar(sesion: Sesion): void {
    this.sesion.guardarSesion(sesion);
    this.resultado.set({ tipo: 'bienvenida', sesion });
    this.espera = setTimeout(() => this.router.navigateByUrl(rutaInicio(sesion.rol)), 1400);
  }

  private mostrarError(error: unknown): void {
    const respuesta = leerError(error);
    const datos = respuesta.datos as Record<string, number>;
    switch (respuesta.codigo) {
      case 'CREDENCIALES_INVALIDAS':
        this.contrasena.set('');
        this.resultado.set({
          tipo: 'credenciales',
          intentosRestantes: datos['intentosRestantes'],
          maxIntentos: datos['maxIntentos'],
          minutosBloqueo: datos['minutosBloqueo'],
        });
        break;
      case 'CUENTA_BLOQUEADA':
        this.contrasena.set('');
        this.resultado.set({ tipo: 'bloqueada', maxIntentos: datos['maxIntentos'] ?? 5 });
        this.iniciarReloj(datos['segundosRestantes'] ?? 0);
        break;
      case 'CUENTA_SUSPENDIDA':
        this.resultado.set({ tipo: 'suspendida', mensaje: respuesta.mensaje });
        break;
      default:
        this.resultado.set({ tipo: 'error', mensaje: respuesta.mensaje });
    }
  }

  private iniciarReloj(segundos: number): void {
    this.detenerReloj();
    this.segundosBloqueo.set(segundos);
    this.reloj = setInterval(() => {
      const quedan = this.segundosBloqueo() - 1;
      this.segundosBloqueo.set(Math.max(0, quedan));
      if (quedan <= 0) this.detenerReloj();
    }, 1000);
  }

  private detenerReloj(): void {
    if (this.reloj) clearInterval(this.reloj);
    this.reloj = undefined;
  }

  ngOnDestroy(): void {
    this.detenerReloj();
    if (this.espera) clearTimeout(this.espera);
  }
}
