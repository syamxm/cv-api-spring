CREATE TABLE profile (
  id        SERIAL PRIMARY KEY,
  name      TEXT NOT NULL,
  title     TEXT NOT NULL,
  location  TEXT,
  address   TEXT,
  email     TEXT,
  phone     TEXT,
  github    TEXT,
  linkedin  TEXT,
  summary   TEXT
);

CREATE TABLE experience (
  id            SERIAL PRIMARY KEY,
  company       TEXT NOT NULL,
  role          TEXT NOT NULL,
  location      TEXT,
  start_date    TEXT NOT NULL,
  end_date      TEXT,
  bullets       TEXT[],
  resume_bullet TEXT,
  sort_order    INT DEFAULT 0,
  in_resume     BOOLEAN DEFAULT false
);

CREATE TABLE education (
  id           SERIAL PRIMARY KEY,
  institution  TEXT NOT NULL,
  degree       TEXT NOT NULL,
  field        TEXT,
  location     TEXT,
  start_date   TEXT NOT NULL,
  end_date     TEXT,
  gpa          TEXT,
  achievements TEXT[],
  sort_order   INT DEFAULT 0
);

CREATE TABLE skills (
  id             SERIAL PRIMARY KEY,
  category       TEXT NOT NULL,
  category_order INT DEFAULT 0,
  name           TEXT NOT NULL,
  sort_order     INT DEFAULT 0
);

CREATE TABLE projects (
  id                 SERIAL PRIMARY KEY,
  name               TEXT NOT NULL,
  description        TEXT NOT NULL,
  tech_stack         TEXT[],
  status             TEXT DEFAULT 'Complete',
  github_url         TEXT,
  demo_url           TEXT,
  private_repo       BOOLEAN DEFAULT false,
  sort_order         INT DEFAULT 0,
  in_resume          BOOLEAN DEFAULT false,
  resume_description TEXT
);

CREATE TABLE awards (
  id          SERIAL PRIMARY KEY,
  title       TEXT NOT NULL,
  description TEXT,
  sort_order  INT DEFAULT 0
);

CREATE TABLE languages (
  id    SERIAL PRIMARY KEY,
  name  TEXT NOT NULL,
  level TEXT DEFAULT 'Fluent'
);

CREATE TABLE traits (
  id         SERIAL PRIMARY KEY,
  name       TEXT NOT NULL,
  sort_order INT DEFAULT 0
);
