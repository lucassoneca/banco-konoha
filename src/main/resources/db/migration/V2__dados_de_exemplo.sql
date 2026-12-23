-- Clientes e valores fictícios para a demonstração.
INSERT INTO clientes (id, nome) VALUES (1, 'Aiko Tanaka'), (2, 'Davi Moreira'), (3, 'Helena Prado');
ALTER TABLE clientes ALTER COLUMN id RESTART WITH 4;

INSERT INTO contas (id, tipo, saldo, cliente_id) VALUES
    (1001, 'CORRENTE', 1830.00, 1), (1002, 'POUPANCA', 495.00, 1),
    (1003, 'CORRENTE', 420.00, 2), (1004, 'POUPANCA', 1980.00, 3);
ALTER TABLE contas ALTER COLUMN id RESTART WITH 1005;

INSERT INTO movimentacoes (conta_id, tipo, descricao, valor, saldo_depois, data_hora) VALUES
    (1001, 'DEPOSITO', 'Depósito', 2500.00, 2500.00, TIMESTAMP '2026-12-05 09:12:00'),
    (1001, 'SAQUE', 'Saque', -250.00, 2250.00, TIMESTAMP '2026-12-09 17:40:00'),
    (1001, 'TRANSFERENCIA_ENVIADA', 'Para Davi Moreira, conta 1003', -420.00, 1830.00, TIMESTAMP '2026-12-15 11:03:00'),
    (1002, 'DEPOSITO', 'Depósito', 500.00, 500.00, TIMESTAMP '2026-12-05 09:20:00'),
    (1002, 'IMPOSTO', 'Imposto de 1% sobre o depósito', -5.00, 495.00, TIMESTAMP '2026-12-05 09:20:00'),
    (1003, 'TRANSFERENCIA_RECEBIDA', 'De Aiko Tanaka, conta 1001', 420.00, 420.00, TIMESTAMP '2026-12-15 11:03:00'),
    (1004, 'DEPOSITO', 'Depósito', 2000.00, 2000.00, TIMESTAMP '2026-12-11 14:26:00'),
    (1004, 'IMPOSTO', 'Imposto de 1% sobre o depósito', -20.00, 1980.00, TIMESTAMP '2026-12-11 14:26:00');
