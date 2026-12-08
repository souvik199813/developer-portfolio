CREATE TABLE public.email_rate_limits (
    bucket VARCHAR(100) NOT NULL,
    window_start BIGINT NOT NULL,
    expires_epoch BIGINT NOT NULL,
    requests INTEGER NOT NULL CHECK (requests > 0),
    PRIMARY KEY (bucket, window_start)
);
CREATE INDEX email_rate_limits_expiry_idx ON public.email_rate_limits(expires_epoch);
