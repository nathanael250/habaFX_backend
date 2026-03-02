package org.haba.habafx.enums;

public enum UserRole {
    SUPER_ADMIN,    // Top level - Full system control
    MONITOR,        // Second level - Admin/Monitor - Can access all things
    CASHIER,        // Third level - Limited access for daily operations
    MANAGER,        // Legacy - Can be used for managers
    AUDITOR         // Legacy - For auditing purposes
}


