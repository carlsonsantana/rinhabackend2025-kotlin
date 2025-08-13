CREATE TABLE payment_default (
	correlation_id UUID,
	amount DECIMAL(8, 2) NOT NULL,
	requested_at TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE TABLE payment_fallback (
	correlation_id UUID,
	amount DECIMAL(8, 2) NOT NULL,
	requested_at TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE INDEX payment_default_index01 ON payment_default (requested_at);
CREATE INDEX payment_fallback_index01 ON payment_fallback (requested_at);
