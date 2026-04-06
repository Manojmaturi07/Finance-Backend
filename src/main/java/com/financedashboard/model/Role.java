package com.financedashboard.model;

/**
 * Application roles for RBAC.
 * VIEWER: read-only access to records and user listings.
 * ANALYST: read access plus dashboard analytics endpoints.
 * ADMIN: full CRUD on users and financial records.
 */
public enum Role {
    VIEWER,
    ANALYST,
    ADMIN
}
