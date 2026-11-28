import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest';
import api from './api';
import { registrarSuscripcionPush, urlBase64ToUint8Array } from './push';

vi.mock('./api', () => ({
  default: {
    post: vi.fn()
  }
}));

describe('push', () => {
  let registro;
  let pushManager;

  beforeEach(() => {
    vi.clearAllMocks();
    vi.stubEnv('VITE_VAPID_PUBLIC_KEY', 'AQID');
    pushManager = {
      getSubscription: vi.fn().mockResolvedValue(null),
      subscribe: vi.fn().mockResolvedValue({
        toJSON: () => ({
          endpoint: 'https://push.example/1',
          keys: { p256dh: 'clave-p256dh', auth: 'secreto' }
        })
      })
    };
    registro = vi.fn().mockResolvedValue({ pushManager });
    Object.defineProperty(window, 'Notification', {
      configurable: true,
      value: { permission: 'default', requestPermission: vi.fn().mockResolvedValue('granted') }
    });
    Object.defineProperty(navigator, 'serviceWorker', {
      configurable: true,
      value: { register: registro, ready: Promise.resolve({}) }
    });
    window.PushManager = class {};
    api.post.mockResolvedValue({ data: { id: 7 } });
  });

  afterEach(() => {
    delete window.Notification;
    delete navigator.serviceWorker;
    delete window.PushManager;
    vi.unstubAllEnvs();
  });

  it('convierte la clave pública VAPID a bytes', () => {
    expect(Array.from(urlBase64ToUint8Array('AQID'))).toEqual([1, 2, 3]);
  });

  it('no hace nada sin clave pública VAPID', async () => {
    vi.stubEnv('VITE_VAPID_PUBLIC_KEY', '');

    const resultado = await registrarSuscripcionPush();

    expect(resultado).toBe('no-disponible');
    expect(registro).not.toHaveBeenCalled();
    expect(api.post).not.toHaveBeenCalled();
  });

  it('registra service worker, suscribe y persiste la suscripción', async () => {
    const resultado = await registrarSuscripcionPush();

    expect(resultado).toBe('granted');
    expect(window.Notification.requestPermission).toHaveBeenCalled();
    expect(registro).toHaveBeenCalledWith('/sw.js');
    expect(pushManager.subscribe).toHaveBeenCalledWith(expect.objectContaining({ userVisibleOnly: true }));
    expect(api.post).toHaveBeenCalledWith('/recordatorios/push-subscription', {
      endpoint: 'https://push.example/1',
      p256dh: 'clave-p256dh',
      auth: 'secreto'
    });
  });

  it('no registra nada cuando el permiso es denegado', async () => {
    window.Notification.permission = 'denied';

    const resultado = await registrarSuscripcionPush();

    expect(resultado).toBe('denied');
    expect(registro).not.toHaveBeenCalled();
    expect(api.post).not.toHaveBeenCalled();
  });

  it('reutiliza una suscripción existente', async () => {
    const existente = {
      toJSON: () => ({
        endpoint: 'https://push.example/existente',
        keys: { p256dh: 'clave', auth: 'auth' }
      })
    };
    pushManager.getSubscription.mockResolvedValue(existente);

    await registrarSuscripcionPush();

    expect(pushManager.subscribe).not.toHaveBeenCalled();
    expect(api.post).toHaveBeenCalledWith('/recordatorios/push-subscription', {
      endpoint: 'https://push.example/existente',
      p256dh: 'clave',
      auth: 'auth'
    });
  });
});
