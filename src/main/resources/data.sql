insert into users (fullname, password, email, role, created_at, updated_at) values
('Admin Principal', '{bcrypt}$2a$10$sAN9CQTZf0jMpD/b43WQE.u4WlMkopCeEdzRnUecwtAaNRqlo/Tc.', 'admin@example.com', 'ADMIN', current_timestamp, current_timestamp),
('Andres Usuario', '{bcrypt}$2a$10$sAN9CQTZf0jMpD/b43WQE.u4WlMkopCeEdzRnUecwtAaNRqlo/Tc.', 'andres@example.com', 'USER', current_timestamp, current_timestamp),
('Maria Usuario', '{bcrypt}$2a$10$sAN9CQTZf0jMpD/b43WQE.u4WlMkopCeEdzRnUecwtAaNRqlo/Tc.', 'maria@example.com', 'USER', current_timestamp, current_timestamp);

insert into transactions (description, type, amount, transaction_date, user_id, created_at, updated_at) values
('Pago de nomina', 'INCOME', 18500.00, '2026-06-01', 2, current_timestamp, current_timestamp),
('Venta de producto', 'INCOME', 2450.75, '2026-06-02', 2, current_timestamp, current_timestamp),
('Servicio de consultoria', 'INCOME', 7200.00, '2026-06-04', 2, current_timestamp, current_timestamp),
('Reembolso de viaticos', 'INCOME', 980.50, '2026-06-06', 2, current_timestamp, current_timestamp),
('Intereses bancarios', 'INCOME', 125.30, '2026-06-08', 2, current_timestamp, current_timestamp),
('Renta mensual', 'EXPENSE', 8500.00, '2026-06-01', 2, current_timestamp, current_timestamp),
('Supermercado', 'EXPENSE', 1640.25, '2026-06-03', 2, current_timestamp, current_timestamp),
('Gasolina', 'EXPENSE', 920.00, '2026-06-05', 2, current_timestamp, current_timestamp),
('Internet hogar', 'EXPENSE', 599.00, '2026-06-06', 2, current_timestamp, current_timestamp),
('Electricidad', 'EXPENSE', 740.80, '2026-06-07', 2, current_timestamp, current_timestamp),
('Agua potable', 'EXPENSE', 310.00, '2026-06-08', 2, current_timestamp, current_timestamp),
('Telefono movil', 'EXPENSE', 449.00, '2026-06-09', 2, current_timestamp, current_timestamp),
('Cena familiar', 'EXPENSE', 890.60, '2026-06-10', 2, current_timestamp, current_timestamp),
('Suscripcion streaming', 'EXPENSE', 219.00, '2026-06-11', 2, current_timestamp, current_timestamp),
('Compra de libros', 'EXPENSE', 560.40, '2026-06-12', 2, current_timestamp, current_timestamp),
('Mantenimiento auto', 'EXPENSE', 2300.00, '2026-06-13', 2, current_timestamp, current_timestamp),
('Curso en linea', 'EXPENSE', 1299.00, '2026-06-14', 2, current_timestamp, current_timestamp),
('Freelance diseno', 'INCOME', 3600.00, '2026-06-15', 2, current_timestamp, current_timestamp),
('Medicinas', 'EXPENSE', 675.90, '2026-06-16', 2, current_timestamp, current_timestamp),
('Bono de productividad', 'INCOME', 5000.00, '2026-06-18', 2, current_timestamp, current_timestamp),
('Nomina secundaria', 'INCOME', 12000.00, '2026-06-03', 3, current_timestamp, current_timestamp),
('Despensa familiar', 'EXPENSE', 2100.00, '2026-06-05', 3, current_timestamp, current_timestamp);
