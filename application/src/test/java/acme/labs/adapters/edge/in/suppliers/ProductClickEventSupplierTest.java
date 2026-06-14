package acme.labs.adapters.edge.in.suppliers;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class ProductClickEventSupplierTest {

    ProductClickEventSupplier supplier = new ProductClickEventSupplier();

    @Test
    void smokeTest() {
        supplier.sampleOfProductViewedEvent(20).forEach(System.out::println);
    }

    @Nested
    class ProductViewedEventUseCases {
        @Test
        void shouldGenerateValidProductViewedEvent() {
            var event = supplier.productViewedEvent();
            assertThat(event).isNotNull();
            assertThat(event.getProduct()).isNotNull();
            assertThat(event.getContext()).isNotNull();
        }

        @Test
        void shouldGenerateValidSampleOfProductViewedEvent() {
            var events = supplier.sampleOfProductViewedEvent(10);
            assertThat(events).isNotNull();
            assertThat(events).hasSize(10);
        }

        @Test
        void shouldGenerateValidSampleOfProductViewedEventWithZero() {
            var events = supplier.sampleOfProductViewedEvent(0);
            assertThat(events).isNotNull();
            assertThat(events).isEmpty();
        }

        @Test
        void shouldGenerateValidSampleOfProductViewedEventWithNegative() {
            var events = supplier.sampleOfProductViewedEvent(-1);
            assertThat(events).isNotNull();
            assertThat(events).isEmpty();
        }
    }

    @Nested
    class ProductAddedToCartEventUseCases {
        @Test
        void shouldGenerateValidProductAddedToCartEvent() {
            var event = supplier.productAddedToCartEvent();
            assertThat(event).isNotNull();
            assertThat(event.getProductId()).isNotNull();
            assertThat(event.getMetadata()).isNotNull();
        }

        @Test
        void shouldGenerateValidSampleOfProductAddedToCartEvent() {
            var events = supplier.sampleOfProductAddedToCartEvent(3);
            assertThat(events).isNotNull();
            assertThat(events).hasSize(3);
        }

        @Test
        void shouldGenerateValidSampleOfProductAddedToCartEventWithZero() {
            var events = supplier.sampleOfProductAddedToCartEvent(0);
            assertThat(events).isNotNull();
            assertThat(events).isEmpty();
        }

        @Test
        void shouldGenerateValidSampleOfProductAddedToCartEventWithNegative() {
            var events = supplier.sampleOfProductAddedToCartEvent(-1);
            assertThat(events).isNotNull();
            assertThat(events).isEmpty();
        }
    }
}
