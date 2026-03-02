# RBAC Frontend Integration Guide

This guide explains how to integrate the Role-Based Access Control (RBAC) system into your frontend application.

## Table of Contents
1. [Overview](#overview)
2. [Authentication Flow](#authentication-flow)
3. [Permission Checking](#permission-checking)
4. [API Endpoints](#api-endpoints)
5. [Frontend Implementation](#frontend-implementation)
6. [Error Handling](#error-handling)
7. [Best Practices](#best-practices)
8. [Examples](#examples)

---

## Overview

The RBAC system uses permissions to control access to API endpoints. Each user has:
- **Roles**: Collections of permissions (e.g., "Cashier", "Admin")
- **Permissions**: Specific actions (e.g., `admin:users:view`, `operations:clients:create`)
- **Super Admin Flag**: If `isSuperAdmin: true`, user has ALL permissions automatically

### Permission Format
Permissions follow the pattern: `module:resource:action`
- **Module**: The system module (e.g., `admin`, `clients`, `finance`)
- **Resource**: The resource type (e.g., `users`, `expenses`, `exchange-rates`)
- **Action**: The action (e.g., `view`, `create`, `update`, `delete`)

Examples:
- `admin:users:view` - View users
- `operations:clients:create` - Create clients
- `finance:expenses:delete` - Delete expenses
- `currency:exchange-rates:update` - Update exchange rates

---

## Authentication Flow

### 1. Login
```typescript
// Login request
POST /api/v1/auth/login
{
  "email": "cashier@example.com",
  "password": "password123"
}

// Response
{
  "success": true,
  "message": "Login successful",
  "data": {
    "token": "eyJhbGciOiJIUzM4NCJ9...",
    "id": 2,
    "name": "Cashier Name",
    "email": "cashier@example.com",
    "isSuperAdmin": false
  }
}
```

### 2. Store Token
After login, store the JWT token:
```typescript
localStorage.setItem('authToken', response.data.token);
```

### 3. Get Current User Info
Immediately after login, fetch the current user's full information including permissions:

```typescript
GET /api/v1/me
Authorization: Bearer <token>

// Response
{
  "success": true,
  "data": {
    "id": 2,
    "name": "Cashier Name",
    "email": "cashier@example.com",
    "isSuperAdmin": false,
    "isActive": true,
    "roles": [
      {
        "id": 3,
        "name": "Cashier",
        "description": "Handles currency transactions",
        "isSystem": true,
        "isActive": true,
        "permissions": [
          {
            "id": 5,
            "code": "operations:clients:view",
            "name": "View Clients",
            ...
          },
          ...
        ]
      }
    ],
    "permissions": [
      "operations:clients:view",
      "operations:clients:create",
      "currency:exchange-rates:view",
      "operations:clients:view",
      "operations:clients:create",
      "finance:expenses:view",
      "finance:expenses:create"
    ]
  }
}
```

**Store this information in your application state/context** for permission checking throughout the app.

---

## Permission Checking

### Check if User Has Permission

```typescript
// TypeScript/JavaScript example
function hasPermission(permissionCode: string): boolean {
  const user = getCurrentUser(); // Get from your state/context
  
  if (!user) {
    return false;
  }
  
  // Super admin has all permissions
  if (user.isSuperAdmin === true) {
    return true;
  }
  
  // Check if user has the specific permission
  return user.permissions?.includes(permissionCode) || false;
}

// Usage
if (hasPermission('admin:users:view')) {
  // Show admin panel or make API call
} else {
  // Hide admin panel or show "Access Denied" message
}
```

### Check Multiple Permissions

```typescript
// Check if user has ANY of the permissions
function hasAnyPermission(permissionCodes: string[]): boolean {
  const user = getCurrentUser();
  
  if (!user) {
    return false;
  }
  
  if (user.isSuperAdmin === true) {
    return true;
  }
  
  return permissionCodes.some(code => 
    user.permissions?.includes(code)
  );
}

// Check if user has ALL of the permissions
function hasAllPermissions(permissionCodes: string[]): boolean {
  const user = getCurrentUser();
  
  if (!user) {
    return false;
  }
  
  if (user.isSuperAdmin === true) {
    return true;
  }
  
  return permissionCodes.every(code => 
    user.permissions?.includes(code)
  );
}
```

---

## API Endpoints

### Current User Info
**GET** `/api/v1/me`
- **Auth Required**: Yes
- **Permission Required**: None (any authenticated user can access their own info)
- **Description**: Get current user's information, roles, and permissions

### User Management (Admin Only)
**GET** `/api/v1/users`
- **Permission Required**: `admin:users:view`
- **Description**: Get all users

**GET** `/api/v1/users/{id}`
- **Permission Required**: `admin:users:view`
- **Description**: Get user by ID

**POST** `/api/v1/users`
- **Permission Required**: `admin:users:create`
- **Description**: Create new user

**PUT** `/api/v1/users/{id}`
- **Permission Required**: `admin:users:update`
- **Description**: Update user

**DELETE** `/api/v1/users/{id}`
- **Permission Required**: `admin:users:delete`
- **Description**: Delete user

### User Role Management (Admin Only)
**GET** `/api/v1/users/{id}/roles`
- **Permission Required**: `admin:users:view`
- **Description**: Get user's roles

**POST** `/api/v1/users/{id}/roles`
- **Permission Required**: `admin:users:update`
- **Request Body**: `{ "roleIds": [1, 2, 3] }`
- **Description**: Assign roles to user

**DELETE** `/api/v1/users/{userId}/roles/{roleId}`
- **Permission Required**: `admin:users:update`
- **Description**: Remove role from user

**GET** `/api/v1/user-role-assignments`
- **Permission Required**: `admin:users:view`
- **Description**: Get all user role assignments

### Role Management (Admin Only)
**GET** `/api/v1/roles`
- **Permission Required**: `admin:roles:view`
- **Description**: Get all roles

**GET** `/api/v1/roles/{id}`
- **Permission Required**: `admin:roles:view`
- **Description**: Get role by ID

**POST** `/api/v1/roles`
- **Permission Required**: `admin:roles:create`
- **Description**: Create new role

**PUT** `/api/v1/roles/{id}`
- **Permission Required**: `admin:roles:update`
- **Description**: Update role

**DELETE** `/api/v1/roles/{id}`
- **Permission Required**: `admin:roles:delete`
- **Description**: Delete role

### Permission Management (Admin Only)
**GET** `/api/v1/permissions`
- **Permission Required**: `admin:permissions:view`
- **Description**: Get all permissions

**GET** `/api/v1/permissions/{id}`
- **Permission Required**: `admin:permissions:view`
- **Description**: Get permission by ID

**GET** `/api/v1/permissions/code/{code}`
- **Permission Required**: `admin:permissions:view`
- **Description**: Get permission by code

---

## Frontend Implementation

### React Example

#### 1. Create Permission Context

```typescript
// contexts/AuthContext.tsx
import React, { createContext, useContext, useState, useEffect } from 'react';

interface User {
  id: number;
  name: string;
  email: string;
  isSuperAdmin: boolean;
  isActive: boolean;
  roles: Role[];
  permissions: string[];
}

interface AuthContextType {
  user: User | null;
  loading: boolean;
  hasPermission: (permission: string) => boolean;
  hasAnyPermission: (permissions: string[]) => boolean;
  hasAllPermissions: (permissions: string[]) => boolean;
  refreshUser: () => Promise<void>;
}

const AuthContext = createContext<AuthContextType | undefined>(undefined);

export const AuthProvider: React.FC<{ children: React.ReactNode }> = ({ children }) => {
  const [user, setUser] = useState<User | null>(null);
  const [loading, setLoading] = useState(true);

  const fetchCurrentUser = async () => {
    try {
      const token = localStorage.getItem('authToken');
      if (!token) {
        setUser(null);
        setLoading(false);
        return;
      }

      const response = await fetch('http://localhost:8080/api/v1/me', {
        headers: {
          'Authorization': `Bearer ${token}`,
          'Content-Type': 'application/json',
        },
      });

      if (response.ok) {
        const data = await response.json();
        setUser(data.data);
      } else {
        // Token might be invalid
        localStorage.removeItem('authToken');
        setUser(null);
      }
    } catch (error) {
      console.error('Error fetching user:', error);
      setUser(null);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchCurrentUser();
  }, []);

  const hasPermission = (permission: string): boolean => {
    if (!user) return false;
    if (user.isSuperAdmin) return true;
    return user.permissions.includes(permission);
  };

  const hasAnyPermission = (permissions: string[]): boolean => {
    if (!user) return false;
    if (user.isSuperAdmin) return true;
    return permissions.some(p => user.permissions.includes(p));
  };

  const hasAllPermissions = (permissions: string[]): boolean => {
    if (!user) return false;
    if (user.isSuperAdmin) return true;
    return permissions.every(p => user.permissions.includes(p));
  };

  return (
    <AuthContext.Provider
      value={{
        user,
        loading,
        hasPermission,
        hasAnyPermission,
        hasAllPermissions,
        refreshUser: fetchCurrentUser,
      }}
    >
      {children}
    </AuthContext.Provider>
  );
};

export const useAuth = () => {
  const context = useContext(AuthContext);
  if (context === undefined) {
    throw new Error('useAuth must be used within an AuthProvider');
  }
  return context;
};
```

#### 2. Create Permission Guard Component

```typescript
// components/PermissionGuard.tsx
import React from 'react';
import { useAuth } from '../contexts/AuthContext';

interface PermissionGuardProps {
  permission?: string;
  permissions?: string[];
  requireAll?: boolean;
  fallback?: React.ReactNode;
  children: React.ReactNode;
}

export const PermissionGuard: React.FC<PermissionGuardProps> = ({
  permission,
  permissions,
  requireAll = false,
  fallback = null,
  children,
}) => {
  const { hasPermission, hasAnyPermission, hasAllPermissions } = useAuth();

  let hasAccess = false;

  if (permission) {
    hasAccess = hasPermission(permission);
  } else if (permissions) {
    hasAccess = requireAll
      ? hasAllPermissions(permissions)
      : hasAnyPermission(permissions);
  } else {
    // No permission specified, allow access
    hasAccess = true;
  }

  return hasAccess ? <>{children}</> : <>{fallback}</>;
};
```

#### 3. Usage Examples

```typescript
// Example 1: Hide/Show UI elements based on permission
function AdminPanel() {
  const { hasPermission } = useAuth();

  return (
    <div>
      {hasPermission('admin:users:view') && (
        <Link to="/users">Manage Users</Link>
      )}
      
      {hasPermission('admin:roles:view') && (
        <Link to="/roles">Manage Roles</Link>
      )}
    </div>
  );
}

// Example 2: Using PermissionGuard component
function UserManagementPage() {
  return (
    <PermissionGuard
      permission="admin:users:view"
      fallback={<div>You don't have permission to view this page.</div>}
    >
      <UserList />
    </PermissionGuard>
  );
}

// Example 3: Conditional API calls
async function loadUsers() {
  const { hasPermission } = useAuth();
  
  if (!hasPermission('admin:users:view')) {
    alert('You do not have permission to view users.');
    return;
  }

  try {
    const response = await fetch('/api/v1/users', {
      headers: {
        'Authorization': `Bearer ${localStorage.getItem('authToken')}`,
      },
    });
    
    if (response.status === 403) {
      alert('Access denied. You do not have permission to view users.');
      return;
    }
    
    const data = await response.json();
    // Handle data
  } catch (error) {
    console.error('Error loading users:', error);
  }
}
```

---

## Error Handling

### Handle Permission Errors

```typescript
async function makeAuthenticatedRequest(url: string, options: RequestInit = {}) {
  const token = localStorage.getItem('authToken');
  
  const response = await fetch(url, {
    ...options,
    headers: {
      ...options.headers,
      'Authorization': `Bearer ${token}`,
      'Content-Type': 'application/json',
    },
  });

  if (response.status === 401) {
    // Unauthorized - token expired or invalid
    localStorage.removeItem('authToken');
    window.location.href = '/login';
    throw new Error('Session expired. Please login again.');
  }

  if (response.status === 403) {
    // Forbidden - user doesn't have permission
    const data = await response.json();
    throw new Error(data.message || 'You do not have permission to perform this action.');
  }

  if (!response.ok) {
    const data = await response.json();
    throw new Error(data.message || 'An error occurred');
  }

  return response.json();
}
```

### React Error Boundary for Permission Errors

```typescript
// components/PermissionErrorBoundary.tsx
import React, { Component, ErrorInfo, ReactNode } from 'react';

interface Props {
  children: ReactNode;
}

interface State {
  hasError: boolean;
  error: Error | null;
}

export class PermissionErrorBoundary extends Component<Props, State> {
  public state: State = {
    hasError: false,
    error: null,
  };

  public static getDerivedStateFromError(error: Error): State {
    return { hasError: true, error };
  }

  public componentDidCatch(error: Error, errorInfo: ErrorInfo) {
    console.error('Permission error:', error, errorInfo);
  }

  public render() {
    if (this.state.hasError) {
      if (this.state.error?.message.includes('permission')) {
        return (
          <div className="error-container">
            <h2>Access Denied</h2>
            <p>{this.state.error.message}</p>
            <button onClick={() => this.setState({ hasError: false, error: null })}>
              Go Back
            </button>
          </div>
        );
      }
      
      return (
        <div className="error-container">
          <h2>Something went wrong</h2>
          <p>{this.state.error?.message}</p>
        </div>
      );
    }

    return this.props.children;
  }
}
```

---

## Best Practices

### 1. Always Check Permissions Before API Calls
```typescript
// ❌ Bad - No permission check
async function deleteUser(userId: number) {
  await fetch(`/api/v1/users/${userId}`, { method: 'DELETE' });
}

// ✅ Good - Check permission first
async function deleteUser(userId: number) {
  if (!hasPermission('admin:users:delete')) {
    throw new Error('You do not have permission to delete users.');
  }
  await fetch(`/api/v1/users/${userId}`, { method: 'DELETE' });
}
```

### 2. Hide UI Elements Based on Permissions
```typescript
// ✅ Good - Hide buttons user can't use
<button
  onClick={handleDelete}
  disabled={!hasPermission('admin:users:delete')}
  style={{ display: hasPermission('admin:users:delete') ? 'block' : 'none' }}
>
  Delete User
</button>
```

### 3. Show Helpful Error Messages
```typescript
// ✅ Good - User-friendly error message
if (!hasPermission('admin:users:view')) {
  return (
    <div className="access-denied">
      <h3>Access Denied</h3>
      <p>You need the "View Users" permission to access this page.</p>
      <p>Please contact your administrator if you believe this is an error.</p>
    </div>
  );
}
```

### 4. Refresh User Permissions After Role Changes
```typescript
// After assigning/removing roles, refresh user info
async function assignRoleToUser(userId: number, roleId: number) {
  await fetch(`/api/v1/users/${userId}/roles`, {
    method: 'POST',
    body: JSON.stringify({ roleIds: [roleId] }),
  });
  
  // Refresh current user if it's the logged-in user
  const { user, refreshUser } = useAuth();
  if (user?.id === userId) {
    await refreshUser();
  }
}
```

### 5. Handle Super Admin Users
```typescript
// Super admin check
const { user } = useAuth();

if (user?.isSuperAdmin) {
  // Show all features, no permission checks needed
  return <FullAdminPanel />;
}

// Regular user - check permissions
if (hasPermission('admin:users:view')) {
  return <LimitedAdminPanel />;
}
```

---

## Examples

### Complete React Hook Example

```typescript
// hooks/usePermissions.ts
import { useAuth } from '../contexts/AuthContext';

export const usePermissions = () => {
  const { user, hasPermission, hasAnyPermission, hasAllPermissions } = useAuth();

  const canViewUsers = hasPermission('admin:users:view');
  const canCreateUsers = hasPermission('admin:users:create');
  const canUpdateUsers = hasPermission('admin:users:update');
  const canDeleteUsers = hasPermission('admin:users:delete');

  const canManageClients = hasAnyPermission([
    'operations:clients:view',
    'operations:clients:create',
    'operations:clients:update',
    'operations:clients:delete',
  ]);

  const canManageExpenses = hasAllPermissions([
    'finance:expenses:view',
    'finance:expenses:create',
  ]);

  return {
    user,
    isSuperAdmin: user?.isSuperAdmin || false,
    canViewUsers,
    canCreateUsers,
    canUpdateUsers,
    canDeleteUsers,
    canManageClients,
    canManageExpenses,
    hasPermission,
    hasAnyPermission,
    hasAllPermissions,
  };
};

// Usage
function UserManagement() {
  const {
    canViewUsers,
    canCreateUsers,
    canUpdateUsers,
    canDeleteUsers,
  } = usePermissions();

  if (!canViewUsers) {
    return <AccessDenied />;
  }

  return (
    <div>
      <h1>User Management</h1>
      {canCreateUsers && <button>Create User</button>}
      <UserList
        canUpdate={canUpdateUsers}
        canDelete={canDeleteUsers}
      />
    </div>
  );
}
```

### Vue.js Example

```javascript
// composables/useAuth.js
import { ref, computed } from 'vue';
import { useStore } from 'vuex';

export function useAuth() {
  const store = useStore();
  const user = computed(() => store.state.auth.user);

  const hasPermission = (permission) => {
    if (!user.value) return false;
    if (user.value.isSuperAdmin) return true;
    return user.value.permissions?.includes(permission) || false;
  };

  const hasAnyPermission = (permissions) => {
    if (!user.value) return false;
    if (user.value.isSuperAdmin) return true;
    return permissions.some(p => user.value.permissions?.includes(p));
  };

  return {
    user,
    hasPermission,
    hasAnyPermission,
  };
}

// Usage in component
export default {
  setup() {
    const { user, hasPermission } = useAuth();

    return {
      user,
      canViewUsers: computed(() => hasPermission('admin:users:view')),
    };
  },
};
```

---

## Common Permission Codes Reference

### Admin Permissions
- `admin:users:view` - View users
- `admin:users:create` - Create users
- `admin:users:update` - Update users
- `admin:users:delete` - Delete users
- `admin:roles:view` - View roles
- `admin:roles:create` - Create roles
- `admin:roles:update` - Update roles
- `admin:roles:delete` - Delete roles
- `admin:permissions:view` - View permissions

### Operations Permissions
- `operations:clients:view` - View clients
- `operations:clients:create` - Create clients
- `operations:clients:update` - Update clients
- `operations:clients:delete` - Delete clients

### Finance Permissions
- `finance:expenses:view` - View expenses
- `finance:expenses:create` - Create expenses
- `finance:expenses:update` - Update expenses
- `finance:expenses:delete` - Delete expenses
- `finance:receivables:view` - View receivables (debtors)
- `finance:receivables:create` - Create receivables
- `finance:receivables:delete` - Delete receivables
- `finance:payables:view` - View payables (creditors)
- `finance:payables:create` - Create payables
- `finance:payables:delete` - Delete payables

### Currency Permissions
- `currency:exchange-rates:view` - View exchange rates
- `currency:exchange-rates:create` - Create exchange rates
- `currency:exchange-rates:update` - Update exchange rates
- `currency:exchange-rates:delete` - Delete exchange rates

---

## Migration Checklist

- [ ] Update login flow to fetch `/api/v1/me` after successful login
- [ ] Store user permissions in application state/context
- [ ] Create permission checking utility functions
- [ ] Add permission guards to protected routes/components
- [ ] Update API client to handle 403 (Forbidden) errors
- [ ] Hide/show UI elements based on permissions
- [ ] Add permission checks before making API calls
- [ ] Test with different user roles (super admin, admin, cashier)
- [ ] Handle permission errors gracefully with user-friendly messages

---

## Support

If you encounter issues:
1. Check that the JWT token is being sent in the `Authorization` header
2. Verify the user has the correct roles assigned
3. Check that permissions are properly loaded from `/api/v1/me`
4. Ensure super admin users have `isSuperAdmin: true` in the database
5. Review server logs for permission check errors

For more information, see:
- `ROLES_AND_PERMISSIONS_API.md` - Complete API documentation
- `API_DOCUMENTATION.md` - General API documentation

