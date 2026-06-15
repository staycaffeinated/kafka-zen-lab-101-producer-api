package acme.labs.adapters.test;

import acme.labs.domain.edge.out.ProductEventPublisher;

/**
 * Marker interface for in-memory test doubles of ProductEventPublisher.
 * Concrete implementations belong in src/test.
 */
public interface InMemoryEventPublisher extends ProductEventPublisher {}
