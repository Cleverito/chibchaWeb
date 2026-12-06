import { Component, computed, inject, signal } from '@angular/core';
import { Router, RouterLink } from '@angular/router';

import { leerError } from '../../../../core/modelos/error-respuesta';
import { NOMBRE_ROL, RolUsuario } from '../../../../core/modelos/rol-usuario';
import { Icono, NombreIcono } from '../../../../shared/components/icono/icono';
import { Modal } from '../../../../shared/components/modal/modal';
import { NOMBRE_TIPO_PERFIL, ROLES_EMPLEADO, TipoPerfil, UsuarioCreado } from '../../modelos/usuario';
import { UsuarioApiService } from '../../services/usuario-api.service';

const CORREO_VALIDO = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;

interface OpcionTipo {
  tipo: TipoPerfil;
  icono: NombreIcono;
  descripcion: string;
}

type Resultado =
  | { tipo: 'creado'; usuario: UsuarioCreado }
  | { tipo: 'existe'; correo: string }
  | { tipo: 'error'; mensaje: string };

/**
 * GDU-01 Registrar usuario, en dos pasos:
 *  1. tipo de perfil de negocio (empleado, distribuidor o cliente);
 *  2. datos de acceso. El perfil se crea vacío para el gestor de perfiles
 *     y la contraseña temporal se envía al correo.
 */
@Component({
  selector: 'app-crear-usuario',
  imports: [Icono, Modal, RouterLink],
  templateUrl: './crear-usuario.html',
})
export class CrearUsuario {
  private readonly api = inject(UsuarioApiService);
  private readonly router = inject(Router);

  protected readonly opciones: OpcionTipo[] = [
    { tipo: 'EMPLEADO', icono: 'servidor',
      descripcion: 'Contratación formalizada. Rol: empleado, gestor de perfiles o soporte técnico.' },
    { tipo: 'DISTRIBUIDOR', icono: 'flechas', descripcion: 'Acuerdo comercial formalizado con el distribuidor.' },
    { tipo: 'CLIENTE', icono: 'persona', descripcion: 'Creación asistida de la cuenta de un cliente.' },
  ];

  protected readonly paso = signal<1 | 2>(1);
  protected readonly tipo = signal<TipoPerfil>('EMPLEADO');
  protected readonly correo = signal('');
  protected readonly nombreMostrado = signal('');
  protected readonly rol = signal<RolUsuario>('EMPLEADO');
  protected readonly intentoEnviar = signal(false);
  protected readonly enviando = signal(false);
  protected readonly resultado = signal<Resultado | null>(null);

  protected readonly nombreRol = NOMBRE_ROL;
  protected readonly nombreTipo = NOMBRE_TIPO_PERFIL;
  protected readonly rolesEmpleado = ROLES_EMPLEADO;

  protected readonly errorCorreo = computed(() => {
    if (!this.intentoEnviar()) return null;
    const correo = this.correo().trim();
    if (!correo) return 'Ingresa el correo electrónico.';
    return CORREO_VALIDO.test(correo) ? null : 'Ingresa un correo electrónico válido.';
  });

  protected readonly errorNombre = computed(() =>
    this.intentoEnviar() && !this.nombreMostrado().trim() ? 'Ingresa el nombre para mostrar.' : null,
  );

  protected leer(evento: Event): string {
    return (evento.target as HTMLInputElement).value;
  }

  protected continuar(): void {
    // Cliente y distribuidor tienen un único rol posible; el empleado lo elige en el paso 2.
    this.rol.set(this.tipo() === 'EMPLEADO' ? 'EMPLEADO' : this.tipo());
    this.paso.set(2);
  }

  protected crear(evento: Event): void {
    evento.preventDefault();
    this.intentoEnviar.set(true);
    if (this.errorCorreo() || this.errorNombre() || this.enviando()) return;

    this.enviando.set(true);
    this.api
      .registrarUsuario({ correo: this.correo().trim(), nombreMostrado: this.nombreMostrado().trim(), rol: this.rol() })
      .subscribe({
        next: (usuario) => {
          this.enviando.set(false);
          this.resultado.set({ tipo: 'creado', usuario });
        },
        error: (error) => {
          this.enviando.set(false);
          const respuesta = leerError(error);
          this.resultado.set(
            respuesta.codigo === 'CORREO_EN_USO'
              ? { tipo: 'existe', correo: String(respuesta.datos['correo'] ?? this.correo().trim()) }
              : { tipo: 'error', mensaje: respuesta.mensaje },
          );
        },
      });
  }

  protected cerrarModal(): void {
    if (this.resultado()?.tipo === 'creado') {
      this.router.navigateByUrl('/admin/usuarios');
    }
    this.resultado.set(null);
  }
}
