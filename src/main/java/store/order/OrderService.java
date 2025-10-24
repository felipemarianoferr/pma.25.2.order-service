package store.order;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import store.product.ProductController;
import store.product.ProductOut;

@Service
public class OrderService {

    private static final Logger logger = LoggerFactory.getLogger(OrderService.class);

    @Autowired
    private OrderRepository orderRepository;

    // Feign client do microserviço de produtos
    // Espera-se um método findById(String) retornando ResponseEntity<ProductOut> com price
    @Autowired
    private ProductController productController;

    @Transactional
    public Order create(String idAccount, Order draft) {
        if (draft == null || draft.items() == null || draft.items().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Items are mandatory");
        }
        if (idAccount == null || idAccount.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Account header is mandatory");
        }

        final List<Order.Item> normalized = new ArrayList<>(draft.items().size());
        BigDecimal total = BigDecimal.ZERO;

        for (Order.Item it : draft.items()) {
            if (it == null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid item");
            }
            if (it.idProduct() == null || it.idProduct().isBlank()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Product id is mandatory");
            }
            if (it.quantity() == null || it.quantity() <= 0) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Quantity must be greater than zero");
            }

            // consulta produto
            ResponseEntity<ProductOut> resp = productController.findById(idAccount, it.idProduct());

            if (resp == null || !resp.getStatusCode().is2xxSuccessful() || resp.getBody() == null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Product does not exist: " + it.idProduct());
            }

            BigDecimal unitPrice = new BigDecimal(resp.getBody().price());
            if (unitPrice == null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Product price is missing: " + it.idProduct());
            }

            BigDecimal itemTotal = unitPrice.multiply(BigDecimal.valueOf(it.quantity()))
                                            .setScale(2, RoundingMode.HALF_UP);

            normalized.add(
                Order.Item.builder()
                    .id(null)
                    .idProduct(it.idProduct())
                    .quantity(it.quantity())
                    .total(itemTotal)
                    .build()
            );

            total = total.add(itemTotal);
        }

        total = total.setScale(2, RoundingMode.HALF_UP);

        Order toSave = Order.builder()
            .id(null)
            .idAccount(idAccount)
            .date(LocalDateTime.now())
            .items(normalized)
            .total(total)
            .build();

        Order saved = orderRepository.save(new OrderModel(toSave)).to();

        logger.info("Order created id={}, account={}, total={}", saved.id(), idAccount, saved.total());
        return saved;
    }

    public List<Order> findAllByAccount(String idAccount) {
        return orderRepository.findAllByIdAccountOrderByDateDesc(idAccount)
            .stream()
            .map(OrderModel::to)
            .toList();
    }

    public Order findByIdAndAccount(String id, String idAccount) {
        return orderRepository.findByIdAndIdAccount(id, idAccount)
            .map(OrderModel::to)
            .orElse(null);
    }
}
