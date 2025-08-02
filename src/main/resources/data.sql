CREATE TABLE payment (
	correlation_id UUID PRIMARY KEY,
	amount DECIMAL(8, 2) NOT NULL,
	requested_at TIMESTAMP WITH TIME ZONE NOT NULL,
	processed_at TIMESTAMP WITH TIME ZONE
);
