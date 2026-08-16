CREATE TABLE draws (
    id BIGSERIAL PRIMARY KEY,
    status VARCHAR(16) NOT NULL CHECK (status IN ('ACTIVE', 'COMPLETED')),
    winning_numbers INTEGER[],
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    completed_at TIMESTAMPTZ
);
CREATE INDEX idx_draws_status ON draws(status);

CREATE TABLE tickets (
    id BIGSERIAL PRIMARY KEY,
    draw_id BIGINT NOT NULL REFERENCES draws(id),
    user_id VARCHAR(100) NOT NULL,
    numbers INTEGER[] NOT NULL,
    status VARCHAR(16) NOT NULL CHECK (status IN ('PENDING', 'WIN', 'LOSE')),
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX idx_tickets_draw_id ON tickets(draw_id);
