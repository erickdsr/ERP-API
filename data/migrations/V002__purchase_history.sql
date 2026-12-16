BEGIN;
LOCK TABLE purchases, stock_movements IN ACCESS EXCLUSIVE MODE;
ALTER TABLE stock_movements ADD COLUMN purchase_id integer;
ALTER TABLE stock_movements ADD CONSTRAINT fk_stock_movements_purchase
    FOREIGN KEY (purchase_id) REFERENCES purchases(id);
CREATE INDEX ix_stock_movements_purchase ON stock_movements(purchase_id);
UPDATE stock_movements m SET purchase_id = p.id
FROM purchases p
WHERE m.type = 'ENTRADA' AND m.reason = 'Compra #' || p.id || ' recebida'
  AND EXISTS (SELECT 1 FROM purchase_items i WHERE i.purchase_id = p.id
              AND i.product_id = m.product_id AND i.quantity = m.quantity);
DO $migration$
BEGIN
    IF EXISTS (SELECT 1 FROM stock_movements WHERE purchase_id IS NULL AND reason ILIKE '%compra%') THEN
        RAISE EXCEPTION 'Review unmatched historical purchase movements';
    END IF;
END
$migration$;
COMMIT;
