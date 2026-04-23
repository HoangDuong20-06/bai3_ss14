package com.example.bai3.service;

import com.example.bai3.model.Order;
import com.example.bai3.model.Product;
import lombok.RequiredArgsConstructor;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import jakarta.persistence.OptimisticLockException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class OrderService {
    private final SessionFactory sessionFactory;

    public String createOrder(Long productId, Integer quantity) {
        Session session = sessionFactory.openSession();
        Transaction transaction = session.beginTransaction();

        try {
            // 1. Kiểm tra tồn kho
            Product product = session.get(Product.class, productId);
            if (product == null) {
                transaction.rollback();
                return "Sản phẩm không tồn tại!";
            }

            // 2. Kiểm tra đủ hàng không
            if (product.getStock() < quantity) {
                transaction.rollback();
                return "Hết hàng!";
            }

            // 3. Trừ số lượng kho
            product.setStock(product.getStock() - quantity);

            // 4. Tạo đơn hàng
            Order order = new Order();
            order.setProductId(productId);
            order.setQuantity(quantity);
            order.setStatus("THANH_CONG");

            // 5. Lưu vào database
            session.merge(product);
            session.persist(order);

            // 6. Commit transaction
            transaction.commit();
            return String.format("Đặt hàng thành công! Đơn hàng ID: %d", order.getId());

        } catch (OptimisticLockException e) {
            // Xử lý tranh chấp concurrency
            if (transaction != null && transaction.getStatus().canRollback()) {
                transaction.rollback();
            }
            return "Hệ thống đang bận, vui lòng thử lại sau!";
            
        } catch (Exception e) {
            // Xử lý lỗi khác
            if (transaction != null && transaction.getStatus().canRollback()) {
                transaction.rollback();
            }
            return "Lỗi hệ thống: " + e.getMessage();
        } finally {
            session.close();
        }
    }

    /**
     * Hủy đơn hàng và hoàn trả tồn kho
     * @param orderId ID đơn hàng
     * @return Thông báo kết quả
     */
    public String cancelOrder(Long orderId) {
        Session session = sessionFactory.openSession();
        Transaction transaction = session.beginTransaction();

        try {
            Order order = session.get(Order.class, orderId);
            if (order == null) {
                transaction.rollback();
                return "Đơn hàng không tồn tại!";
            }

            Product product = session.get(Product.class, order.getProductId());
            if (product == null) {
                transaction.rollback();
                return "Sản phẩm không tồn tại!";
            }

            // Cập nhật trạng thái đơn hàng
            order.setStatus("DA_HUY");
            
            // Hoàn trả số lượng sản phẩm vào kho
            product.setStock(product.getStock() + order.getQuantity());

            session.merge(order);
            session.merge(product);

            transaction.commit();
            return String.format("Hủy đơn hàng thành công! Đơn hàng ID: %d, Hoàn kho: %d sản phẩm", orderId, order.getQuantity());

        } catch (OptimisticLockException e) {
            if (transaction != null && transaction.getStatus().canRollback()) {
                transaction.rollback();
            }
            return "Hệ thống đang bận, vui lòng thử lại sau!";
            
        } catch (Exception e) {
            if (transaction != null && transaction.getStatus().canRollback()) {
                transaction.rollback();
            }
            return "Lỗi khi hủy đơn hàng: " + e.getMessage();
        } finally {
            session.close();
        }
    }

    /**
     * Lấy thông tin đơn hàng
     */
    public Order getOrderById(Long orderId) {
        Session session = sessionFactory.openSession();
        try {
            return session.get(Order.class, orderId);
        } finally {
            session.close();
        }
    }

    /**
     * Lấy thông tin sản phẩm
     */
    public Product getProductById(Long productId) {
        Session session = sessionFactory.openSession();
        try {
            return session.get(Product.class, productId);
        } finally {
            session.close();
        }
    }
}
