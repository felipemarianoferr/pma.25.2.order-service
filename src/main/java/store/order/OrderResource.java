package store.order;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
public class OrderResource implements OrderController {

    @Autowired
    private OrderService orderService;

    @Override
    public ResponseEntity<OrderOut> create(String idAccount, OrderIn in) {
        final Order order = OrderParser.to(in);
        final Order saved = orderService.create(idAccount, order);

        return ResponseEntity
            .created(
                ServletUriComponentsBuilder.fromCurrentRequest()
                    .path("/{id}")
                    .buildAndExpand(saved.id())
                    .toUri()
            )
            .body(OrderParser.to(saved));
    }

    @Override
    public ResponseEntity<List<OrderSummaryOut>> findAll(String idAccount) {
        final List<Order> orders = orderService.findAllByAccount(idAccount);
        return ResponseEntity.ok(OrderParser.toSummary(orders));
    }

    @Override
    public ResponseEntity<OrderOut> findById(String idAccount, String id) {
        final Order found = orderService.findByIdAndAccount(id, idAccount);
        if (found == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        return ResponseEntity.ok(OrderParser.to(found));
    }
}
