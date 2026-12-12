-- DevConnect optional reference data
-- Run AFTER the application has started at least once (Hibernate creates the tables):
--   psql -h localhost -U devconnect_b -d devconnectB -f database/seed.sql
--
-- These are reference skills only. They are NOT application seed data and are
-- not inserted automatically, so the APIs still read/write PostgreSQL normally.

INSERT INTO skills (name, category) VALUES
    ('Java',        'Programming Language'),
    ('Spring Boot', 'Framework'),
    ('PostgreSQL',  'Database'),
    ('React',       'Frontend'),
    ('Docker',      'DevOps')
ON CONFLICT (name) DO NOTHING;
