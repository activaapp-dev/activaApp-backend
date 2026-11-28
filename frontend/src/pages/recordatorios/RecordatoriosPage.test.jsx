import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest';
import { fireEvent, render, screen, waitFor } from '@testing-library/react';
import api from '../../services/api';
import { registrarSuscripcionPush } from '../../services/push';
import RecordatoriosPage from './RecordatoriosPage';

vi.mock('../../services/api', () => ({
  default: {
    get: vi.fn(),
    post: vi.fn(),
    put: vi.fn(),
    patch: vi.fn(),
    delete: vi.fn()
  },
  extraerMensaje: (error) => error.response?.data?.message || 'Ocurrió un error inesperado. Intenta nuevamente.'
}));

vi.mock('../../services/push', () => ({
  registrarSuscripcionPush: vi.fn()
}));

describe('RecordatoriosPage', () => {
  beforeEach(() => {
    vi.clearAllMocks();
    global.Notification = { permission: 'default', requestPermission: vi.fn().mockResolvedValue('granted') };
    registrarSuscripcionPush.mockResolvedValue('granted');
    api.get.mockImplementation((url) => {
      if (url === '/recordatorios') {
        return Promise.resolve({
          data: [{ id: 1, habito_id: 10, mensaje: 'Hora de leer', hora: '08:30', dias_semana: '1,3', activo: true }]
        });
      }
      if (url === '/habitos') {
        return Promise.resolve({ data: [{ id: 10, nombre: 'Leer', notificaciones_activas: true }] });
      }
      if (url === '/recordatorios/preferencias') {
        return Promise.resolve({ data: { notificaciones_activas: true, limite_diario: 5 } });
      }
      return Promise.resolve({ data: [] });
    });
    api.put.mockResolvedValue({ data: { notificaciones_activas: true, limite_diario: 5 } });
    api.patch.mockResolvedValue({ data: { habito_id: 10, activa: false } });
    api.post.mockResolvedValue({ data: {} });
  });

  afterEach(() => {
    delete global.Notification;
  });

  it('muestra formulario, toggles y límite', async () => {
    render(<RecordatoriosPage />);

    const toggleHabito = await screen.findByRole('checkbox', { name: 'Leer' });
    expect(toggleHabito).toBeChecked();
    expect(screen.getByLabelText('Hábito')).toBeInTheDocument();
    expect(screen.getByLabelText('Mensaje')).toBeInTheDocument();
    expect(screen.getByLabelText('Hora')).toBeInTheDocument();
    expect(screen.getByLabelText('Límite diario')).toHaveValue(5);
    expect(screen.getByRole('checkbox', { name: 'Leer' })).toBeChecked();
  });

  it('valida que se seleccione al menos un día', async () => {
    render(<RecordatoriosPage />);
    await screen.findByRole('checkbox', { name: 'Leer' });

    fireEvent.change(screen.getByLabelText('Hábito'), { target: { value: '10' } });
    fireEvent.change(screen.getByLabelText('Mensaje'), { target: { value: 'Hora de leer' } });
    fireEvent.change(screen.getByLabelText('Hora'), { target: { value: '08:30' } });
    fireEvent.submit(screen.getByRole('button', { name: 'Guardar recordatorio' }).closest('form'));

    expect(await screen.findByRole('alert')).toHaveTextContent('Selecciona al menos un día.');
    expect(api.post).not.toHaveBeenCalled();
  });

  it('guarda recordatorio registra la suscripción push y muestra confirmación', async () => {
    render(<RecordatoriosPage />);
    await screen.findByRole('checkbox', { name: 'Leer' });

    fireEvent.change(screen.getByLabelText('Hábito'), { target: { value: '10' } });
    fireEvent.change(screen.getByLabelText('Mensaje'), { target: { value: 'Hora de leer' } });
    fireEvent.change(screen.getByLabelText('Hora'), { target: { value: '08:30' } });
    fireEvent.click(screen.getByRole('checkbox', { name: 'Lun' }));
    fireEvent.submit(screen.getByRole('button', { name: 'Guardar recordatorio' }).closest('form'));

    expect(await screen.findByRole('status')).toHaveTextContent('Recordatorio configurado correctamente.');
    expect(registrarSuscripcionPush).toHaveBeenCalled();
    expect(api.post).toHaveBeenCalledWith('/recordatorios', {
      habito_id: 10,
      mensaje: 'Hora de leer',
      hora: '08:30',
      dias_semana: '1',
      activo: true
    });
  });

  it('configura el límite diario', async () => {
    render(<RecordatoriosPage />);
    await screen.findByRole('checkbox', { name: 'Leer' });

    fireEvent.change(screen.getByLabelText('Límite diario'), { target: { value: '8' } });
    fireEvent.click(screen.getByRole('button', { name: 'Guardar límite' }));

    await waitFor(() => expect(api.put).toHaveBeenCalledWith('/recordatorios/preferencias', { limite_diario: 8 }));
  });

  it('cambia notificaciones por hábito y por recordatorio', async () => {
    render(<RecordatoriosPage />);
    await screen.findByText('Hora de leer');

    fireEvent.click(screen.getByRole('checkbox', { name: 'Leer' }));
    await waitFor(() => expect(api.patch).toHaveBeenCalledWith('/recordatorios/habitos/10/estado', { activa: false }));

    fireEvent.click(screen.getAllByLabelText('Activo')[1]);
    await waitFor(() => expect(api.patch).toHaveBeenCalledWith('/recordatorios/1/estado', { activo: false }));
  });
});
