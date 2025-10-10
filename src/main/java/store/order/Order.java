package store.order;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import lombok.Builder;
import lombok.Data;
import lombok.experimental.Accessors;

@Builder
@Data
@Accessors(fluent = true, chain = true)
public class Order {

    private String id;
    private String idAccount;
    private LocalDateTime date;
    private List<Item> items;
    private BigDecimal total;

    @Builder
    @Data
    @Accessors(fluent = true, chain = true)
    public static class Item {
        private String id;
        private String idProduct;
        private Integer quantity;
        private BigDecimal total;
    }
}
