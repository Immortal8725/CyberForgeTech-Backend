CREATE SCHEMA IF NOT EXISTS portfolio;

CREATE TABLE portfolio.projects (
    slug TEXT PRIMARY KEY,
    kind TEXT NOT NULL,
    name TEXT NOT NULL,
    published BOOLEAN NOT NULL,
    sort_order INTEGER NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    document JSONB NOT NULL
);
