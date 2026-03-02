package com.sree.SpringEcom.service;

import com.sree.SpringEcom.model.DTO.OrderItemRequest;
import com.sree.SpringEcom.model.DTO.OrderItemResponse;
import com.sree.SpringEcom.model.DTO.OrderRequest;
import com.sree.SpringEcom.model.DTO.OrderResponse;
import com.sree.SpringEcom.model.Order;
import com.sree.SpringEcom.model.OrderItem;
import com.sree.SpringEcom.model.Product;
import com.sree.SpringEcom.repo.OrderRepo;
import com.sree.SpringEcom.repo.ProductRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class OrderService {
    @Autowired
    private ProductRepo productRepo;
    @Autowired
    private  OrderRepo orderRepo;

    public OrderResponse placeOrder(OrderRequest request) {
        Order order = new Order();
        String orderId = "ORD" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        order.setOrderId(orderId);
        order.setCustomerName(request.customerName());
        order.setEmail(request.email());
        order.setStatus("PLACED");
        order.setOrderDate(LocalDate.now());

        List<OrderItem> orderItems = new ArrayList<>();
        for(OrderItemRequest itemReq : request.items()) {
            Product product = productRepo.findById(itemReq.productId()).orElseThrow(() -> new RuntimeException("Product not found"));
            product.setStockQuantity(product.getStockQuantity()-itemReq.quantity());
            productRepo.save(product);
            OrderItem item = OrderItem.builder()
                    .product(product)
                    .quantity(itemReq.quantity())
                    .totalPrice(product.getPrice().multiply(new java.math.BigDecimal(itemReq.quantity())))
                    .order(order)
                    .build();
            orderItems.add(item);
        }
        order.setOrderitems(orderItems);
        Order savedOrder=orderRepo.save(order);
        List<OrderItemResponse> ItemResponses = new ArrayList<>();
        for(OrderItem item : savedOrder.getOrderitems()) {
            OrderItemResponse orderItemResponse= new OrderItemResponse(item.getProduct().getName(),
                    item.getQuantity(),
                    item.getTotalPrice());
            ItemResponses.add(orderItemResponse);
        }

        OrderResponse orderResponse = new OrderResponse(savedOrder.getOrderId(),
                savedOrder.getCustomerName(),
                savedOrder.getEmail(),
                savedOrder.getStatus(),
                savedOrder.getOrderDate(),
                ItemResponses);

        return orderResponse;
    }

    public List<OrderResponse> getAllOrders() {
            List<Order> orders = orderRepo.findAll();
            List<OrderResponse> orderResponses = new ArrayList<>();
            for(Order order : orders) {
                List<OrderItemResponse> itemResponses = new ArrayList<>();
                for(OrderItem item : order.getOrderitems()) {
                    OrderItemResponse orderItemResponse = new OrderItemResponse(
                            item.getProduct().getName(),
                            item.getQuantity(),
                            item.getTotalPrice()
                    );
                    itemResponses.add(orderItemResponse);
                }
                OrderResponse orderResponse = new OrderResponse(
                        order.getOrderId(),
                        order.getCustomerName(),
                        order.getEmail(),
                        order.getStatus(),
                        order.getOrderDate(),
                        itemResponses
                );
                orderResponses.add(orderResponse);
            }
            return orderResponses;
    }
}
