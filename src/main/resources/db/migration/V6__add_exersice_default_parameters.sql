ALTER TABLE exercise_details
    ADD IF NOT EXISTS default_parameters JSONB;

ALTER TABLE exercises
    ADD IF NOT EXISTS measurement_type VARCHAR(255);

UPDATE exercises
SET measurement_type = 'REPS'
WHERE measurement_type IS NULL;

ALTER TABLE exercises
    ALTER COLUMN measurement_type SET NOT NULL;
