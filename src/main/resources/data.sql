CREATE TABLE pagamento (
	id_pagamento UUID PRIMARY KEY,
	valor DECIMAL(8, 2) NOT NULL,
	realizado_em TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE INDEX pagamento_index ON pagamento (
  realizado_em
);
