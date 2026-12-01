package indi.mofan.order;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

/**
 * @author mofan
 * @date 2026/12/1 15:43
 */
@RestController
public class OrderController {

    @GetMapping("/api/orders")
    public OrderFilter orders(@RequestParam("status") OrderStatus status,
                              @RequestParam(name = "date", required = false) LocalDate date) {
        return new OrderFilter(status, date);
    }
}
