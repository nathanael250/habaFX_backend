# Roles and Permissions API Documentation

This document provides a comprehensive overview of all available APIs for managing roles and permissions in the HABA Forex Bureau Management System.

## Base URL
All endpoints are prefixed with `/api/v1`

---

## Roles API

### 1. Get All Roles
**GET** `/api/v1/roles`

**Description:** Retrieve a list of all roles in the system.

**Required Permission:** `admin:roles:view`

**Response:**
```json
{
  "success": true,
  "message": null,
  "data": [
    {
      "id": 1,
      "name": "Super Admin",
      "description": "Full system access",
      "isSystem": true,
      "isActive": true,
      "permissions": [
        {
          "id": 1,
          "code": "admin:users:view",
          "name": "View Users",
          "module": "admin",
          "resource": "users",
          "action": "view",
          "description": "View users list"
        }
      ],
      "createdAt": "2026-01-25T10:00:00",
      "updatedAt": "2026-01-25T10:00:00"
    }
  ]
}
```

---

### 2. Get Role by ID
**GET** `/api/v1/roles/{id}`

**Description:** Retrieve a specific role by its ID.

**Required Permission:** `admin:roles:view`

**Path Parameters:**
- `id` (Integer) - The role ID

**Response:**
```json
{
  "success": true,
  "message": null,
  "data": {
    "id": 1,
    "name": "Super Admin",
    "description": "Full system access",
    "isSystem": true,
    "isActive": true,
    "permissions": [...],
    "createdAt": "2026-01-25T10:00:00",
    "updatedAt": "2026-01-25T10:00:00"
  }
}
```

---

### 3. Create Role
**POST** `/api/v1/roles`

**Description:** Create a new role with optional permission assignments.

**Required Permission:** `admin:roles:create`

**Request Body:**
```json
{
  "name": "Cashier",
  "description": "Handles currency transactions",
  "isSystem": false,
  "isActive": true,
  "permissionIds": [1, 2, 3, 5]
}
```

**Request Fields:**
- `name` (String, required) - Role name (must be unique)
- `description` (String, optional) - Role description
- `isSystem` (Boolean, optional, default: false) - Whether this is a system role
- `isActive` (Boolean, optional, default: true) - Whether the role is active
- `permissionIds` (Array of Integers, optional) - List of permission IDs to assign

**Response:**
```json
{
  "success": true,
  "message": "Role created successfully",
  "data": {
    "id": 5,
    "name": "Cashier",
    "description": "Handles currency transactions",
    "isSystem": false,
    "isActive": true,
    "permissions": [...],
    "createdAt": "2026-01-25T10:00:00",
    "updatedAt": "2026-01-25T10:00:00"
  }
}
```

**Error Responses:**
- `400 Bad Request` - If role name already exists
- `400 Bad Request` - If validation fails

---

### 4. Update Role
**PUT** `/api/v1/roles/{id}`

**Description:** Update an existing role. System roles cannot be modified.

**Required Permission:** `admin:roles:update`

**Path Parameters:**
- `id` (Integer) - The role ID

**Request Body:**
```json
{
  "name": "Senior Cashier",
  "description": "Handles currency transactions and reports",
  "isActive": true,
  "permissionIds": [1, 2, 3, 5, 7]
}
```

**Request Fields:**
- `name` (String, optional) - Role name (must be unique if changed)
- `description` (String, optional) - Role description
- `isActive` (Boolean, optional) - Whether the role is active
- `permissionIds` (Array of Integers, optional) - List of permission IDs to assign (replaces existing permissions)

**Response:**
```json
{
  "success": true,
  "message": "Role updated successfully",
  "data": {
    "id": 5,
    "name": "Senior Cashier",
    "description": "Handles currency transactions and reports",
    "isSystem": false,
    "isActive": true,
    "permissions": [...],
    "createdAt": "2026-01-25T10:00:00",
    "updatedAt": "2026-01-25T10:05:00"
  }
}
```

**Error Responses:**
- `400 Bad Request` - If trying to modify a system role
- `400 Bad Request` - If role name already exists
- `404 Not Found` - If role doesn't exist

---

### 5. Delete Role
**DELETE** `/api/v1/roles/{id}`

**Description:** Delete a role. System roles cannot be deleted.

**Required Permission:** `admin:roles:delete`

**Path Parameters:**
- `id` (Integer) - The role ID

**Response:**
```json
{
  "success": true,
  "message": "Role deleted successfully",
  "data": null
}
```

**Error Responses:**
- `400 Bad Request` - If trying to delete a system role
- `404 Not Found` - If role doesn't exist

---

## Permissions API

### 1. Get All Permissions
**GET** `/api/v1/permissions`

**Description:** Retrieve a list of all permissions in the system.

**Required Permission:** `admin:permissions:view`

**Response:**
```json
{
  "success": true,
  "message": null,
  "data": [
    {
      "id": 1,
      "code": "admin:users:view",
      "name": "View Users",
      "module": "admin",
      "resource": "users",
      "action": "view",
      "description": "Permission to view users list",
      "createdAt": "2026-01-25T10:00:00",
      "updatedAt": "2026-01-25T10:00:00"
    },
    {
      "id": 2,
      "code": "admin:users:create",
      "name": "Create Users",
      "module": "admin",
      "resource": "users",
      "action": "create",
      "description": "Permission to create new users",
      "createdAt": "2026-01-25T10:00:00",
      "updatedAt": "2026-01-25T10:00:00"
    }
  ]
}
```

---

### 2. Get Permission by ID
**GET** `/api/v1/permissions/{id}`

**Description:** Retrieve a specific permission by its ID.

**Required Permission:** `admin:permissions:view`

**Path Parameters:**
- `id` (Integer) - The permission ID

**Response:**
```json
{
  "success": true,
  "message": null,
  "data": {
    "id": 1,
    "code": "admin:users:view",
    "name": "View Users",
    "module": "admin",
    "resource": "users",
    "action": "view",
    "description": "Permission to view users list",
    "createdAt": "2026-01-25T10:00:00",
    "updatedAt": "2026-01-25T10:00:00"
  }
}
```

---

### 3. Get Permission by Code
**GET** `/api/v1/permissions/code/{code}`

**Description:** Retrieve a specific permission by its code.

**Required Permission:** `admin:permissions:view`

**Path Parameters:**
- `code` (String) - The permission code (e.g., "admin:users:view")

**Response:**
```json
{
  "success": true,
  "message": null,
  "data": {
    "id": 1,
    "code": "admin:users:view",
    "name": "View Users",
    "module": "admin",
    "resource": "users",
    "action": "view",
    "description": "Permission to view users list",
    "createdAt": "2026-01-25T10:00:00",
    "updatedAt": "2026-01-25T10:00:00"
  }
}
```

---

## Common Response Format

All endpoints return responses in the following format:

```json
{
  "success": boolean,
  "message": string | null,
  "data": object | array | null
}
```

---

## Error Responses

### 401 Unauthorized
```json
{
  "success": false,
  "message": "Unauthorized: Authentication required. Please provide a valid JWT token.",
  "data": null
}
```

### 403 Forbidden
```json
{
  "success": false,
  "message": "Forbidden: You do not have permission to perform this action.",
  "data": null
}
```

### 404 Not Found
```json
{
  "success": false,
  "message": "Resource not found: [Resource Type] with id [id] not found",
  "data": null
}
```

### 400 Bad Request
```json
{
  "success": false,
  "message": "Validation error message",
  "data": null
}
```

---

## Authentication

All endpoints require authentication via JWT token. Include the token in the Authorization header:

```
Authorization: Bearer <your-jwt-token>
```

---

## Permission Codes Reference

### Admin Permissions
- `admin:roles:view` - View roles
- `admin:roles:create` - Create roles
- `admin:roles:update` - Update roles
- `admin:roles:delete` - Delete roles
- `admin:permissions:view` - View permissions
- `admin:users:view` - View users
- `admin:users:create` - Create users
- `admin:users:update` - Update users
- `admin:users:delete` - Delete users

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

### Currency Permissions
- `currency:exchange-rates:view` - View exchange rates
- `currency:exchange-rates:create` - Create exchange rates
- `currency:exchange-rates:update` - Update exchange rates
- `currency:exchange-rates:delete` - Delete exchange rates

---

## Example Usage

### Create a Role with Permissions
```bash
curl -X POST http://localhost:8080/api/v1/roles \
  -H "Authorization: Bearer <token>" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Cashier",
    "description": "Handles currency transactions",
    "isSystem": false,
    "isActive": true,
    "permissionIds": [1, 2, 3, 5]
  }'
```

### Get All Roles
```bash
curl -X GET http://localhost:8080/api/v1/roles \
  -H "Authorization: Bearer <token>"
```

### Get All Permissions
```bash
curl -X GET http://localhost:8080/api/v1/permissions \
  -H "Authorization: Bearer <token>"
```

### Update Role Permissions
```bash
curl -X PUT http://localhost:8080/api/v1/roles/5 \
  -H "Authorization: Bearer <token>" \
  -H "Content-Type: application/json" \
  -d '{
    "permissionIds": [1, 2, 3, 5, 7, 9]
  }'
```

---

## Notes

1. **System Roles**: System roles (marked with `isSystem: true`) cannot be modified or deleted. This protects critical system roles like "Super Admin".

2. **Permission Assignment**: When updating a role with `permissionIds`, the provided list completely replaces the existing permissions. To add permissions, include both existing and new permission IDs.

3. **Role Names**: Role names must be unique across the system.

4. **Permission Codes**: Permission codes follow the pattern: `module:resource:action` (e.g., `admin:users:view`).

5. **Active Status**: Only active roles (`isActive: true`) should be assigned to users. Inactive roles are typically used for archival purposes.

