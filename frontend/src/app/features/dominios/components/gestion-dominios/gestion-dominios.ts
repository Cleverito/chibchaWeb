import { Location } from '@angular/common';
import { Component, OnInit, inject, input, signal } from '@angular/core';
import { Router } from '@angular/router';

import { leerError } from '../../../../core/modelos/error-respuesta';
import { Icono } from '../../../../shared/components/icono/icono';
import { Modal } from '../../../../shared/components/modal/modal';
import { fechaLarga } from '../../../../shared/util/formato';
import { MiPerfilApiService } from '../../../perfiles/services/mi-perfil-api.service';
import { Errores } from '../../../perfiles/validacion';
import { EXTENSIONES, NOMBRE_TRAMITE, SolicitudDetalle } from '../../modelos/solicitud';
import { SolicitudDominioApiService } from '../../services/solicitud-dominio-api.service';
import { DatosTitular } from '../comun/opcion-dominio';

type Pestana = 'registro' | 'transferencia';

/** Nombre sin extensión: letras, números y guiones, sin guion al inicio ni al final. */
const NOMBRE = /^[a-z0-9]([a-z0-9-]{0,61}[a-z0-9])?$/i;
const DOMINIO = /^(?=.{4,253}$)([a-z0-9]([a-z0-9-]{0,61}[a-z0-9])?\.)+[a-z]{2,24}$/;

/** Mensajes para el cliente de las reglas que devuelve el backend. */
const MENSAJES: Record<string, string> = {
  'Obligatorio': 'Este campo es obligatorio.',
  'Formato nombre.com': 'Ingresa un dominio válido, por ejemplo misitio.com.',
  'Repetida': 'Esta opción ya está en la lista.',
  'Ya está registrado en ChibchaWeb': 'Este dominio ya está registrado en ChibchaWeb.',
};

/**
 * DOM-00 Desplegar la interfaz de gestión de dominios del cliente, con
 * DOM-01 Solicitar registro (figura 22) y DOM-02 Solicitar transferencia
 * (figura 23) como pestañas. Al enviar muestra "Solicitud registrada" (figura 24).
 */
@Component({
  selector: 'app-gestion-dominios',
  imports: [DatosTitular, Icono, Modal],
  templateUrl: './gestion-dominios.html',
})
export class GestionDominios implements OnInit {
  private readonly api = inject(SolicitudDominioApiService);
  private readonly miPerfil = inject(MiPerfilApiService);
  private readonly router = inject(Router);
  private readonly location = inject(Location);

  /** Pestaña inicial, según la ruta (/cliente/dominios o /cliente/dominios/transferencia). */
  readonly tipo = input<Pestana>('registro');

  protected readonly pestana = signal<Pestana>('registro');
  protected readonly titular = signal<{ nombre: string | null; correo: string | null }>({ nombre: null, correo: null });

  protected readonly extensiones = EXTENSIONES;
  protected readonly placeholders = ['Ej. mitienda', 'Opcional: segunda opción', 'Opcional: tercera opción'];
  protected readonly nombres = signal(['', '', '']);
  protected readonly extensionesElegidas = signal(['.com', '.com', '.com']);
  protected readonly nombreDominio = signal('');
  protected readonly codigo = signal('');

  protected readonly errores = signal<Errores>({});
  protected readonly enviando = signal(false);
  protected readonly registrada = signal<SolicitudDetalle | null>(null);
  protected readonly falloEnvio = signal<string | null>(null);

  protected readonly tramite = NOMBRE_TRAMITE;
  protected readonly fechaLarga = fechaLarga;

  ngOnInit(): void {
    this.pestana.set(this.tipo());
    this.desplegarInterfaz();
  }

  /** Los datos del titular salen del perfil del cliente. */
  private desplegarInterfaz(): void {
    this.miPerfil.consultarPerfil().subscribe({
      next: (p) => this.titular.set({ nombre: p.titular, correo: p.datos?.correoContacto ?? p.cuenta.correo }),
      error: () => this.titular.set({ nombre: null, correo: null }),
    });
  }

  protected seleccionar(pestana: Pestana): void {
    this.pestana.set(pestana);
    this.errores.set({});
    // Solo cambia la dirección (sin recargar la pantalla) para que el botón Atrás y F5 respeten la pestaña.
    this.location.replaceState(pestana === 'registro' ? '/cliente/dominios' : '/cliente/dominios/transferencia');
  }

  protected leer(evento: Event): string {
    return (evento.target as HTMLInputElement | HTMLSelectElement).value;
  }

  protected cambiarNombre(i: number, valor: string): void {
    this.nombres.update((n) => n.map((v, j) => (j === i ? valor : v)));
    this.limpiarError(`Opción ${i + 1}`);
  }

  protected cambiarExtension(i: number, valor: string): void {
    this.extensionesElegidas.update((e) => e.map((v, j) => (j === i ? valor : v)));
    this.limpiarError(`Opción ${i + 1}`);
  }

  protected limpiarError(campo: string): void {
    if (this.errores()[campo]) {
      const { [campo]: _, ...resto } = this.errores();
      this.errores.set(resto);
    }
  }

  protected error(campo: string): string | null {
    const regla = this.errores()[campo];
    return regla ? (MENSAJES[regla] ?? regla) : null;
  }

  /**
   * Las opciones llenas, en orden. Si el cliente deja vacía la segunda y
   * llena la tercera, la tercera pasa a ser la prioridad 2 (como en el backend).
   */
  private opcionesLlenas(): { campo: string; dominio: string }[] {
    return this.nombres()
      .map((n, i) => ({ campo: `Opción ${i + 1}`, nombre: n.trim().toLowerCase(), extension: this.extensionesElegidas()[i] }))
      .filter((o) => o.nombre)
      .map((o) => ({ campo: o.campo, dominio: o.nombre + o.extension }));
  }

  /** DOM-01 "validar formato": al menos una opción, nombres válidos y sin repetir. */
  private validarRegistro(): Errores {
    const errores: Errores = {};
    const vistos = new Set<string>();
    this.nombres().forEach((n, i) => {
      const nombre = n.trim().toLowerCase();
      const campo = `Opción ${i + 1}`;
      if (!nombre) return;
      if (!NOMBRE.test(nombre)) {
        errores[campo] = 'Usa solo letras, números y guiones, sin espacios ni puntos.';
        return;
      }
      const dominio = nombre + this.extensionesElegidas()[i];
      if (vistos.has(dominio)) errores[campo] = 'Repetida';
      vistos.add(dominio);
    });
    if (this.opcionesLlenas().length === 0) errores['Opción 1'] = 'Escribe al menos una opción de dominio.';
    return errores;
  }

  /** DOM-02 "validar formato". */
  private validarTransferencia(): Errores {
    const errores: Errores = {};
    const dominio = this.nombreDominio().trim().toLowerCase().replace(/^https?:\/\//, '').replace(/^www\./, '');
    if (!dominio) errores['Nombre del dominio'] = 'Obligatorio';
    else if (!DOMINIO.test(dominio)) errores['Nombre del dominio'] = 'Formato nombre.com';
    const codigo = this.codigo().trim();
    if (!codigo) errores['Código de autorización'] = 'Obligatorio';
    else if (codigo.length < 6 || codigo.length > 64 || /\s/.test(codigo)) {
      errores['Código de autorización'] = 'Entre 6 y 64 caracteres, sin espacios.';
    }
    return errores;
  }

  protected enviarFormulario(evento: Event): void {
    evento.preventDefault();
    if (this.enviando()) return;
    const registro = this.pestana() === 'registro';
    const errores = registro ? this.validarRegistro() : this.validarTransferencia();
    this.errores.set(errores);
    if (Object.keys(errores).length > 0) return;

    this.enviando.set(true);
    const peticion = registro
      ? this.api.solicitarRegistro(this.opcionesLlenas().map((o) => o.dominio))
      : this.api.solicitarTransferencia(this.nombreDominio().trim(), this.codigo().trim());
    peticion.subscribe({
      next: (solicitud) => {
        this.enviando.set(false);
        this.registrada.set(solicitud);
      },
      error: (e) => {
        this.enviando.set(false);
        const error = leerError(e);
        const campos = error.datos['campos'] as Errores | undefined;
        if (error.codigo === 'FORMATO_INVALIDO' && campos) {
          this.errores.set(registro ? this.camposPorPosicion(campos) : campos);
        } else {
          this.falloEnvio.set(error.mensaje);
        }
      },
    });
  }

  /** El backend numera las opciones llenas; se devuelven a la fila donde las escribió el cliente. */
  private camposPorPosicion(campos: Errores): Errores {
    const llenas = this.opcionesLlenas();
    const errores: Errores = {};
    for (const [campo, regla] of Object.entries(campos)) {
      const n = Number(campo.replace('Opción ', ''));
      errores[llenas[n - 1]?.campo ?? campo] = regla;
    }
    return errores;
  }

  protected opcionesTexto(s: SolicitudDetalle): string[] {
    return (s.opciones ?? []).map((o) => `${o.prioridad}. ${o.nombreDominio}`);
  }

  protected nuevaSolicitud(): void {
    this.registrada.set(null);
    this.nombres.set(['', '', '']);
    this.extensionesElegidas.set(['.com', '.com', '.com']);
    this.nombreDominio.set('');
    this.codigo.set('');
    this.errores.set({});
  }

  protected irA(ruta: string): void {
    this.router.navigateByUrl(ruta);
  }
}
