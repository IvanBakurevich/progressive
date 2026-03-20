ALTER TABLE exercise_allowed_phases
    ALTER COLUMN training_phase SET NOT NULL;

ALTER TABLE exercises
    ALTER COLUMN difficulty SET NOT NULL;

ALTER TABLE exercise_muscle_groups
    ALTER COLUMN muscle_group SET NOT NULL;