import { Component, ElementRef, computed, inject, signal, viewChildren } from '@angular/core';
import { Router, RouterLink } from '@angular/router';

import { leerError } from '../../../../core/modelos/error-respuesta';
import { Icono } from '../../../../shared/components/icono/icono';
import { Modal } from '../../../../shared/components/modal/modal';
import { enmascararCorreo } from '../../../../shared/util/formato';
import { AutenticacionApiService } from '../../services/autenticacion-api.service';

const CORREO_VALIDO = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
const DIGITOS = 6;

type Paso = 'correo' | 'codigo' | 'nueva';

type Resultado =
  | { tipo: 'codigo-invalido' }
  | { tipo: 'bloqueada'; mensaje: string }
  | { tipo: 'no-cumple'; faltantes: string[] }
  | { tipo: 'error'; mensaje: string }
  | { tipo: 'restablecida' };

/**
 * AUTH-03 Recuperar contraseña, en tres pasos:
 *  1. correo registrado → el sistema envía un código de 6 dígitos;
 *  2. código de verificación (vence en 15 minutos);
 *  3. nueva contraseña con sus requisitos (8 caracteres, mayúscula y número).
 */
@Component({
  selector: 'app-recuperar-contrasena',
  imports: [Icono, Modal, RouterLink],
  templateUrl: './recuperar-contrasena.html',
  styleUrl: './recuperar-contrasena.css',
})
export class RecuperarContrasena {
  private readonly api = inject(AutenticacionApiService);
  private readonly router = inject(Router);

  protected readonly paso = signal<Paso>('correo');
  protected readonly correo = signal('');
  protected readonly digitos = signal<string[]>(Array(DIGITOS).fill(''));
  protected readonly nueva = signal('');
  protected readonly confirmacion = signal('');
  protected readonly intentoEnviar = signal(false);
  protected readonly enviando = signal(false);
  protected readonly reenviado = signal(false);
  protected readonly resultado = signal<Resultado | null>(null);

  private readonly casillas = viewChildren<ElementRef<HTMLInputElement>>('casilla');

  protected readonly correoEnmascarado = computed(() => enmascararCorreo(this.correo().trim().toLowerCase()));
  protected readonly codigo = computed(() => this.digitos().join(''));

  protected readonly errorCorreo = computed(() => {
    if (!this.intentoEnviar() || this.paso() !== 'correo') return null;
    const correo = this.correo().trim();
    if (!correo) return 'Ingresa tu correo electrónico.';
    return CORREO_VALIDO.test(correo) ? null : 'Ingresa un correo electrónico válido.';
  });

  protected readonly errorCodigo = computed(() =>
    this.intentoEnviar() && this.paso() === 'codigo' && this.codigo().length < DIGITOS
      ? 'Ingresa los 6 dígitos del código.'
      : null,
  );

  /** Requisitos de la nueva contraseña (los mismos que valida Usuario en el backend). */
  protected readonly requisitos = computed(() => {
    const nueva = this.nueva();
    return [
      { texto: 'Al menos 8 caracteres', cumple: nueva.length >= 8 },
      { texto: 'Al menos una letra mayúscula', cumple: /[A-ZÁÉÍÓÚÑ]/.test(nueva) },
      { texto: 'Al menos un número', cumple: /\d/.test(nueva) },
      { texto: 'Ambas contraseñas coinciden', cumple: nueva.length > 0 && nueva === this.confirmacion() },
    ];
  });

  protected readonly errorNueva = computed(() =>
    this.intentoEnviar() && this.paso() === 'nueva' && !this.nueva() ? 'Ingresa la nueva contraseña.' : null,
  );

  protected readonly errorConfirmacion = computed(() => {
    if (!this.intentoEnviar() || this.paso() !== 'nueva' || !this.nueva()) return null;
    if (!this.confirmacion()) return 'Confirma la nueva contraseña.';
    return this.confirmacion() === this.nueva() ? null : 'Las contraseñas no coinciden.';
  });

  protected leer(evento: Event): string {
    return (evento.target as HTMLInputElement).value;
  }

  // ---------- Paso 1: correo ----------

  protected enviarCodigo(evento: Event): void {
    evento.preventDefault();
    this.intentoEnviar.set(true);
    if (this.errorCorreo() || this.enviando()) return;
    this.solicitar(() => {
      this.intentoEnviar.set(false);
      this.paso.set('codigo');
      setTimeout(() => this.enfocar(0));
    });
  }

  protected reenviarCodigo(): void {
    this.digitos.set(Array(DIGITOS).fill(''));
    this.solicitar(() => {
      this.reenviado.set(true);
      this.enfocar(0);
    });
  }

  private solicitar(alTerminar: () => void): void {
    this.enviando.set(true);
    this.api.solicitarRecuperacion(this.correo().trim()).subscribe({
      next: () => {
        this.enviando.set(false);
        alTerminar();
      },
      error: (error) => this.fallo(error),
    });
  }

  // ---------- Paso 2: código ----------

  protected escribirDigito(indice: number, evento: Event): void {
    const campo = evento.target as HTMLInputElement;
    const soloDigitos = campo.value.replace(/\D/g, '');
    if (soloDigitos.length > 1) {
      // Pegó el código completo o escribió sobre un dígito existente.
      this.pegar(indice, soloDigitos);
      return;
    }
    this.ponerDigito(indice, soloDigitos);
    campo.value = soloDigitos;
    if (soloDigitos && indice < DIGITOS - 1) this.enfocar(indice + 1);
  }

  protected teclaDigito(indice: number, evento: KeyboardEvent): void {
    if (evento.key === 'Backspace' && !this.digitos()[indice] && indice > 0) {
      this.ponerDigito(indice - 1, '');
      this.enfocar(indice - 1);
      evento.preventDefault();
    } else if (evento.key === 'ArrowLeft' && indice > 0) {
      this.enfocar(indice - 1);
    } else if (evento.key === 'ArrowRight' && indice < DIGITOS - 1) {
      this.enfocar(indice + 1);
    }
  }

  protected pegarCodigo(indice: number, evento: ClipboardEvent): void {
    evento.preventDefault();
    this.pegar(indice, (evento.clipboardData?.getData('text') ?? '').replace(/\D/g, ''));
  }

  private pegar(desde: number, texto: string): void {
    const nuevos = [...this.digitos()];
    for (let i = 0; i < texto.length && desde + i < DIGITOS; i++) nuevos[desde + i] = texto[i];
    this.digitos.set(nuevos);
    this.casillas().forEach((c, i) => (c.nativeElement.value = nuevos[i]));
    this.enfocar(Math.min(desde + texto.length, DIGITOS - 1));
  }

  private ponerDigito(indice: number, valor: string): void {
    const nuevos = [...this.digitos()];
    nuevos[indice] = valor;
    this.digitos.set(nuevos);
  }

  private enfocar(indice: number): void {
    this.casillas()[indice]?.nativeElement.focus();
  }

  protected verificarCodigo(evento: Event): void {
    evento.preventDefault();
    this.intentoEnviar.set(true);
    if (this.errorCodigo() || this.enviando()) return;
    this.enviando.set(true);
    this.api.verificarCodigo(this.correo().trim(), this.codigo()).subscribe({
      next: () => {
        this.enviando.set(false);
        this.intentoEnviar.set(false);
        this.paso.set('nueva');
      },
      error: (error) => this.fallo(error),
    });
  }

  // ---------- Paso 3: nueva contraseña ----------

  protected restablecer(evento: Event): void {
    evento.preventDefault();
    this.intentoEnviar.set(true);
    if (this.errorNueva() || this.errorConfirmacion() || this.enviando()) return;

    const faltantes = this.faltantes();
    if (faltantes.length > 0) {
      this.resultado.set({ tipo: 'no-cumple', faltantes });
      return;
    }

    this.enviando.set(true);
    this.api.restablecerContrasena(this.correo().trim(), this.codigo(), this.nueva()).subscribe({
      next: () => {
        this.enviando.set(false);
        this.resultado.set({ tipo: 'restablecida' });
      },
      error: (error) => this.fallo(error),
    });
  }

  /** Lo que le falta a la contraseña, en las palabras del mensaje del mockup. */
  private faltantes(): string[] {
    const [largo, mayuscula, numero] = this.requisitos();
    const faltan: string[] = [];
    if (!largo.cumple) faltan.push('los 8 caracteres');
    if (!mayuscula.cumple) faltan.push('la mayúscula');
    if (!numero.cumple) faltan.push('el número');
    return faltan;
  }

  protected unirFaltantes(faltantes: string[]): string {
    return faltantes.length === 1
      ? faltantes[0]
      : `${faltantes.slice(0, -1).join(', ')} y ${faltantes[faltantes.length - 1]}`;
  }

  // ---------- Resultados ----------

  private fallo(error: unknown): void {
    this.enviando.set(false);
    const respuesta = leerError(error);
    if (respuesta.codigo === 'CODIGO_INVALIDO') {
      this.resultado.set({ tipo: 'codigo-invalido' });
    } else if (respuesta.codigo === 'CUENTA_BLOQUEADA') {
      this.resultado.set({ tipo: 'bloqueada', mensaje: respuesta.mensaje });
    } else if (respuesta.codigo === 'CONTRASENA_NO_CUMPLE') {
      this.resultado.set({ tipo: 'error', mensaje: respuesta.mensaje });
    } else {
      this.resultado.set({ tipo: 'error', mensaje: respuesta.mensaje });
    }
  }

  protected cerrarModal(): void {
    const actual = this.resultado();
    this.resultado.set(null);
    if (actual?.tipo === 'codigo-invalido') {
      this.digitos.set(Array(DIGITOS).fill(''));
      this.casillas().forEach((c) => (c.nativeElement.value = ''));
      // Si el código venció mientras se escribía la contraseña, vuelve al paso del código.
      this.paso.set('codigo');
      setTimeout(() => this.enfocar(0));
    }
  }

  protected irAIniciarSesion(): void {
    this.router.navigateByUrl('/iniciar-sesion');
  }
}
