-- SIRCD: lo que necesitan la web y la app móvil en Supabase.
-- Ejecutar después de 01_esquema.sql. Se puede repetir sin problema.

-- Impide dos reservas activas de la misma cancha, horario y fecha, sin importar
-- desde qué aplicación lleguen (escritorio, web o móvil).
create unique index if not exists uq_reservas_activas
  on reservas (id_cancha, id_horario, fecha_reserva)
  where estado in ('PENDIENTE', 'CONFIRMADA', 'MODIFICADA');

-- Sesiones de la web y del móvil. Se guarda la huella del id, no el id.
create table if not exists sesiones_web (
  id_sesion varchar(64) primary key,
  datos     text not null,
  vence_en  timestamptz not null
);
create index if not exists idx_sesiones_vence on sesiones_web (vence_en);
alter table sesiones_web enable row level security;
