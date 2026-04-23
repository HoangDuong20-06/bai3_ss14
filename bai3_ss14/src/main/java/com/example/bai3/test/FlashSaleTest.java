package com.example.bai3.test;

import com.example.bai3.model.Product;
import com.example.bai3.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class FlashSaleTest implements CommandLineRunner {

    @Autowired
    private OrderService orderService;

    @Override
    public void run(String... args) throws Exception {
        System.out.println("=== BÀI TEST FLASH SALE CONCURRENCY ===");
        
        Product iphone = orderService.getProductById(1L);
        if (iphone == null) {
            System.out.println("Vui lòng tạo sản phẩm iPhone 15 với ID=1 và stock=5 trong database trước khi chạy test!");
            return;
        }
        
        System.out.printf("Sản phẩm: %s, Tồn kho ban đầu: %d%n", iphone.getName(), iphone.getStock());
        
        Thread[] threads = new Thread[10];
        
        for (int i = 0; i < 10; i++) {
            final int threadId = i;
            threads[i] = new Thread(() -> {
                try {
                    String result = orderService.createOrder(1L, 1);
                    System.out.printf("Thread %d: %s%n", threadId, result);
                    Thread.sleep(100);
                } catch (Exception e) {
                    System.out.printf("Thread %d: Lỗi - %s%n", threadId, e.getMessage());
                }
            });
        }
        
        for (Thread thread : threads) {
            thread.start();
        }
        
        for (Thread thread : threads) {
            thread.join();
        }
        
        Product finalProduct = orderService.getProductById(1L);
        System.out.printf("Tồn kho cuối cùng: %d%n", finalProduct.getStock());
        System.out.println("=== KẾT THÚC TEST ===");
    }
}
