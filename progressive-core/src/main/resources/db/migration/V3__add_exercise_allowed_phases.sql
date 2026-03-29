CREATE TABLE exercise_allowed_phases
(
    exercise_id    BIGINT NOT NULL,
    training_phase VARCHAR(255)
);

ALTER TABLE exercise_allowed_phases
    ADD CONSTRAINT fk_exercise_allowed_phases_on_exercise FOREIGN KEY (exercise_id) REFERENCES exercises (id);