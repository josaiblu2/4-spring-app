insert into app.users (id, fullname, password, email, role, created_at, updated_at) values
(1, 'Admin Principal', '{bcrypt}$2a$10$sAN9CQTZf0jMpD/b43WQE.u4WlMkopCeEdzRnUecwtAaNRqlo/Tc.', 'admin@example.com', 'ADMIN', current_timestamp, current_timestamp),
(2, 'Andres Usuario', '{bcrypt}$2a$10$sAN9CQTZf0jMpD/b43WQE.u4WlMkopCeEdzRnUecwtAaNRqlo/Tc.', 'andres@example.com', 'USER', current_timestamp, current_timestamp),
(3, 'Maria Usuario', '{bcrypt}$2a$10$sAN9CQTZf0jMpD/b43WQE.u4WlMkopCeEdzRnUecwtAaNRqlo/Tc.', 'maria@example.com', 'USER', current_timestamp, current_timestamp)
on conflict (email) do nothing;

insert into app.transactions (id, description, type, amount, transaction_date, user_id, created_at, updated_at) values
(1, 'Pago de nomina', 'INCOME', 18500.00, '2026-06-01', 2, current_timestamp, current_timestamp),
(2, 'Venta de producto', 'INCOME', 2450.75, '2026-06-02', 2, current_timestamp, current_timestamp),
(3, 'Servicio de consultoria', 'INCOME', 7200.00, '2026-06-04', 2, current_timestamp, current_timestamp),
(4, 'Reembolso de viaticos', 'INCOME', 980.50, '2026-06-06', 2, current_timestamp, current_timestamp),
(5, 'Intereses bancarios', 'INCOME', 125.30, '2026-06-08', 2, current_timestamp, current_timestamp),
(6, 'Renta mensual', 'EXPENSE', 8500.00, '2026-06-01', 2, current_timestamp, current_timestamp),
(7, 'Supermercado', 'EXPENSE', 1640.25, '2026-06-03', 2, current_timestamp, current_timestamp),
(8, 'Gasolina', 'EXPENSE', 920.00, '2026-06-05', 2, current_timestamp, current_timestamp),
(9, 'Internet hogar', 'EXPENSE', 599.00, '2026-06-06', 2, current_timestamp, current_timestamp),
(10, 'Electricidad', 'EXPENSE', 740.80, '2026-06-07', 2, current_timestamp, current_timestamp),
(11, 'Agua potable', 'EXPENSE', 310.00, '2026-06-08', 2, current_timestamp, current_timestamp),
(12, 'Telefono movil', 'EXPENSE', 449.00, '2026-06-09', 2, current_timestamp, current_timestamp),
(13, 'Cena familiar', 'EXPENSE', 890.60, '2026-06-10', 2, current_timestamp, current_timestamp),
(14, 'Suscripcion streaming', 'EXPENSE', 219.00, '2026-06-11', 2, current_timestamp, current_timestamp),
(15, 'Compra de libros', 'EXPENSE', 560.40, '2026-06-12', 2, current_timestamp, current_timestamp),
(16, 'Mantenimiento auto', 'EXPENSE', 2300.00, '2026-06-13', 2, current_timestamp, current_timestamp),
(17, 'Curso en linea', 'EXPENSE', 1299.00, '2026-06-14', 2, current_timestamp, current_timestamp),
(18, 'Freelance diseno', 'INCOME', 3600.00, '2026-06-15', 2, current_timestamp, current_timestamp),
(19, 'Medicinas', 'EXPENSE', 675.90, '2026-06-16', 2, current_timestamp, current_timestamp),
(20, 'Bono de productividad', 'INCOME', 5000.00, '2026-06-18', 2, current_timestamp, current_timestamp),
(21, 'Nomina secundaria', 'INCOME', 12000.00, '2026-06-03', 3, current_timestamp, current_timestamp),
(22, 'Despensa familiar', 'EXPENSE', 2100.00, '2026-06-05', 3, current_timestamp, current_timestamp)
on conflict (id) do nothing;

select setval(pg_get_serial_sequence('app.users', 'id'), coalesce((select max(id) from app.users), 1), true);
select setval(pg_get_serial_sequence('app.transactions', 'id'), coalesce((select max(id) from app.transactions), 1), true);
