package store.order;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.Accessors;

@Entity
@Table(name = "order_item")
@Setter
@Accessors(chain = true, fluent = true)
@NoArgsConstructor
@AllArgsConstructor
public class OrderItemModel {

    @Id
    @Column(name = "id")
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_order", nullable = false)
    private OrderModel order;

    @Column(name = "id_product", nullable = false)
    private String idProduct;

    @Column(name = "quantity", nullable = false)
    private Integer quantity;

    @Column(name = "total", nullable = false)
    private BigDecimal total;

    public OrderItemModel(OrderModel order, Order.Item i) {
        this.id = i.id();
        this.order = order;
        this.idProduct = i.idProduct();
        this.quantity = i.quantity();
        this.total = i.total();
    }

    public Order.Item to() {
        return Order.Item.builder()
            .id(this.id)
            .idProduct(this.idProduct)
            .quantity(this.quantity)
            .total(this.total)
            .build();
    }
}
