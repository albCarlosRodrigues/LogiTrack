CREATE TABLE IF NOT EXISTS deliveries (
    order_id UUID PRIMARY KEY,
    courier_id BIGINT,
    cancelled BOOLEAN NOT NULL DEFAULT false,
    CHECK (cancelled OR courier_id IS NOT NULL)
);
CREATE INDEX IF NOT EXISTS deliveries_courier ON deliveries(courier_id);
