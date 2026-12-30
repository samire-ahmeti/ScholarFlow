CREATE VIEW scholarship_rankings AS
WITH ranked AS (
    SELECT a.id AS application_id, a.scholarship_id, a.student_profile_id, e.total_score,
           s.quota,
           rank() OVER (PARTITION BY a.scholarship_id ORDER BY e.total_score DESC) AS place_no,
           count(*) OVER (PARTITION BY a.scholarship_id, e.total_score) AS tied_count
    FROM applications a
    JOIN scholarships s ON s.id = a.scholarship_id
    JOIN evaluations e ON e.application_id = a.id
    WHERE e.status = 'COMPLETED' AND a.status = 'EVALUATED'
)
SELECT ranked.*,
       CASE WHEN place_no > quota THEN 'OUTSIDE'
            WHEN place_no + tied_count - 1 > quota THEN 'TIE'
            ELSE 'INSIDE' END AS outcome
FROM ranked;
