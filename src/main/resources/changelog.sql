-- liquibase formatted sql

-- changeset rrr:1735328330224-1
CREATE TABLE accounts (
                          id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                          login VARCHAR(255),
                          email VARCHAR(255) NOT NULL,
                          last_entry TIMESTAMP WITHOUT TIME ZONE,
                          given_name VARCHAR(255),
                          family_name VARCHAR(255),
                          full_name VARCHAR(255),
                          role VARCHAR(50) DEFAULT 'FREELANCER',
                          provider VARCHAR(50) DEFAULT 'LOCAL',
                          provider_id VARCHAR(255),
                          is_active BOOLEAN DEFAULT true,
                          created_at TIMESTAMP WITHOUT TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- changeset rrr:1735328330224-2
ALTER TABLE accounts ADD CONSTRAINT accounts_email_unique UNIQUE (email);
ALTER TABLE accounts ADD CONSTRAINT accounts_login_unique UNIQUE (login);

-- changeset rrr:1735328330224-3
CREATE TABLE inventory_items (
                                 id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                                 type VARCHAR(255) NOT NULL,
                                 model VARCHAR(255) NOT NULL,
                                 serial VARCHAR(255) NOT NULL,
                                 inventory_number VARCHAR(255),
                                 os VARCHAR(255),
                                 office_version VARCHAR(255),
                                 in_domain BOOLEAN DEFAULT false,
                                 comments TEXT,
                                 status VARCHAR(50) DEFAULT 'ACTIVE',
                                 account_id UUID NOT NULL,
                                 created_at TIMESTAMP WITHOUT TIME ZONE DEFAULT CURRENT_TIMESTAMP,
                                 updated_at TIMESTAMP WITHOUT TIME ZONE DEFAULT CURRENT_TIMESTAMP,
                                 CONSTRAINT fk_inventory_items_account
                                     FOREIGN KEY(account_id)
                                         REFERENCES accounts(id)
                                         ON DELETE CASCADE
);

-- changeset rrr:1735328330224-4
CREATE INDEX idx_inventory_items_account_id ON inventory_items(account_id);
CREATE INDEX idx_inventory_items_serial ON inventory_items(serial);
CREATE INDEX idx_inventory_items_status ON inventory_items(status);
CREATE INDEX idx_inventory_items_type ON inventory_items(type);

-- changeset rrr:1735328330224-5
CREATE TABLE inventory_photos (
                                  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                                  path VARCHAR(255) NOT NULL,
                                  inventory_id UUID NOT NULL,
                                  created_at TIMESTAMP WITHOUT TIME ZONE DEFAULT CURRENT_TIMESTAMP,
                                  CONSTRAINT fk_inventory_photos_inventory
                                      FOREIGN KEY(inventory_id)
                                          REFERENCES inventory_items(id)
                                          ON DELETE CASCADE
);

-- changeset rrr:1735328330224-6
CREATE INDEX idx_inventory_photos_inventory_id ON inventory_photos(inventory_id);

-- changeset rrr:1735328330224-7
CREATE TABLE equipment_statuses (
                                    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                                    equipment_id UUID NOT NULL,
                                    status VARCHAR(50) NOT NULL,
                                    reason TEXT,
                                    changed_by_email VARCHAR(255),
                                    changed_at TIMESTAMP WITHOUT TIME ZONE DEFAULT CURRENT_TIMESTAMP,
                                    CONSTRAINT fk_equipment_statuses_equipment
                                        FOREIGN KEY(equipment_id)
                                            REFERENCES inventory_items(id)
                                            ON DELETE CASCADE
);

-- changeset rrr:1735328330224-8
CREATE INDEX idx_equipment_statuses_equipment_id ON equipment_statuses(equipment_id);
CREATE INDEX idx_equipment_statuses_changed_at ON equipment_statuses(changed_at DESC);

-- changeset rrr:1735328330224-9
CREATE TABLE user_sessions (
                               id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                               user_id UUID NOT NULL,
                               token VARCHAR(512) NOT NULL,
                               created_at TIMESTAMP WITHOUT TIME ZONE DEFAULT CURRENT_TIMESTAMP,
                               expires_at TIMESTAMP WITHOUT TIME ZONE NOT NULL,
                               is_active BOOLEAN DEFAULT true,
                               CONSTRAINT fk_user_sessions_user
                                   FOREIGN KEY(user_id)
                                       REFERENCES accounts(id)
                                       ON DELETE CASCADE
);

-- changeset rrr:1735328330224-10
CREATE INDEX idx_user_sessions_token ON user_sessions(token);
CREATE INDEX idx_user_sessions_user_id ON user_sessions(user_id);
CREATE INDEX idx_user_sessions_expires_at ON user_sessions(expires_at);

-- changeset rrr:1735328330224-11
CREATE TABLE custom_statuses (
                                 id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                                 name VARCHAR(100) NOT NULL,
                                 description TEXT,
                                 color VARCHAR(20) DEFAULT '#808080',
                                 created_by UUID,
                                 created_at TIMESTAMP WITHOUT TIME ZONE DEFAULT CURRENT_TIMESTAMP,
                                 is_active BOOLEAN DEFAULT true,
                                 CONSTRAINT fk_custom_statuses_created_by
                                     FOREIGN KEY(created_by)
                                         REFERENCES accounts(id)
                                         ON DELETE SET NULL
);

-- changeset rrr:1735328330224-12
ALTER TABLE custom_statuses ADD CONSTRAINT custom_statuses_name_unique UNIQUE (name);

-- changeset rrr:1735328330224-13
CREATE TABLE status_transitions (
                                    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                                    from_status VARCHAR(100) NOT NULL,
                                    to_status VARCHAR(100) NOT NULL,
                                    created_at TIMESTAMP WITHOUT TIME ZONE DEFAULT CURRENT_TIMESTAMP,
                                    UNIQUE(from_status, to_status)
);

-- changeset rrr:1735328330224-14
INSERT INTO status_transitions (from_status, to_status) VALUES
                                                            ('ACTIVE', 'IN_STOCK'),
                                                            ('ACTIVE', 'UNDER_REPAIR'),
                                                            ('ACTIVE', 'WRITTEN_OFF'),
                                                            ('IN_STOCK', 'ACTIVE'),
                                                            ('UNDER_REPAIR', 'ACTIVE'),
                                                            ('UNDER_REPAIR', 'WRITTEN_OFF');

-- changeset rrr:1735328330224-15
CREATE TABLE reports_history (
                                 id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                                 report_type VARCHAR(50) NOT NULL,
                                 user_id UUID NOT NULL,
                                 file_name VARCHAR(255) NOT NULL,
                                 file_size BIGINT,
                                 parameters JSONB,
                                 generated_at TIMESTAMP WITHOUT TIME ZONE DEFAULT CURRENT_TIMESTAMP,
                                 CONSTRAINT fk_reports_history_user
                                     FOREIGN KEY(user_id)
                                         REFERENCES accounts(id)
                                         ON DELETE CASCADE
);

-- changeset rrr:1735328330224-16
CREATE INDEX idx_reports_history_user_id ON reports_history(user_id);
CREATE INDEX idx_reports_history_generated_at ON reports_history(generated_at DESC);

-- changeset rrr:1735328330224-17
CREATE TABLE search_history (
                                id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                                user_id UUID NOT NULL,
                                search_query TEXT,
                                filters JSONB,
                                results_count INTEGER,
                                searched_at TIMESTAMP WITHOUT TIME ZONE DEFAULT CURRENT_TIMESTAMP,
                                CONSTRAINT fk_search_history_user
                                    FOREIGN KEY(user_id)
                                        REFERENCES accounts(id)
                                        ON DELETE CASCADE
);

-- changeset rrr:1735328330224-18
CREATE INDEX idx_search_history_user_id ON search_history(user_id);
CREATE INDEX idx_search_history_searched_at ON search_history(searched_at DESC);

-- changeset rrr:1735328330224-19
ALTER TABLE accounts ADD COLUMN department VARCHAR(255);
ALTER TABLE accounts ADD COLUMN phone VARCHAR(50);
ALTER TABLE accounts ADD COLUMN avatar_url TEXT;

-- changeset rrr:1735328330224-20
ALTER TABLE inventory_items ADD COLUMN purchase_date DATE;
ALTER TABLE inventory_items ADD COLUMN warranty_until DATE;
ALTER TABLE inventory_items ADD COLUMN location VARCHAR(255);

-- changeset rrr:1735328330224-21
CREATE TABLE equipment_assignments (
                                       id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                                       equipment_id UUID NOT NULL,
                                       user_id UUID NOT NULL,
                                       assigned_by UUID,
                                       assigned_at TIMESTAMP WITHOUT TIME ZONE DEFAULT CURRENT_TIMESTAMP,
                                       returned_at TIMESTAMP WITHOUT TIME ZONE,
                                       comments TEXT,
                                       CONSTRAINT fk_equipment_assignments_equipment
                                           FOREIGN KEY(equipment_id)
                                               REFERENCES inventory_items(id)
                                               ON DELETE CASCADE,
                                       CONSTRAINT fk_equipment_assignments_user
                                           FOREIGN KEY(user_id)
                                               REFERENCES accounts(id)
                                               ON DELETE CASCADE,
                                       CONSTRAINT fk_equipment_assignments_assigned_by
                                           FOREIGN KEY(assigned_by)
                                               REFERENCES accounts(id)
                                               ON DELETE SET NULL
);

-- changeset rrr:1735328330224-22
CREATE INDEX idx_equipment_assignments_equipment_id ON equipment_assignments(equipment_id);
CREATE INDEX idx_equipment_assignments_user_id ON equipment_assignments(user_id);
CREATE INDEX idx_equipment_assignments_assigned_at ON equipment_assignments(assigned_at DESC);

-- changeset rrr:1735328330224-26
INSERT INTO accounts (email, login, full_name, role) VALUES
                                                         ('admin@company.com', 'admin', 'Администратор Системы', 'ADMIN'),
                                                         ('accountant@company.com', 'accountant', 'Бухгалтер Иванова', 'ACCOUNTANT');
-- changeset rrr:1735328330224-30
-- Тестовое оборудование
INSERT INTO inventory_items (type, model, serial, inventory_number, os, office_version, in_domain, account_id, status) VALUES
                                                                                                                           ('НОУТБУК', 'Dell Latitude 5420', 'CN-DELL-001', 'INV-2024-001', 'Windows 11 Pro', 'Microsoft 365', true, (SELECT id FROM accounts WHERE email = 'admin@company.com'), 'ACTIVE'),
                                                                                                                           ('СИСТЕМНЫЙ БЛОК', 'HP ProDesk 400', 'CN-HP-001', 'INV-2024-002', 'Windows 10 Pro', 'Office 2019', true, (SELECT id FROM accounts WHERE email = 'admin@company.com'), 'ACTIVE'),
                                                                                                                           ('МОНИТОР', 'Dell P2722H', 'CN-DELL-M001', 'INV-2024-003', NULL, NULL, false, (SELECT id FROM accounts WHERE email = 'admin@company.com'), 'IN_STOCK'),
                                                                                                                           ('НОУТБУК', 'Lenovo ThinkPad X1', 'CN-LEN-001', 'INV-2024-004', 'Ubuntu 22.04', 'LibreOffice', false, (SELECT id FROM accounts WHERE email = 'admin@company.com'), 'UNDER_REPAIR');