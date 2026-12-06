import { Component, OnInit, computed, inject, input, signal } from '@angular/core';
import { Router, RouterLink } from '@angular/router';

import { leerError } from '../../../../core/modelos/error-respuesta';
import { NOMBRE_ROL, RolUsuario } from '../../../../core/modelos/rol-usuario';
import { Icono } from '../../../../shared/components/icono/icono';
import { Modal } from '../../../../shared/components/modal/modal';
import {
  EstadoUsuario,
  NOMBRE_NIVEL,
  NOMBRE_TIPO_PERFIL,
  ROLES_EMPLEADO,
  Usuario,
  tipoPerfilDeRol,
} from '../../modelos/usuario';
import { UsuarioApiService } from '../../services/usuario-api.service';

const CORREO_VALIDO = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;

type Resultado =
  | { tipo: 'guardado' }
  | { tipo: 'en-uso'; mensaje: string }
  | { tipo: 'error'; mensaje: string };

/**
 * GDU-02 Modificar usuario: correo, nombre para mostrar, rol (solo entre
 * roles del mismo tipo de perfil) y estado Activa/Suspendida. El perfil de
 * negocio se muestra pero solo lo modifica el gestor de perfiles.
 */
@Component({
  selector: 'app-modificar-usuario',
  imports: [Icono, Modal, RouterLink],
  templateUrl: './modificar-usuario.html',
})
export class ModificarUsuario implements OnInit {
  private readonly api = inject(UsuarioApiService);
  private readonly router = inject(Router);

  readonly id = input.required<string>();

  protected readonly original = signal<Usuario | null>(null);
  protected readonly error = signal<string | null>(null);
  protected readonly correo = signal('');
  protected readonly nombreMostrado = signal('');
  protected readonly rol = signal<RolUsuario>('CLIENTE');
  protected readonly estado = signal<EstadoUsuario>('ACTIVO');
  protected readonly intentoEnviar = signal(false);
  protected readonly enviando = signal(false);
  protected readonly resultado = signal<Resultado | null>(null);

  protected readonly nombreRol = NOMBRE_ROL;
  protected readonly nombreTipo = NOMBRE_TIPO_PERFIL;

  /** Roles a los que puede cambiar la cuenta sin cambiar de tipo de perfil. */
  protected readonly rolesPosibles = computed(() => {
    const u = this.original();
    return u && tipoPerfilDeRol(u.rol) === 'EMPLEADO' && u.rol !== 'ADMIN_SISTEMA' ? ROLES_EMPLEADO : null;
  });

  protected readonly cargo = computed(() => {
    const perfil = this.original()?.perfil;
    if (!perfil?.cargo) return 'Sin registrar';
    return perfil.nivelSoporte ? `${perfil.cargo} · ${NOMBRE_NIVEL[perfil.nivelSoporte]}` : perfil.cargo;
  });

  protected readonly errorCorreo = computed(() => {
    if (!this.intentoEnviar()) return null;
    const correo = this.correo().trim();
    if (!correo) return 'Ingresa el correo electrónico.';
    return CORREO_VALIDO.test(correo) ? null : 'Ingresa un correo electrónico válido.';
  });

  protected readonly errorNombre = computed(() =>
    this.intentoEnviar() && !this.nombreMostrado().trim() ? 'Ingresa el nombre para mostrar.' : null,
  );

  ngOnInit(): void {
    this.api.consultarUsuario(Number(this.id())).subscribe({
      next: (usuario) => {
        this.original.set(usuario);
        this.correo.set(usuario.correo);
        this.nombreMostrado.set(usuario.nombreMostrado);
        this.rol.set(usuario.rol);
        this.estado.set(usuario.estado);
      },
      error: (error) => this.error.set(leerError(error).mensaje),
    });
  }

  protected leer(evento: Event): string {
    return (evento.target as HTMLInputElement).value;
  }

  protected guardar(evento: Event): void {
    evento.preventDefault();
    this.intentoEnviar.set(true);
    const original = this.original();
    if (!original || this.errorCorreo() || this.errorNombre() || this.enviando()) return;

    this.enviando.set(true);
    this.api
      .modificarUsuario(original.idUsuario, {
        correo: this.correo().trim(),
        nombreMostrado: this.nombreMostrado().trim(),
        rol: this.rol(),
        estado: this.estado(),
      })
      .subscribe({
        next: () => {
          this.enviando.set(false);
          this.resultado.set({ tipo: 'guardado' });
        },
        error: (error) => {
          this.enviando.set(false);
          const respuesta = leerError(error);
          this.resultado.set(
            respuesta.codigo === 'CORREO_EN_USO'
              ? { tipo: 'en-uso', mensaje: respuesta.mensaje }
              : { tipo: 'error', mensaje: respuesta.mensaje },
          );
        },
      });
  }

  protected cerrarModal(): void {
    const guardado = this.resultado()?.tipo === 'guardado';
    this.resultado.set(null);
    if (guardado) this.router.navigate(['/admin/usuarios', this.original()!.idUsuario]);
  }
}
