CREATE TABLE coupon (
    id UUID PRIMARY KEY,
    code VARCHAR(6) NOT NULL,
    description TEXT NOT NULL,
    discount_value NUMERIC(10,2) NOT NULL,
    expiration_date TIMESTAMP NOT NULL,
    status VARCHAR(20) NOT NULL,
    published BOOLEAN NOT NULL,
    redeemed BOOLEAN NOT NULL
);
