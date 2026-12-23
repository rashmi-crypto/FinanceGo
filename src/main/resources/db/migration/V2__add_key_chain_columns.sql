ALTER TABLE users
    ADD COLUMN kdf_salt VARBINARY(32) NULL,
  ADD COLUMN kdf_memory_kb INT NULL,
  ADD COLUMN kdf_iterations INT NULL,
  ADD COLUMN kdf_parallelism INT NULL,
  ADD COLUMN wrapped_key_password VARBINARY(128) NULL,
  ADD COLUMN wrapped_key_recovery VARBINARY(128) NULL;