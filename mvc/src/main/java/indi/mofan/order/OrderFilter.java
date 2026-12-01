package indi.mofan.order;

import java.time.LocalDate;

/**
 * @author mofan
 * @date 2026/12/1 15:43
 */
public record OrderFilter(OrderStatus status, LocalDate date) {
}
