package com.firstclub.membership.service;

/**
 * Base for business-rule failures. Carries an HTTP-ish {@code status} so the API
 * layer can map exceptions to responses without instanceof chains.
 */
public class DomainException extends RuntimeException {
    private final int status;

    public DomainException(int status, String message) {
        super(message);
        this.status = status;
    }

    public int status() {
        return status;
    }

    /** 404 */
    public static DomainException notFound(String what) {
        return new DomainException(404, what + " not found");
    }

    /** 400 */
    public static DomainException invalid(String message) {
        return new DomainException(400, message);
    }

    /** 409 */
    public static DomainException conflict(String message) {
        return new DomainException(409, message);
    }
}
