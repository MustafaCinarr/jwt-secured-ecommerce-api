package com.mustafacinar.ecommerce.api.order;

import com.mustafacinar.ecommerce.api.order.dto.OrderResponse;
import com.mustafacinar.ecommerce.application.order.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    /*
     * Siparişi tamamla
     */

    @PostMapping("/place/{customerId}")
    public OrderResponse place(@PathVariable Long customerId) {
        var order = orderService.placeOrder(customerId);
        return orderService.toResponse(order);
    }

    // GetOrderForCode
    @GetMapping("/code/{orderCode}")
    public OrderResponse getForCode(@PathVariable String orderCode) {
        return orderService.getOrderForCode(orderCode);
    }

    // GetAllOrdersForCustomer
    @GetMapping("/customer/{customerId}")
    public List<OrderResponse> getAllForCustomer(@PathVariable Long customerId) {
        return orderService.getAllOrdersForCustomer(customerId);
    }
}
