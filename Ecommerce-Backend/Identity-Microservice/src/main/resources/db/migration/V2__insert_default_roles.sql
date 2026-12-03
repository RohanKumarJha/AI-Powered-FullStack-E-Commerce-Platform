
-- ============================================
-- INSERT DEFAULT ROLES
-- ============================================

INSERT INTO roles (
    role_type,
    description,
    created_at,
    updated_at
)
VALUES
    (
        'ADMIN',
        'Administrator with full system access',
        CURRENT_TIMESTAMP,
        CURRENT_TIMESTAMP
    ),
    (
        'CUSTOMER',
        'Customer who can browse and purchase products',
        CURRENT_TIMESTAMP,
        CURRENT_TIMESTAMP
    ),
    (
        'SELLER',
        'Seller who can manage and sell products',
        CURRENT_TIMESTAMP,
        CURRENT_TIMESTAMP
    );
