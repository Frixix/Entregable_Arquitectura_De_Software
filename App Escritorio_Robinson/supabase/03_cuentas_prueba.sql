-- SIRCD: cuentas de prueba para la app de escritorio (admin / admin y user / user).
-- Se puede ejecutar varias veces. No la uses en una base con datos reales.

insert into usuarios (tipo_usuario, codigo_usuario, nombre_completo, correo, password_hash) values
  ('ADMINISTRADOR', 'admin', 'Administrador de Prueba', 'admin.prueba@sircd.local',
   extensions.crypt('admin', extensions.gen_salt('bf', 10))),
  ('USUARIO', 'user', 'Usuario de Prueba', 'user.prueba@sircd.local',
   extensions.crypt('user', extensions.gen_salt('bf', 10)))
on conflict (lower(codigo_usuario)) do update
  set password_hash = excluded.password_hash,
      tipo_usuario  = excluded.tipo_usuario,
      activo        = 1;
