/*
 * Copyright 2026 [CopyrightOwner]
 */
package acme.labs.common.traits;

/**
 * A trait for objects that have resourceId's
 */
public interface ResourceIdAware<T> {
    T getResourceId();
}
