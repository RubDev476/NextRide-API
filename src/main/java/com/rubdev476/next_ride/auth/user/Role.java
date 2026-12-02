package com.rubdev476.next_ride.auth.user;

/**
 * Enumeración de los roles internos del panel de administración web (control de acceso basado en roles / RBAC).
 * Todos incluyen el prefijo {@code ROLE_} requerido por las reglas {@code hasRole} / {@code hasAnyRole} de Spring Security.
 */
public enum Role {
    /** Nivel máximo: control total sobre autos, catálogos, cuentas de administradores/empleados y cambio de roles. */
    ROLE_SUPER_ADMIN,
    /** Nivel administrativo: puede gestionar autos (incluido eliminar), catálogos y cuentas de empleados. */
    ROLE_ADMIN,
    /** Nivel operativo: puede consultar inventario, crear/editar vehículos y agregar elementos a catálogos, sin eliminar ni gestionar usuarios. */
    ROLE_EMPLOYEE
}
