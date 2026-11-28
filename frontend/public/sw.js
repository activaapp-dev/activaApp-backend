self.addEventListener('push', evento => {
    let datos = {};
    try {
        datos = evento.data ? evento.data.json() : {};
    } catch (error) {
        datos = {title: 'ActivaApp', body: evento.data ? evento.data.text() : ''};
    }

    const titulo = datos.title || 'Recordatorio ActivaApp';
    const cuerpo = datos.body || '';
    const url = datos.habito_id ? `/recordatorios?habito_id=${datos.habito_id}` : '/recordatorios';

    evento.waitUntil(self.registration.showNotification(titulo, {
        body: cuerpo,
        tag: `recordatorio-${datos.habito_id || 'general'}`,
        data: {url}
    }));
});

self.addEventListener('notificationclick', evento => {
    evento.notification.close();
    const url = new URL(evento.notification.data?.url || '/recordatorios', self.location.origin).pathname
        + (new URL(evento.notification.data?.url || '/recordatorios', self.location.origin).search || '');

    evento.waitUntil(clients.matchAll({type: 'window', includeUncontrolled: true}).then(ventanas => {
        const existente = ventanas.find(ventana => new URL(ventana.url).pathname + new URL(ventana.url).search === url);
        if (existente) {
            return existente.focus();
        }
        return clients.openWindow(url);
    }));
});
