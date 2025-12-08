-- liquibase formatted sql

-- changeset rrr:1735328330224-1
CREATE TABLE "accounts" ("id" UUID DEFAULT gen_random_uuid() PRIMARY KEY, "login" VARCHAR, "email" VARCHAR, "last_entry" TIMESTAMP WITHOUT TIME ZONE, "given_name" VARCHAR, "family_name" VARCHAR);

-- changeset rrr:1735328330224-11
ALTER TABLE "accounts" ADD CONSTRAINT "accounts_id" UNIQUE ("id");

-- changeset rrr:1735328330224-12
ALTER TABLE "accounts" ADD CONSTRAINT "accounts_login" UNIQUE ("login");

-- changeset rrr:1735328330224-38
CREATE TABLE inventory_items (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    type VARCHAR(255) NOT NULL,
    model VARCHAR(255) NOT NULL,
    serial VARCHAR(255) NOT NULL,
    os VARCHAR(255),
    office_version VARCHAR(255),
    in_domain BOOLEAN,
    account_id UUID NOT NULL,
    CONSTRAINT fk_account
        FOREIGN KEY(account_id)
        REFERENCES accounts(id)
        ON DELETE CASCADE
);
CREATE INDEX idx_inventory_account ON inventory_items(account_id);

-- changeset rrr:1735328330224-39
CREATE TABLE inventory_photos (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    url TEXT NOT NULL,
    inventory_id UUID NOT NULL,
    CONSTRAINT fk_inventory
        FOREIGN KEY(inventory_id)
        REFERENCES inventory_items(id)
        ON DELETE CASCADE
);
CREATE INDEX idx_inventory_photos_inventory_id ON inventory_photos(inventory_id);

-- changeset rrr:1735328330224-40
ALTER TABLE "inventory_photos" drop COLUMN "url";
ALTER TABLE "inventory_photos" add COLUMN "path" VARCHAR(255);

