ALTER TABLE equipments
    ADD created_by VARCHAR(255),
    ADD updated_by VARCHAR(255);

ALTER TABLE exercise_details
    ADD created_by VARCHAR(255),
    ADD updated_by VARCHAR(255);

ALTER TABLE exercises
    ADD created_by VARCHAR(255),
    ADD updated_by VARCHAR(255);

ALTER TABLE instructions
    ADD created_by VARCHAR(255),
    ADD updated_by VARCHAR(255);

ALTER TABLE tips
    ADD created_by VARCHAR(255),
    ADD updated_by VARCHAR(255);