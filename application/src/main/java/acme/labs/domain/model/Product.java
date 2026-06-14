package acme.labs.domain.model;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.Set;

@Data
@Builder
public class Product {

    private String productId;
    private String sku;
    private String name;
    private String slug;
    private String category;
    private String subCategory;
    private String brand;
    private BigDecimal priceCents;
    private String priceCurrency;
    private boolean isInStock;
    private Long inventoryCount;
    private BigDecimal ratingAverage;
    private BigInteger ratingCount;
    private Set<String> tags;
    private String imageUrl;
}
