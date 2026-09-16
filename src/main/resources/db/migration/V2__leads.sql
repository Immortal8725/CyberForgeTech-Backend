CREATE TABLE leads.submissions (
    id UUID PRIMARY KEY,
    kind TEXT NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    email TEXT NOT NULL,
    name TEXT NOT NULL,
    company TEXT,
    industry TEXT,
    bottleneck TEXT,
    notes TEXT,
    slot TEXT,
    estimate JSONB
);

CREATE INDEX leads_submissions_created_at_idx ON leads.submissions (created_at DESC);
CREATE INDEX leads_submissions_email_idx ON leads.submissions (email);
