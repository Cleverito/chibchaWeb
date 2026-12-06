import { Directive, OnInit, computed, inject, input, signal } from '@angular/core';
import { Router } from '@angular/router';
import { Observable } from 'rxjs';

import { DatosPerfil, NOMBRE_TIPO_PLURAL, PerfilDetalle, TipoDocumento } from '../../modelos/perfil';
import { PerfilApiService } from '../../services/perfil-api.service';
import { Errores, correo, numeroDocumento, obligatorio, reunir, soloLetras, telefono } from '../../validacion';
import { FilaResultado, ResultadoPerfil, resultadoDeError } from './resultado-perfil';

export type ModoFormulario = 'completar' | 'modificar';

/**
 * Lo común de los tres formularios de perfil (empleado, distribuidor y
 * cliente): los valores de los campos, los errores por campo, el "Valor
 * anterior" al modificar y el envío con su ventana de resultado. Cada
 * formulario solo define sus campos, su validación y su petición.
 */
@Directive()
export abstract class FormularioPerfil implements OnInit {
  protected readonly api = inject(PerfilApiService);
  protected readonly router = inject(Router);

  readonly perfil = input.required<PerfilDetalle>();
  readonly modo = input.required<ModoFormulario>();

  protected readonly valores = signal<Record<string, string>>({});
  protected readonly errores = signal<Errores>({});
  protected readonly enviando = signal(false);
  protected readonly resultado = signal<ResultadoPerfil | null>(null);
  protected readonly tiposPlural = NOMBRE_TIPO_PLURAL;
  protected readonly completando = computed(() => this.modo() === 'completar');
  /** Los errores de formato se muestran en una ventana (gestor) o solo en los campos (cliente). */
  protected modalFormato = true;
  private original: Record<string, string> = {};
  protected guardado: PerfilDetalle | null = null;

  /** Valores iniciales de los campos a partir del perfil. */
  protected abstract valoresIniciales(perfil: PerfilDetalle): Record<string, string>;

  ngOnInit(): void {
    const iniciales = this.valoresIniciales(this.perfil());
    this.valores.set(iniciales);
    this.original = { ...iniciales };
  }

  protected v(campo: string): string {
    return this.valores()[campo] ?? '';
  }

  protected poner(campo: string, valor: string | Event): void {
    const texto = typeof valor === 'string' ? valor : (valor.target as HTMLInputElement).value;
    this.valores.update((actual) => ({ ...actual, [campo]: texto }));
  }

  protected error(etiqueta: string): string | null {
    return this.errores()[etiqueta] ?? null;
  }

  /** Valor que tenía el campo antes de editarlo, si cambió (solo al modificar). */
  protected anterior(campo: string, nombres?: Record<string, string>): string | null {
    if (this.completando()) return null;
    const antes = this.original[campo] ?? '';
    if (antes === this.v(campo)) return null;
    return antes ? (nombres?.[antes] ?? antes) : '—';
  }

  protected cambio(campo: string): boolean {
    return (this.original[campo] ?? '') !== this.v(campo);
  }

  /** Datos personales tal como los espera el backend. */
  protected datos(tipoDocumento: TipoDocumento): DatosPerfil {
    const v = this.valores();
    return {
      nombres: v['nombres'] || null,
      apellidos: v['apellidos'] || null,
      tipoDocumento,
      numeroDocumento: v['numeroDocumento'] || null,
      correoContacto: v['correoContacto'] || null,
      telefono: v['telefono'] || null,
      pais: v['pais'] || null,
      departamento: v['departamento'] || null,
      ciudad: v['ciudad'] || null,
      codigoPostal: v['codigoPostal'] || null,
      direccion: v['direccion'] || null,
    };
  }

  /** Reglas de los datos personales de una persona (empleado y cliente). */
  protected validarPersona(): Errores {
    return reunir({
      Nombres: soloLetras(this.v('nombres')),
      Apellidos: soloLetras(this.v('apellidos')),
      'Número de documento': this.completando()
        ? numeroDocumento(this.v('tipoDocumento') as TipoDocumento, this.v('numeroDocumento')) : null,
      'Correo de contacto': correo(this.v('correoContacto')),
      Teléfono: telefono(this.v('telefono')),
      Dirección: obligatorio(this.v('direccion')),
    });
  }

  /**
   * Valida, envía y muestra el resultado. Si hay errores de formato no se
   * envía nada: se marcan los campos y se listan en la ventana.
   */
  protected guardar(errores: Errores, peticion: () => Observable<PerfilDetalle>,
                    exito: (guardado: PerfilDetalle) => ResultadoPerfil): void {
    this.errores.set(errores);
    if (Object.keys(errores).length > 0) {
      if (this.modalFormato) {
        this.resultado.set({ tipo: 'formato', campos: errores });
      } else {
        setTimeout(() => document.querySelector('.con-error')?.scrollIntoView({ behavior: 'smooth', block: 'center' }));
      }
      return;
    }
    if (this.enviando()) return;
    this.enviando.set(true);
    peticion().subscribe({
      next: (guardado) => {
        this.enviando.set(false);
        this.guardado = guardado;
        this.resultado.set(exito(guardado));
      },
      error: (error) => {
        this.enviando.set(false);
        const resultado = resultadoDeError(error, this.perfil().titular);
        if (resultado.tipo === 'formato') {
          this.errores.set(resultado.campos);
          if (!this.modalFormato) return;
        }
        this.resultado.set(resultado);
      },
    });
  }

  /** Ventana de éxito estándar: "Perfil de empleado creado" / "actualizado". */
  protected exito(tipo: string, guardado: PerfilDetalle, filas: FilaResultado[]): ResultadoPerfil {
    return this.completando()
      ? { tipo: 'guardado', titulo: `Perfil de ${tipo} creado`, antes: 'El perfil de negocio de',
          titular: guardado.titular, despues: ' quedó completo y activo.', filas }
      : { tipo: 'guardado', titulo: `Perfil de ${tipo} actualizado`, antes: 'Se guardaron los cambios de',
          titular: guardado.titular, despues: '.', filas };
  }

  protected cerrarResultado(): void {
    const guardado = this.resultado()?.tipo === 'guardado';
    this.resultado.set(null);
    if (!guardado) return;
    if (this.completando()) {
      this.router.navigate(['/gestor/perfiles'], { queryParams: { tipo: this.perfil().tipo } });
    } else {
      this.router.navigate(['/gestor/perfiles', this.guardado?.idPerfil ?? this.perfil().idPerfil]);
    }
  }

  protected cancelar(): void {
    if (this.completando()) {
      this.router.navigate(['/gestor/perfiles'], { queryParams: { tipo: this.perfil().tipo } });
    } else {
      this.router.navigate(['/gestor/perfiles', this.perfil().idPerfil]);
    }
  }
}
