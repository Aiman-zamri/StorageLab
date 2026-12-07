-- Lecturers and courses seed data
CREATE TABLE IF NOT EXISTS lecturers (
    id INTEGER PRIMARY KEY,
    name TEXT NOT NULL
);

CREATE TABLE IF NOT EXISTS courses (
    code TEXT PRIMARY KEY,
    title TEXT NOT NULL,
    credit INTEGER,
    lecturer_id INTEGER REFERENCES lecturers(id)
);

INSERT OR REPLACE INTO lecturers (id, name) VALUES (1, 'Dr. Amina');
INSERT OR REPLACE INTO lecturers (id, name) VALUES (2, 'Prof. Lim');

INSERT OR REPLACE INTO courses (code, title, credit, lecturer_id) VALUES ('MOB101', 'Mobile Programming', 3, 1);
INSERT OR REPLACE INTO courses (code, title, credit, lecturer_id) VALUES ('WEB101', 'Web Programming', 3, 2);
INSERT OR REPLACE INTO courses (code, title, credit, lecturer_id) VALUES ('PRJ401', 'Final Year Project', 6, 1);