CREATE TABLE payment_default (
	correlation_id UUID PRIMARY KEY,
	amount DECIMAL(8, 2) NOT NULL,
	requested_at TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE TABLE payment_fallback (
	correlation_id UUID PRIMARY KEY,
	amount DECIMAL(8, 2) NOT NULL,
	requested_at TIMESTAMP WITH TIME ZONE NOT NULL
);
