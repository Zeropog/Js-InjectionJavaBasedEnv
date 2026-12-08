-- Order validation rule engine: routes (when), rules (what), route_rules (link).
-- See "Order Validation Rule Engine — Table Design".

CREATE TABLE routes (
    route_id       BIGSERIAL    PRIMARY KEY,
    route_code     VARCHAR(50)  NOT NULL UNIQUE,
    order_subtype  VARCHAR(50),
    network_types  TEXT[],
    billing_system VARCHAR(30),
    description    VARCHAR(255),
    enabled        BOOLEAN      NOT NULL DEFAULT TRUE,
    created_by     VARCHAR(100) NOT NULL,
    created_at     TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_by     VARCHAR(100),
    updated_at     TIMESTAMPTZ,

    -- COMMON = all three NULL; specific = all three filled. No half-filled rows.
    CONSTRAINT routes_common_or_specific CHECK (
        (order_subtype IS NULL AND network_types IS NULL AND billing_system IS NULL)
        OR
        (order_subtype IS NOT NULL AND network_types IS NOT NULL AND billing_system IS NOT NULL
         AND cardinality(network_types) > 0)
    ),
    CONSTRAINT routes_billing_lowercase CHECK (billing_system = lower(billing_system)),
    CONSTRAINT routes_network_lowercase CHECK (
        network_types IS NULL OR array_to_string(network_types, ',') = lower(array_to_string(network_types, ','))
    )
);

-- Exactly one COMMON route.
CREATE UNIQUE INDEX routes_one_common
    ON routes ((TRUE))
    WHERE order_subtype IS NULL AND network_types IS NULL AND billing_system IS NULL;

CREATE TABLE rules (
    rule_id     BIGSERIAL    PRIMARY KEY,
    rule_code   VARCHAR(50)  NOT NULL UNIQUE,
    description VARCHAR(255),
    script_body TEXT         NOT NULL,
    enabled     BOOLEAN      NOT NULL DEFAULT TRUE,
    created_by  VARCHAR(100) NOT NULL,
    created_at  TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_by  VARCHAR(100),
    updated_at  TIMESTAMPTZ,

    CONSTRAINT rules_script_not_empty CHECK (length(btrim(script_body)) > 0)
);

CREATE TABLE route_rules (
    route_id   BIGINT       NOT NULL REFERENCES routes (route_id),
    rule_id    BIGINT       NOT NULL REFERENCES rules (rule_id),
    run_order  INT          NOT NULL,
    enabled    BOOLEAN      NOT NULL DEFAULT TRUE,
    created_by VARCHAR(100) NOT NULL,
    created_at TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_by VARCHAR(100),
    updated_at TIMESTAMPTZ,

    PRIMARY KEY (route_id, rule_id),
    CONSTRAINT route_rules_run_order_positive CHECK (run_order > 0),
    CONSTRAINT route_rules_run_order_unique UNIQUE (route_id, run_order)
);

-- FK lookups from the rule side (e.g. "which routes use this file").
CREATE INDEX route_rules_rule_id_idx ON route_rules (rule_id);
