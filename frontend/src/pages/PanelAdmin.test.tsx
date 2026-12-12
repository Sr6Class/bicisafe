import { render, screen, fireEvent, waitFor } from '@testing-library/react';
import { describe, it, expect, vi, beforeEach } from 'vitest';
import { PanelAdmin, GraficoBarras } from './PanelAdmin';
import * as adminService from '../services/admin';

vi.mock('../services/admin', () => ({
  listarParametros: vi.fn(),
  historialParametros: vi.fn(),
  listarCategorias: vi.fn(),
  crearCategoria: vi.fn(),
  actualizarCategoria: vi.fn(),
  actualizarParametro: vi.fn(),
  estadisticasIncidentes: vi.fn(),
  estadisticasUsuarios: vi.fn(),
}));

vi.mock('../hooks/useSesion', () => ({
  useSesion: () => ({ token: 'jwt-admin', usuario: { rol: 'ADMIN' } }),
}));

describe('PanelAdmin (Sprint 4)', () => {
  beforeEach(() => {
    vi.clearAllMocks();
    vi.mocked(adminService.listarParametros).mockResolvedValue([
      { clave: 'votos_requeridos', valor: '3', descripcion: 'Umbral de confirmación' },
    ] as never);
    vi.mocked(adminService.historialParametros).mockResolvedValue([] as never);
    vi.mocked(adminService.listarCategorias).mockResolvedValue([
      { codigo: 'BACHE', nombre: 'Bache', icono: 'pothole', vigenciaMinutos: 120, activa: true },
    ] as never);
    vi.mocked(adminService.estadisticasIncidentes).mockResolvedValue({
      total: 3,
      porDistrito: { MIRAFLORES: 2, RIMAC: 1 },
      porCategoria: { BACHE: 3 },
      porEstado: { CONFIRMADO: 2, PENDIENTE: 1 },
      desde: '2026-01-01T00:00:00.000Z',
      hasta: '2026-01-31T23:59:59.999Z',
    } as never);
    vi.mocked(adminService.estadisticasUsuarios).mockResolvedValue({
      total: 5, porRol: { ADMIN: 1, CICLISTA: 4 }, porEstado: { ACTIVO: 5 },
    } as never);
  });

  it('muestra las tres pestañas y carga parámetros por defecto', async () => {
    render(<PanelAdmin onVolverAlMapa={vi.fn()} />);

    expect(screen.getByText('Panel de administración')).toBeTruthy();
    await waitFor(() => expect(screen.getByText('Umbrales vigentes')).toBeTruthy());
    expect(screen.getByText('votos_requeridos')).toBeTruthy();
    expect(screen.getByRole('button', { name: 'Categorías' })).toBeTruthy();
    expect(screen.getByRole('button', { name: 'Estadísticas' })).toBeTruthy();
  });

  it('permite cambiar el valor de un parámetro en caliente', async () => {
    render(<PanelAdmin onVolverAlMapa={vi.fn()} />);
    await waitFor(() => expect(screen.getByLabelText('Valor de votos_requeridos')).toBeTruthy());

    fireEvent.change(screen.getByLabelText('Valor de votos_requeridos'), { target: { value: '4' } });
    fireEvent.click(screen.getByRole('button', { name: 'Guardar' }));

    await waitFor(() => expect(adminService.actualizarParametro)
      .toHaveBeenCalledWith('votos_requeridos', '4', 'jwt-admin'));
  });

  it('muestra el catálogo de categorías y permite desactivar una', async () => {
    render(<PanelAdmin onVolverAlMapa={vi.fn()} />);
    fireEvent.click(screen.getByRole('button', { name: 'Categorías' }));

    await waitFor(() => expect(screen.getByText('Catálogo de categorías')).toBeTruthy());
    expect(screen.getByText('BACHE')).toBeTruthy();
    fireEvent.click(screen.getByLabelText('Activa BACHE'));
    fireEvent.click(screen.getByRole('button', { name: 'Guardar' }));

    await waitFor(() => expect(adminService.actualizarCategoria).toHaveBeenCalled());
  });

  it('muestra tabla y gráfico de barras con filtro de fechas', async () => {
    render(<PanelAdmin onVolverAlMapa={vi.fn()} />);
    fireEvent.click(screen.getByRole('button', { name: 'Estadísticas' }));

    await waitFor(() => expect(screen.getByText('Distribución de incidentes')).toBeTruthy());
    expect(screen.getByRole('img', { name: 'Gráfico de barras' })).toBeTruthy();
    expect(screen.getByText('3 incidentes')).toBeTruthy();
    expect(screen.getByText('ADMIN')).toBeTruthy();

    fireEvent.change(screen.getByLabelText('Agrupar por'), { target: { value: 'porEstado' } });
    expect(screen.getByText('CONFIRMADO: 2 · PENDIENTE: 1')).toBeTruthy();
  });

  it('renderiza el gráfico de barras sin datos', () => {
    render(<GraficoBarras datos={{}} />);
    expect(screen.getByText('Sin datos en el rango seleccionado.')).toBeTruthy();
  });
});
