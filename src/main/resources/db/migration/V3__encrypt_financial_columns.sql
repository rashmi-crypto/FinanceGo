-- Development-stage migration: existing plain-text rows cannot be converted
-- without each user's key, so they are removed.
DELETE FROM transactions;
DELETE FROM accounts;
DELETE FROM categories;

-- The foreign key on user_id relies on the unique index, so add a normal index first.
ALTER TABLE categories ADD INDEX idx_categories_user (user_id);
ALTER TABLE categories DROP INDEX `UKn22vnmml6mjq0j6i24cavceas`;

ALTER TABLE transactions
    MODIFY COLUMN `amount` VARBINARY(128) NOT NULL,
    MODIFY COLUMN `note` VARBINARY(1100) NULL,
    MODIFY COLUMN `date` VARBINARY(128) NOT NULL,
    MODIFY COLUMN `type` VARBINARY(128) NOT NULL,
    MODIFY COLUMN `created_at` VARBINARY(128) NOT NULL;

ALTER TABLE accounts
    MODIFY COLUMN `opening_balance` VARBINARY(128) NOT NULL,
    MODIFY COLUMN `name` VARBINARY(1100) NOT NULL;

ALTER TABLE categories
    MODIFY COLUMN `name` VARBINARY(1100) NOT NULL,
    MODIFY COLUMN `type` VARBINARY(128) NOT NULL;