package com.example.shop.exception;

/**
 * Unified ResourceNotFoundException with multiple convenient constructors.
 * Put this file at:
 * src/main/java/com/example/shop/exception/ResourceNotFoundException.java
 */
public class ResourceNotFoundException extends RuntimeException {

    private String resource;
    private String field;
    private Long id;

    public ResourceNotFoundException() {
        super();
    }

    /**
     * Simple constructor used in many places: new
     * ResourceNotFoundException("Product not found: " + id)
     */
    public ResourceNotFoundException(String message) {
        super(message);
    }

    /**
     * Optional: include resource type and field/value info
     * Example usage: new ResourceNotFoundException("Product", "sku", "ABC-123")
     */
    public ResourceNotFoundException(String resource, String field, String value) {
        super(String.format("%s not found by %s=%s", resource, field, value));
        this.resource = resource;
        this.field = field;
    }

    /**
     * Optional: include resource type and numeric id
     * Example usage: new ResourceNotFoundException("Product", "id", 123L)
     */
    public ResourceNotFoundException(String resource, String field, Long id) {
        super(String.format("%s not found by %s=%d", resource, field, id));
        this.resource = resource;
        this.field = field;
        this.id = id;
    }

    // getters (if you need them elsewhere)
    public String getResource() {
        return resource;
    }

    public String getField() {
        return field;
    }

    public Long getId() {
        return id;
    }
}
