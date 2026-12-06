import { Component, inject, signal } from '@angular/core';

import { Icono } from '../../../../shared/components/icono/icono';
import { Modal } from '../../../../shared/components/modal/modal';
import {
  Franquicia,
  NOMBRE_FRANQUICIA,
  NOMBRE_PLATAFORMA,
  PAISES,
  PerfilDetalle,
  Plataforma,
  TIPOS_DOCUMENTO_PERSONA,
  TarjetaSolicitud,
  TipoDocumento,
} from '../../modelos/perfil';
import { MiPerfilApiService } from '../../services/mi-perfil-api.service';
import { Errores, cvv, dominio, numeroTarjeta, obligatorio, reunir, vencimiento } from '../../validacion';
import { Bloqueado, Campo } from '../comun/campo';
import { FormularioPerfil } from '../comun/formulario-perfil';
import { Opciones } from '../comun/opciones';
import { ResultadoPerfilModal } from '../comun/resultado-perfil';

const opciones = (nombres: Record<string, string>) =>
  Object.entries(nombres).map(([valor, nombre]) => ({ valor, nombre }));

/** Mensajes de los campos del cliente, más explicativos que los del gestor (figura 16). */
const MENSAJES: Record<string, string> = {
  'Obligatorio': 'Este campo es obligatorio.',
  '10 dígitos': 'Ingresa un número de 10 dígitos, por ejemplo 310 555 0142.',
  'Solo números': 'Ingresa solo números, sin puntos ni espacios.',
  'Entre 6 y 10 dígitos': 'El documento tiene entre 6 y 10 dígitos.',
  'Formato nombre@correo.com': 'Ingresa un correo válido, por ejemplo nombre@correo.com.',
  'Formato nombre.com': 'Ingresa un dominio válido, por ejemplo misitio.com.',
  'Solo letras': 'Usa solo letras.',
  'Formato MM/AA': 'Usa el formato MM/AA, por ejemplo 08/28.',
  'Tarjeta vencida': 'La tarjeta está vencida.',
  '3 o 4 dígitos': 'El código de seguridad tiene 3 o 4 dígitos.',
};

/**
 * GDC-01 Crear y GDC-02 Modificar perfil de cliente, por el propio cliente
 * (figuras 11 a 14 y 16). La tarjeta se verifica con la entidad financiera
 * (GDC-04) antes de guardar; al modificar solo se envía si se reemplaza.
 */
@Component({
  selector: 'app-form-perfil-propio',
  imports: [Bloqueado, Campo, Icono, Modal, Opciones, ResultadoPerfilModal],
  templateUrl: './form-perfil-propio.html',
})
export class FormPerfilPropio extends FormularioPerfil {
  private readonly miPerfil = inject(MiPerfilApiService);

  protected readonly tiposDocumento = TIPOS_DOCUMENTO_PERSONA;
  protected readonly paises = PAISES;
  protected readonly plataformas = opciones(NOMBRE_PLATAFORMA);
  protected readonly franquicias = opciones(NOMBRE_FRANQUICIA);
  protected readonly reemplazando = signal(false);

  constructor() {
    super();
    this.modalFormato = false;
  }

  protected override error(etiqueta: string): string | null {
    const regla = super.error(etiqueta);
    return regla ? (MENSAJES[regla] ?? regla) : null;
  }

  protected nombreDocumento(tipo: string): string {
    return this.tiposDocumento.find((t) => t.valor === tipo)?.nombre ?? tipo;
  }

  protected pideTarjeta(): boolean {
    return this.completando() || this.reemplazando();
  }

  protected valoresIniciales(perfil: PerfilDetalle): Record<string, string> {
    const d = perfil.datos;
    const sitio = perfil.cliente?.sitios[0];
    return {
      nombres: d?.nombres ?? '',
      apellidos: d?.apellidos ?? '',
      tipoDocumento: d?.tipoDocumento ?? 'CC',
      numeroDocumento: d?.numeroDocumento ?? '',
      correoContacto: d?.correoContacto ?? '',
      telefono: d?.telefono ?? '',
      pais: d?.pais ?? 'Colombia',
      departamento: d?.departamento ?? '',
      ciudad: d?.ciudad ?? '',
      codigoPostal: d?.codigoPostal ?? '',
      direccion: d?.direccion ?? '',
      nombreDominio: sitio?.nombreDominio ?? '',
      plataforma: sitio?.plataforma ?? 'UNIX',
      titular: '',
      franquicia: 'VISA',
      numeroTarjeta: '',
      vencimiento: '',
      cvv: '',
    };
  }

  protected ponerVencimiento(evento: Event): void {
    const campo = evento.target as HTMLInputElement;
    let digitos = campo.value.replace(/\D/g, '').slice(0, 4);
    if (digitos.length > 2) digitos = `${digitos.slice(0, 2)}/${digitos.slice(2)}`;
    campo.value = digitos;
    this.poner('vencimiento', digitos);
  }

  protected cancelarReemplazo(): void {
    this.reemplazando.set(false);
    for (const campo of ['titular', 'numeroTarjeta', 'vencimiento', 'cvv']) this.poner(campo, '');
    this.errores.update((e) => {
      const sin = { ...e };
      for (const campo of ['Titular de la tarjeta', 'Número de tarjeta', 'Fecha de vencimiento', 'Código de seguridad']) {
        delete sin[campo];
      }
      return sin;
    });
  }

  protected enviar(evento: Event): void {
    evento.preventDefault();
    const tarjeta = this.pideTarjeta();
    const errores: Errores = {
      ...this.validarPersona(),
      ...reunir({
        País: obligatorio(this.v('pais')),
        'Departamento / Estado': obligatorio(this.v('departamento')),
        Ciudad: obligatorio(this.v('ciudad')),
        'Código postal': obligatorio(this.v('codigoPostal')),
        'Nombre de dominio': dominio(this.v('nombreDominio')),
        'Titular de la tarjeta': tarjeta ? obligatorio(this.v('titular')) : null,
        'Número de tarjeta': tarjeta ? numeroTarjeta(this.v('franquicia') as Franquicia, this.v('numeroTarjeta')) : null,
        'Fecha de vencimiento': tarjeta ? vencimiento(this.v('vencimiento')) : null,
        'Código de seguridad': tarjeta ? cvv(this.v('cvv')) : null,
      }),
    };
    const datosTarjeta: TarjetaSolicitud | null = tarjeta
      ? { titular: this.v('titular'), numero: this.v('numeroTarjeta'), franquicia: this.v('franquicia') as Franquicia,
          fechaExpiracion: this.v('vencimiento'), cvv: this.v('cvv') }
      : null;
    const solicitud = {
      datos: this.datos(this.v('tipoDocumento') as TipoDocumento),
      sitioWeb: { nombreDominio: this.v('nombreDominio'), plataforma: this.v('plataforma') as Plataforma },
      tarjeta: datosTarjeta,
      plan: null,
      periodicidad: null,
    };
    this.guardar(errores,
      () => this.completando() ? this.miPerfil.completarPerfil(solicitud) : this.miPerfil.modificarPerfil(solicitud),
      () => this.completando()
        ? { tipo: 'guardado', titulo: '¡Tu perfil quedó registrado!', titular: '', despues: '', filas: [],
            antes: 'Validamos tu dirección y tu tarjeta. Ya puedes usar todos los servicios de ChibchaWeb.' }
        : { tipo: 'guardado', titulo: 'Cambios guardados', titular: '', despues: '', filas: [],
            antes: tarjeta ? 'Validamos tu nueva tarjeta y tu perfil quedó actualizado.' : 'Tu perfil quedó actualizado.' });
  }

  protected override cerrarResultado(): void {
    const guardado = this.resultado()?.tipo === 'guardado';
    this.resultado.set(null);
    if (guardado) this.router.navigateByUrl(this.completando() ? '/cliente/inicio' : '/cliente/perfil');
  }

  protected override cancelar(): void {
    if (this.completando()) {
      this.ngOnInit();
      this.errores.set({});
    } else {
      this.router.navigateByUrl('/cliente/perfil');
    }
  }
}
