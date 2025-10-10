package store.order;

import java.util.List;

import store.product.ProductOut;

public class OrderParser {

    // In -> domínio
    public static Order to(OrderIn in) {
        return in == null ? null :
            Order.builder()
                .items(in.items() == null ? null :
                    in.items().stream()
                        .map(OrderParser::toDomainItem)
                        .toList()
                )
                .build();
    }

    private static Order.Item toDomainItem(OrderIn.ItemIn ii) {
        return ii == null ? null :
            Order.Item.builder()
                .id(null)
                .idProduct(ii.idProduct())
                .quantity(ii.quantity())
                .total(null)
                .build();
    }

    // Domínio -> DTO detalhado
    public static OrderOut to(Order o) {
        return o == null ? null :
            OrderOut.builder()
                .id(o.id())
                .date(o.date())
                .items(o.items() == null ? null :
                    o.items().stream()
                        .map(OrderParser::toItemOut)
                        .toList()
                )
                .total(o.total())
                .build();
    }

    private static OrderOut.ItemOut toItemOut(Order.Item i) {
        return i == null ? null :
            new OrderOut.ItemOut(
                i.id(),
                ProductOut.builder().id(i.idProduct()).build(),
                i.quantity(),
                i.total()
            );
    }

    // Listas
    public static List<OrderOut> toOut(List<Order> os) {
        return os == null ? null :
            os.stream().map(OrderParser::to).toList();
    }

    // Domínio -> DTO de resumo
    public static OrderSummaryOut toSummary(Order o) {
        return o == null ? null :
            OrderSummaryOut.builder()
                .id(o.id())
                .date(o.date())
                .total(o.total())
                .build();
    }

    public static List<OrderSummaryOut> toSummary(List<Order> os) {
        return os == null ? null :
            os.stream().map(OrderParser::toSummary).toList();
    }
}
