-- Capítulo 15: Evolução planejada (Política de Desconto por perfil + motivo de cancelamento)
-- Migração aditiva e idempotente: preserva compatibilidade com dados já gravados e permite rollback seguro.

ALTER TABLE venda
    ADD COLUMN IF NOT EXISTS subtotal_bruto NUMERIC(12, 2) NOT NULL DEFAULT 0.00;

ALTER TABLE venda
    ADD COLUMN IF NOT EXISTS valor_desconto NUMERIC(12, 2) NOT NULL DEFAULT 0.00;

ALTER TABLE venda
    ADD COLUMN IF NOT EXISTS motivo_cancelamento VARCHAR(255);

-- Migração de dados idempotente: garante que vendas gravadas na v0.x tenham subtotal_bruto consistente
UPDATE venda
SET subtotal_bruto = valor_total,
    valor_desconto = 0.00
WHERE subtotal_bruto = 0.00
  AND valor_total > 0.00;
