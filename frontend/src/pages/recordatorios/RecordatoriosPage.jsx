import { useCallback, useEffect, useState } from 'react';
import api, { extraerMensaje } from '../../services/api';
import { registrarSuscripcionPush } from '../../services/push';

const DIAS = [
  { valor: '1', etiqueta: 'Lun' },
  { valor: '2', etiqueta: 'Mar' },
  { valor: '3', etiqueta: 'Mié' },
  { valor: '4', etiqueta: 'Jue' },
  { valor: '5', etiqueta: 'Vie' },
  { valor: '6', etiqueta: 'Sáb' },
  { valor: '7', etiqueta: 'Dom' }
];

const FORMULARIO_INICIAL = {
  habitoId: '',
  mensaje: '',
  hora: '',
  dias: [],
  activo: true
};

export default function RecordatoriosPage() {
  const [habitos, setHabitos] = useState([]);
  const [recordatorios, setRecordatorios] = useState([]);
  const [historial, setHistorial] = useState([]);
  const [preferencias, setPreferencias] = useState({ notificaciones_activas: true, limite_diario: 5 });
  const [formulario, setFormulario] = useState(FORMULARIO_INICIAL);
  const [limite, setLimite] = useState(5);
  const [mensaje, setMensaje] = useState('');
  const [error, setError] = useState('');
  const [cargando, setCargando] = useState(true);
  const [permiso, setPermiso] = useState(null);

  const cargar = useCallback(async () => {
    const [lista, items, preferencia, historialResponse] = await Promise.all([
      api.get('/recordatorios'),
      api.get('/habitos'),
      api.get('/recordatorios/preferencias'),
      api.get('/recordatorios/historial')
    ]);
    setRecordatorios(lista.data);
    setHabitos(items.data);
    setPreferencias(preferencia.data);
    setLimite(preferencia.data.limite_diario);
    setHistorial(historialResponse.data);
  }, []);

  useEffect(() => {
    let activo = true;
    cargar()
      .catch((err) => {
        if (activo) {
          setError(extraerMensaje(err));
        }
      })
      .finally(() => {
        if (activo) {
          setCargando(false);
        }
      });
    return () => {
      activo = false;
    };
  }, [cargar]);

  useEffect(() => {
    if (typeof Notification === 'undefined' || Notification.permission !== 'granted') {
      return;
    }
    registrarSuscripcionPush()
      .then(setPermiso)
      .catch((err) => setError(extraerMensaje(err)));
  }, []);

  function alternarDia(valor) {
    setFormulario((actual) => ({
      ...actual,
      dias: actual.dias.includes(valor)
        ? actual.dias.filter((dia) => dia !== valor)
        : [...actual.dias, valor].sort()
    }));
  }

  async function guardarRecordatorio(evento) {
    evento.preventDefault();
    setMensaje('');
    setError('');
    if (formulario.dias.length === 0) {
      setError('Selecciona al menos un día.');
      return;
    }
    try {
      setPermiso(await registrarSuscripcionPush());
      await api.post('/recordatorios', {
        habito_id: Number(formulario.habitoId),
        mensaje: formulario.mensaje,
        hora: formulario.hora,
        dias_semana: formulario.dias.join(','),
        activo: formulario.activo
      });
      setFormulario(FORMULARIO_INICIAL);
      setMensaje('Recordatorio configurado correctamente.');
      await cargar();
    } catch (err) {
      setError(extraerMensaje(err));
    }
  }

  async function cambiarPreferencia(cambios) {
    setError('');
    try {
      const { data } = await api.put('/recordatorios/preferencias', cambios);
      setPreferencias(data);
      setLimite(data.limite_diario);
    } catch (err) {
      setError(extraerMensaje(err));
    }
  }

  async function guardarLimite() {
    await cambiarPreferencia({ limite_diario: Number(limite) });
  }

  async function cambiarEstadoHabito(habito) {
    setError('');
    try {
      const { data } = await api.patch(`/recordatorios/habitos/${habito.id}/estado`, {
        activa: !habito.notificaciones_activas
      });
      setHabitos((actuales) => actuales.map((item) =>
        item.id === habito.id ? { ...item, notificaciones_activas: data.activa } : item
      ));
    } catch (err) {
      setError(extraerMensaje(err));
    }
  }

  async function cambiarEstadoRecordatorio(recordatorio) {
    setError('');
    try {
      await api.patch(`/recordatorios/${recordatorio.id}/estado`, { activo: !recordatorio.activo });
      setRecordatorios((actuales) => actuales.map((item) =>
        item.id === recordatorio.id ? { ...item, activo: !item.activo } : item
      ));
    } catch (err) {
      setError(extraerMensaje(err));
    }
  }

  async function eliminarRecordatorio(id) {
    setError('');
    try {
      await api.delete(`/recordatorios/${id}`);
      setRecordatorios((actuales) => actuales.filter((item) => item.id !== id));
    } catch (err) {
      setError(extraerMensaje(err));
    }
  }

  return (
    <main>
      <h1>Recordatorios</h1>

      {mensaje && <p className="mensaje exito" role="status">{mensaje}</p>}
      {error && <p className="mensaje error" role="alert">{error}</p>}
      {cargando && <p>Cargando...</p>}

      <section className="panel">
        <h2>Preferencias de notificaciones</h2>
        <div className="acciones">
          <label>
            <input
              type="checkbox"
              checked={preferencias.notificaciones_activas}
              onChange={(evento) => cambiarPreferencia({ notificaciones_activas: evento.target.checked })}
            />
            Notificaciones activas
          </label>
          <label className="field">
            Límite diario
            <input
              type="number"
              min="1"
              max="10"
              value={limite}
              onChange={(evento) => setLimite(Number(evento.target.value))}
            />
          </label>
          <button type="button" className="secundario" onClick={guardarLimite}>Guardar límite</button>
        </div>
        {permiso && <p>Permiso de notificaciones: {permiso}</p>}
      </section>

      <section className="panel">
        <h2>Nuevo recordatorio</h2>
        <form onSubmit={guardarRecordatorio} className="grid">
          <label className="field">
            Hábito
            <select
              required
              value={formulario.habitoId}
              onChange={(evento) => setFormulario({ ...formulario, habitoId: evento.target.value })}
            >
              <option value="">Selecciona un hábito</option>
              {habitos.map((habito) => (
                <option key={habito.id} value={habito.id}>{habito.nombre}</option>
              ))}
            </select>
          </label>
          <label className="field">
            Mensaje
            <input
              required
              maxLength="140"
              value={formulario.mensaje}
              onChange={(evento) => setFormulario({ ...formulario, mensaje: evento.target.value })}
            />
          </label>
          <label className="field">
            Hora
            <input
              required
              type="time"
              value={formulario.hora}
              onChange={(evento) => setFormulario({ ...formulario, hora: evento.target.value })}
            />
          </label>
          <fieldset className="dias">
            <legend>Días de la semana</legend>
            {DIAS.map((dia) => (
              <label key={dia.valor}>
                <input
                  type="checkbox"
                  checked={formulario.dias.includes(dia.valor)}
                  onChange={() => alternarDia(dia.valor)}
                />
                {dia.etiqueta}
              </label>
            ))}
          </fieldset>
          <label>
            <input
              type="checkbox"
              checked={formulario.activo}
              onChange={(evento) => setFormulario({ ...formulario, activo: evento.target.checked })}
            />
            Activo
          </label>
          <button type="submit">Guardar recordatorio</button>
        </form>
      </section>

      <section className="panel">
        <h2>Mis recordatorios</h2>
        {recordatorios.length === 0 ? (
          <p>No hay recordatorios configurados.</p>
        ) : (
          <ul className="lista">
            {recordatorios.map((recordatorio) => (
              <li key={recordatorio.id}>
                <strong>{recordatorio.mensaje}</strong>
                <p>{recordatorio.hora} · Días: {recordatorio.dias_semana}</p>
                <div className="acciones">
                  <label>
                    <input
                      type="checkbox"
                      checked={recordatorio.activo}
                      onChange={() => cambiarEstadoRecordatorio(recordatorio)}
                    />
                    Activo
                  </label>
                  <button type="button" className="peligro" onClick={() => eliminarRecordatorio(recordatorio.id)}>
                    Eliminar
                  </button>
                </div>
              </li>
            ))}
          </ul>
        )}
      </section>

      <section className="panel">
        <h2>Notificaciones por hábito</h2>
        {habitos.length === 0 ? (
          <p>No hay hábitos disponibles.</p>
        ) : (
          <ul className="lista">
            {habitos.map((habito) => (
              <li key={habito.id}>
                <label>
                  <input
                    type="checkbox"
                    checked={habito.notificaciones_activas}
                    onChange={() => cambiarEstadoHabito(habito)}
                  />
                  {habito.nombre}
                </label>
              </li>
            ))}
          </ul>
        )}
      </section>

      <section className="panel">
        <h2>Historial de notificaciones</h2>
        {historial.length === 0 ? (
          <p>No hay notificaciones registradas.</p>
        ) : (
          <ul className="lista">
            {historial.map((entrada) => (
              <li key={entrada.id}>
                {entrada.estado} · {new Date(entrada.enviada_en).toLocaleString('es-CO')}
              </li>
            ))}
          </ul>
        )}
      </section>
    </main>
  );
}
