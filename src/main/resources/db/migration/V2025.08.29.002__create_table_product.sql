CREATE TABLE IF NOT EXISTS ordering.orders
(
    id          varchar(36)  NOT NULL,
    id_account  varchar(36)  NOT NULL,
    date        timestamp    NOT NULL,
    total       numeric(12,2) NOT NULL,
    CONSTRAINT orders_pkey PRIMARY KEY (id)
);

CREATE TABLE IF NOT EXISTS ordering.order_item
(
    id          varchar(36)   NOT NULL,
    id_order    varchar(36)   NOT NULL,
    id_product  varchar(36)   NOT NULL,
    quantity    integer       NOT NULL,
    total       numeric(12,2) NOT NULL,
    CONSTRAINT order_item_pkey PRIMARY KEY (id),
    CONSTRAINT order_item_order_fk
        FOREIGN KEY (id_order) REFERENCES ordering.orders(id) ON DELETE CASCADE,
    CONSTRAINT order_item_quantity_chk CHECK (quantity > 0),
    CONSTRAINT order_item_total_chk CHECK (total >= 0)
);

CREATE INDEX IF NOT EXISTS idx_orders_account_date
    ON ordering.orders (id_account, date);

CREATE INDEX IF NOT EXISTS idx_order_item_order
    ON ordering.order_item (id_order);
