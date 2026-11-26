const database = db.getSiblingDB(process.env.MONGODB_DB || 'activaapp');

const categorias = [
  {
    id_categoria: 'alimentacion',
    nombre: 'Alimentación',
    descripcion: 'Hábitos de alimentación saludable',
    icono_url: null,
    orden: 1,
    activo: true,
    total_contenidos: 2
  },
  {
    id_categoria: 'actividad_fisica',
    nombre: 'Actividad Física',
    descripcion: 'Movimiento y actividad física durante el día',
    icono_url: null,
    orden: 2,
    activo: true,
    total_contenidos: 2
  },
  {
    id_categoria: 'descanso',
    nombre: 'Descanso',
    descripcion: 'Sueño y recuperación',
    icono_url: null,
    orden: 3,
    activo: true,
    total_contenidos: 1
  },
  {
    id_categoria: 'habitos_estudio',
    nombre: 'Hábitos de estudio',
    descripcion: 'Rutinas y métodos para organizar el estudio',
    icono_url: null,
    orden: 4,
    activo: true,
    total_contenidos: 1
  }
];

const microcontenidos = [
  {
    id_contenido: 'con-001',
    titulo: 'Hidratación durante el estudio',
    cuerpo: 'Tomar agua de forma regular ayuda a mantener la concentración. Ten una botella a mano y bebe pequeños sorbos durante la sesión de estudio.',
    tipo: 'tip',
    categoria_id: 'alimentacion',
    categoria_nombre: 'Alimentación',
    fuente: 'OMS',
    activo: true,
    visible_estudiantes: true,
    publicado_en: ISODate('2026-11-06T08:00:00Z'),
    tags: ['hidratacion', 'concentracion'],
    url_media: null
  },
  {
    id_contenido: 'con-002',
    titulo: 'Rutina de merienda saludable',
    cuerpo: 'Prepara una merienda con fruta, yogur natural y un puñado de frutos secos. Evita azúcares añadidos para mantener energía estable.',
    tipo: 'rutina',
    categoria_id: 'alimentacion',
    categoria_nombre: 'Alimentación',
    fuente: 'MinSalud',
    activo: true,
    visible_estudiantes: true,
    publicado_en: ISODate('2026-11-05T08:00:00Z'),
    tags: ['merienda', 'energia'],
    url_media: null
  },
  {
    id_contenido: 'con-003',
    titulo: 'Pausa activa de cinco minutos',
    cuerpo: 'Levántate, estira hombros y cuello, camina unos pasos y respira profundo. Repite cada cincuenta minutos de estudio.',
    tipo: 'rutina',
    categoria_id: 'actividad_fisica',
    categoria_nombre: 'Actividad Física',
    fuente: 'OMS',
    activo: true,
    visible_estudiantes: true,
    publicado_en: ISODate('2026-11-04T08:00:00Z'),
    tags: ['pausa', 'estiramientos'],
    url_media: null
  },
  {
    id_contenido: 'con-004',
    titulo: 'Caminar también es ejercicio',
    cuerpo: 'Una caminata breve después de las comidas mejora la circulación y ayuda a despejar la mente sin necesidad de equipamiento especial.',
    tipo: 'tip',
    categoria_id: 'actividad_fisica',
    categoria_nombre: 'Actividad Física',
    fuente: 'MinSalud',
    activo: true,
    visible_estudiantes: true,
    publicado_en: ISODate('2026-11-03T08:00:00Z'),
    tags: ['caminata', 'circulacion'],
    url_media: null
  },
  {
    id_contenido: 'con-005',
    titulo: 'Prepara tu descanso',
    cuerpo: 'Mantén un horario regular para dormir, reduce pantallas antes de acostarte y conserva la habitación fresca y silenciosa.',
    tipo: 'tip',
    categoria_id: 'descanso',
    categoria_nombre: 'Descanso',
    fuente: 'OMS',
    activo: true,
    visible_estudiantes: true,
    publicado_en: ISODate('2026-11-02T08:00:00Z'),
    tags: ['sueno', 'rutina'],
    url_media: null
  },
  {
    id_contenido: 'con-006',
    titulo: 'Constancia en el estudio',
    cuerpo: 'Repasar un tema cada día es más efectivo que estudiar mucho una sola vez. Mantén una rutina corta y constante.',
    tipo: 'frase',
    categoria_id: 'habitos_estudio',
    categoria_nombre: 'Hábitos de estudio',
    fuente: null,
    activo: true,
    visible_estudiantes: true,
    publicado_en: ISODate('2026-11-01T08:00:00Z'),
    tags: ['constancia', 'repaso'],
    url_media: null
  }
];

for (const categoria of categorias) {
  database.categorias.updateOne(
    { id_categoria: categoria.id_categoria },
    { $setOnInsert: categoria },
    { upsert: true }
  );
}

for (const contenido of microcontenidos) {
  database.microcontenidos.updateOne(
    { id_contenido: contenido.id_contenido },
    { $setOnInsert: contenido },
    { upsert: true }
  );
}

print(`Seed aplicado: ${categorias.length} categorías y ${microcontenidos.length} microcontenidos.`);
