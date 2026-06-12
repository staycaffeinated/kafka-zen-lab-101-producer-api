/*
 * Copyright 2026 [CopyrightOwner]
 */
package acme.labs.common.exceptions;

import java.io.Serial;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.server.ResponseStatusException;

/**
 * An UnprocessableEntity exception indicates a well-formed request was
 * received, but could not be successfully processed.
 */
@ResponseStatus(value = HttpStatus.UNPROCESSABLE_CONTENT)
public class UnprocessableEntityException extends ResponseStatusException {

    @Serial
    private static final long serialVersionUID = 2711067751568445348L;

    /**
     * Default Constructor
     */
    public UnprocessableEntityException() {
        super(HttpStatus.UNPROCESSABLE_CONTENT);
    }

    /**
     * Constructor
     */
    public UnprocessableEntityException(Throwable throwable) {
        super(HttpStatus.UNPROCESSABLE_CONTENT, "Unable to process the resource (or entity)", throwable);
    }

    /**
     * Constructor with a reason to add to the exception
     * message as explanation.
     *
     * @param reason the associated reason (optional)
     */
    public UnprocessableEntityException(String reason) {
        super(HttpStatus.UNPROCESSABLE_CONTENT, reason);
    }

    /**
     * Constructor with a reason to add to the exception
     * message as explanation, as well as a nested exception.
     *
     * @param reason the associated reason (optional)
     * @param cause  a nested exception (optional)
     */
    public UnprocessableEntityException(String reason, Throwable cause) {
        super(HttpStatus.UNPROCESSABLE_CONTENT, reason, cause);
    }
}
