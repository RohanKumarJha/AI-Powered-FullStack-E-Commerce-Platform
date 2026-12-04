-- ============================================
-- SELLERS TABLE
-- ============================================

CREATE TABLE sellers (
                         seller_id BIGINT NOT NULL,
                         status VARCHAR(20) NOT NULL,
                         created_at TIMESTAMP(6) NOT NULL,
                         updated_at TIMESTAMP(6) NOT NULL,

                         CONSTRAINT pk_sellers
                             PRIMARY KEY (seller_id),

                         CONSTRAINT fk_sellers_user
                             FOREIGN KEY (seller_id)
                                 REFERENCES users(user_id)
);

-- ============================================
-- INDEXES
-- ============================================

CREATE INDEX idx_sellers_status
    ON sellers(status);