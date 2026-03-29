ALTER TABLE exercise_details
    ALTER COLUMN description TYPE VARCHAR(2048) USING (description::VARCHAR(2048));