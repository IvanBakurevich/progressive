INSERT INTO workout_muscle_groups (workout_id, muscle_group)
SELECT DISTINCT
    wi.workout_id,
    emg.muscle_group
FROM workout_items wi
         JOIN exercise_muscle_groups emg ON wi.exercise_id = emg.exercise_id;
