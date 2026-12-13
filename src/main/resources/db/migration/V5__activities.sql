CREATE TABLE workspace.activities (
    id UUID PRIMARY KEY,
    engagement_id UUID NOT NULL REFERENCES workspace.engagements (id),
    type TEXT NOT NULL,
    message TEXT NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX workspace_activities_engagement_idx ON workspace.activities (engagement_id, created_at DESC);
