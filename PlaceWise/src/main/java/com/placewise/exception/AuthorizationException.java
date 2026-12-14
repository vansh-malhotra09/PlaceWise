package com.placewise.exception;

/**
 * Thrown when a user attempts an action they are not authorized to perform.
 * For example, a student trying to call an admin-only service method.
 *
 * <p>This enforces role-based access control (RBAC) at the service layer,
 * not just by hiding UI buttons — so it cannot be bypassed by navigation tricks.</p>
 */
public class AuthorizationException extends PlaceWiseException {

    /**
     * Constructs an AuthorizationException with a human-readable message.
     *
     * @param message describes what action was denied and why
     */
    public AuthorizationException(String message) {
        super(message);
    }
}
