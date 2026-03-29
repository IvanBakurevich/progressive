CREATE TABLE workout_muscle_groups
(
    workout_id   BIGINT       NOT NULL,
    muscle_group VARCHAR(255) NOT NULL
);

ALTER TABLE workout_muscle_groups
    ADD CONSTRAINT fk_workout_muscle_groups_on_workout FOREIGN KEY (workout_id) REFERENCES workouts (id);

ALTER TABLE workouts
    ALTER COLUMN description TYPE VARCHAR(2048) USING (description::VARCHAR(2048));