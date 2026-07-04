-- ============================================================================
-- V3__seed_admin_user.sql
--
-- One demo ADMIN account so the Role-Based Authorization / /api/admin/**
-- endpoints are usable immediately after a fresh setup, without requiring
-- manual SQL surgery. This is a synthetic identity (not a real person),
-- unlike the one real user row in the v1.0 dump, which was deliberately
-- NOT carried into this migration (see V2__seed_reference_data.sql).
--
-- Password is "ChangeMe123!" (BCrypt-hashed, cost factor 10 - the same
-- algorithm and cost Spring Security's BCryptPasswordEncoder uses by
-- default). CHANGE OR REMOVE THIS ACCOUNT before any real deployment -
-- see README.md "Security Notes".
-- ============================================================================

INSERT INTO users (full_name, email, password, phone_number, role, status) VALUES
    ('Admin', 'admin@goatedairlines.local', '$2b$10$UkMb5NJvuc6i9L2mUWwlROK6h8dllCJxhsw87D3atShLjq4iJUozC', '0000000000', 'ADMIN', 'ACTIVE');
