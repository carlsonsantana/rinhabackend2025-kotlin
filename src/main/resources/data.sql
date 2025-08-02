CREATE TABLE payment (
	correlation_id UUID PRIMARY KEY,
	amount DECIMAL(8, 2) NOT NULL,
	requested_at TIMESTAMP WITH TIME ZONE
);

CREATE INDEX payment_index_01 ON payment (
  requested_at
);
