ALTER TABLE staff_information
    ADD COLUMN active TINYINT(1) NOT NULL DEFAULT 1,
    ADD COLUMN supervisor1_email VARCHAR(255) NULL,
    ADD COLUMN supervisor2_email VARCHAR(255) NULL,
    ADD COLUMN program1_id BIGINT NULL,
    ADD COLUMN program2_id BIGINT NULL,
    ADD CONSTRAINT fk_staff_program1 FOREIGN KEY (program1_id) REFERENCES programs (id),
    ADD CONSTRAINT fk_staff_program2 FOREIGN KEY (program2_id) REFERENCES programs (id);