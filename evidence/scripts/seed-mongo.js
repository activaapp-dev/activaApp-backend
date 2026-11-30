db = db.getSiblingDB("activaapp_db");

const categorias = [
  { id_categoria: "alimentacion", nombre: "Alimentación", descripcion: "Hábitos de alimentación saludable", icono_url: null, orden: 1, activo: true, total_contenidos: 2 },
  { id_categoria: "ejercicio", nombre: "Ejercicio", descripcion: "Actividad física y movimiento", icono_url: null, orden: 2, activo: true, total_contenidos: 2 },
  { id_categoria: "sueno", nombre: "Sueño", descripcion: "Descanso y recuperación", icono_url: null, orden: 3, activo: true, total_contenidos: 2 },
  { id_categoria: "estudio", nombre: "Estudio", descripcion: "Técnicas de aprendizaje", icono_url: null, orden: 4, activo: true, total_contenidos: 2 },
  { id_categoria: "bienestar", nombre: "Bienestar", descripcion: "Salud mental y emocional", icono_url: null, orden: 5, activo: true, total_contenidos: 2 },
  { id_categoria: "finanzas", nombre: "Finanzas", descripcion: "Hábitos financieros", icono_url: null, orden: 6, activo: false, total_contenidos: 2 }
];

categorias.forEach(function (c) {
  db.categorias.updateOne({ id_categoria: c.id_categoria }, { $set: c }, { upsert: true });
});

const tipos = ["tip", "rutina", "frase"];
const categoriasIds = categorias.map(function (c) { return c.id_categoria; });
for (let i = 1; i <= 12; i++) {
  const categoria = categoriasIds[(i - 1) % categoriasIds.length];
  const doc = {
    _id: new ObjectId((i.toString(16).padStart(24, "0"))),
    id_contenido: "contenido-" + String(i).padStart(4, "0"),
    titulo: "Microcontenido " + String(i).padStart(2, "0"),
    cuerpo: "Texto de prueba para el microcontenido " + i + " sobre " + categoria,
    tipo: tipos[(i - 1) % tipos.length],
    categoria_id: categoria,
    categoria: categoria,
    categoria_nombre: categorias.find(function (c) { return c.id_categoria === categoria; }).nombre,
    fuente: "Seed local",
    activo: i % 6 !== 0,
    visible_estudiantes: i % 5 !== 0,
    publicado_en: new Date(Date.UTC(2026, 10, i)),
    creado_en: new Date(Date.UTC(2026, 10, i)),
    tags: [categoria, "seed"],
    url_media: null
  };
  db.microcontenidos.updateOne({ id_contenido: doc.id_contenido }, { $set: doc }, { upsert: true });
}

db.categorias.createIndex({ id_categoria: 1 }, { unique: true, name: "ux_categorias_id" });
db.categorias.createIndex({ activo: 1, orden: 1 }, { name: "ix_categorias_activo_orden" });
db.microcontenidos.createIndex({ activo: 1, visible_estudiantes: 1, categoria_id: 1, publicado_en: -1 }, { name: "ix_micro_categoria_publicado" });
db.microcontenidos.createIndex({ activo: 1, visible_estudiantes: 1, tipo: 1, publicado_en: -1 }, { name: "ix_micro_tipo_publicado" });
db.microcontenidos.createIndex({ activo: 1, visible_estudiantes: 1, categoria: 1, creado_en: -1 }, { name: "ix_micro_app_categoria" });
db.microcontenidos.createIndex({ activo: 1, visible_estudiantes: 1, tipo: 1, creado_en: -1 }, { name: "ix_micro_app_tipo" });
db.microcontenidos.createIndex({ titulo: "text", cuerpo: "text" }, { name: "ix_micro_texto" });

printjson({
  base: db.getName(),
  categorias: db.categorias.countDocuments({}),
  microcontenidos: db.microcontenidos.countDocuments({}),
  indices_categorias: db.categorias.getIndexes().map(function (i) { return i.name; }),
  indices_microcontenidos: db.microcontenidos.getIndexes().map(function (i) { return i.name; })
});
