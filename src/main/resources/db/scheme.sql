CREATE TABLE IF NOT EXISTS regions (
                                       id SERIAL PRIMARY KEY,
                                       name VARCHAR(100) NOT NULL UNIQUE
    );


CREATE TABLE IF NOT EXISTS countries (
                                         id SERIAL PRIMARY KEY,
                                         name VARCHAR(100) NOT NULL,
    region_id INTEGER NOT NULL,

    CONSTRAINT fk_country_region
    FOREIGN KEY (region_id)
    REFERENCES regions(id),

    CONSTRAINT uq_country_region
    UNIQUE (name, region_id)
    );


CREATE TABLE IF NOT EXISTS item_types (
                                          id SERIAL PRIMARY KEY,
                                          name VARCHAR(100) NOT NULL UNIQUE
    );


CREATE TABLE IF NOT EXISTS sales_channels (
                                              id SERIAL PRIMARY KEY,
                                              name VARCHAR(50) NOT NULL UNIQUE
    );


CREATE TABLE IF NOT EXISTS priorities (
                                          id SERIAL PRIMARY KEY,
                                          name VARCHAR(10) NOT NULL UNIQUE
    );


CREATE TABLE IF NOT EXISTS sales (
                                     id SERIAL PRIMARY KEY,

                                     country_id INTEGER NOT NULL,
                                     item_type_id INTEGER NOT NULL,
                                     channel_id INTEGER NOT NULL,
                                     priority_id INTEGER NOT NULL,

                                     order_date DATE NOT NULL,
                                     units_sold INTEGER NOT NULL,
                                     total_profit NUMERIC(15, 2) NOT NULL,

    CONSTRAINT fk_sale_country
    FOREIGN KEY (country_id)
    REFERENCES countries(id),

    CONSTRAINT fk_sale_item_type
    FOREIGN KEY (item_type_id)
    REFERENCES item_types(id),

    CONSTRAINT fk_sale_channel
    FOREIGN KEY (channel_id)
    REFERENCES sales_channels(id),

    CONSTRAINT fk_sale_priority
    FOREIGN KEY (priority_id)
    REFERENCES priorities(id),

    CONSTRAINT chk_units_sold
    CHECK (units_sold >= 0),

    CONSTRAINT chk_total_profit
    CHECK (total_profit >= 0)
    );
