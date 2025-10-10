package store.order;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.Accessors;

@Entity
@Table(name = "orders")
@Setter
@Accessors(chain = true, fluent = true)
@NoArgsConstructor
@AllArgsConstructor
public class OrderModel {

    @Id
    @Column(name = "id")
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(name = "id_account", nullable = false)
    private String idAccount;

    @Column(name = "date", nullable = false)
    private LocalDateTime date;

    @Column(name = "total", nullable = false)
    private BigDecimal total;

    @OneToMany(
        mappedBy = "order",
        cascade = CascadeType.ALL,
        orphanRemoval = true,
        fetch = FetchType.LAZY
    )
    private List<OrderItemModel> items;

    public OrderModel(Order o) {
        this.id = o.id();
        this.idAccount = o.idAccount();
        this.date = o.date();
        this.total = o.total();
        if (o.items() != null) {
            this.items = new ArrayList<>(o.items().size());
            for (Order.Item it : o.items()) {
                this.items.add(new OrderItemModel(this, it));
            }
        } else {
            this.items = new ArrayList<>();
        }
    }

    public Order to() {
        List<Order.Item> domainItems = new ArrayList<>();
        if (this.items != null) {
            for (OrderItemModel im : this.items) {
                domainItems.add(im.to());
            }
        }
        return Order.builder()
            .id(this.id)
            .idAccount(this.idAccount)
            .date(this.date)
            .items(domainItems)
            .total(this.total)
            .build();
    }
}
