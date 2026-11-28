import api from './api';

export function urlBase64ToUint8Array(base64String) {
    const padding = '='.repeat((4 - (base64String.length % 4)) % 4);
    const base64 = (base64String + padding).replace(/-/g, '+').replace(/_/g, '/');
    const rawData = atob(base64);
    const outputArray = new Uint8Array(rawData.length);
    for (let i = 0; i < rawData.length; i += 1) {
        outputArray[i] = rawData.charCodeAt(i);
    }
    return outputArray;
}

export async function registrarSuscripcionPush() {
    const clavePublica = import.meta.env.VITE_VAPID_PUBLIC_KEY;
    if (!clavePublica || !('Notification' in window) || !('serviceWorker' in navigator)
        || !('PushManager' in window)) {
        return 'no-disponible';
    }

    let permiso = Notification.permission;
    if (permiso === 'default') {
        permiso = await Notification.requestPermission();
    }
    if (permiso !== 'granted') {
        return permiso;
    }

    const registro = await navigator.serviceWorker.register('/sw.js');
    await navigator.serviceWorker.ready;
    let suscripcion = await registro.pushManager.getSubscription();
    if (!suscripcion) {
        suscripcion = await registro.pushManager.subscribe({
            userVisibleOnly: true,
            applicationServerKey: urlBase64ToUint8Array(clavePublica)
        });
    }
    const datos = suscripcion.toJSON();
    await api.post('/recordatorios/push-subscription', {
        endpoint: datos.endpoint,
        p256dh: datos.keys.p256dh,
        auth: datos.keys.auth
    });
    return 'granted';
}
