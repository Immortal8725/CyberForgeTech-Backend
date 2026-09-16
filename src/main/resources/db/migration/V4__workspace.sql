CREATE TABLE workspace.engagements (
    id UUID PRIMARY KEY,
    name TEXT NOT NULL
);

CREATE TABLE workspace.milestones (
    id UUID PRIMARY KEY,
    engagement_id UUID NOT NULL REFERENCES workspace.engagements (id),
    name TEXT NOT NULL,
    progress INTEGER NOT NULL,
    sort_order INTEGER NOT NULL
);

CREATE TABLE workspace.tickets (
    id UUID PRIMARY KEY,
    engagement_id UUID NOT NULL REFERENCES workspace.engagements (id),
    public_ref TEXT NOT NULL,
    title TEXT NOT NULL,
    status TEXT NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE workspace.vault_secrets (
    id UUID PRIMARY KEY,
    engagement_id UUID NOT NULL REFERENCES workspace.engagements (id),
    name TEXT NOT NULL,
    value_cipher TEXT NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX workspace_tickets_engagement_idx ON workspace.tickets (engagement_id, created_at DESC);
CREATE INDEX workspace_vault_engagement_idx ON workspace.vault_secrets (engagement_id, created_at DESC);
