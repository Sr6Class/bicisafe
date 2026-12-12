/** View types for the ADMIN panel (Sprint 4). */

export interface Parametro {
  clave: string;
  valor: string;
  descripcion: string;
}

export interface CambioParametro {
  id: string;
  clave: string;
  valorAnterior: string | null;
  valorNuevo: string;
  usuarioNombre: string | null;
  fechaCambio: string;
}

export interface Categoria {
  codigo: string;
  nombre: string;
  icono: string | null;
  vigenciaMinutos: number;
  activa: boolean;
}

export interface DatosCategoria {
  codigo: string;
  nombre: string;
  icono: string | null;
  vigenciaMinutos: number;
  activa: boolean;
}

export interface EstadisticasIncidentes {
  total: number;
  porDistrito: Record<string, number>;
  porCategoria: Record<string, number>;
  porEstado: Record<string, number>;
  desde: string;
  hasta: string;
}

export interface EstadisticasUsuarios {
  total: number;
  porRol: Record<string, number>;
  porEstado: Record<string, number>;
}
