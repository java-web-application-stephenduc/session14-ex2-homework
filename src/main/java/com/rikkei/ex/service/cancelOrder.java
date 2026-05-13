package com.rikkei.ex.service;

import com.rikkei.ex.entity.Order;
import com.rikkei.ex.entity.Product;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.SessionFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class cancelOrder {
    private final SessionFactory sessionFactory;

    @Autowired
    public cancelOrder(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    public void cancelOrder(Long orderId) {
        Session session = sessionFactory.openSession();
        Transaction tx = null;

        try {
            tx = session.beginTransaction();

            Order order = session.find(Order.class, orderId);
            if (order == null) {
                throw new Exception("Order not found");
            }
            if (order.getProductId() == null) {
                throw new Exception("Order product is null");
            }

            order.setStatus("CANCELLED");

            Product product = session.find(Product.class, order.getProductId());
            if (product == null) {
                throw new Exception("Product not found");
            }
            product.setStock(product.getStock() + order.getQuantity());

            tx.commit();
        } catch (Exception e) {
            if (tx != null) {
                try {
                    tx.rollback();
                } catch (Exception rollbackEx) {
                    System.out.println("Rollback failed: " + rollbackEx.getMessage());
                }
            }
            System.out.println("Loi: " + e.getMessage());
        } finally {
            session.close();
        }
    }
}