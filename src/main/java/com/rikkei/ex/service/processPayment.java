package com.rikkei.ex.service;

import com.rikkei.ex.entity.Order;
import com.rikkei.ex.entity.Wallet;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class processPayment {
    private final SessionFactory sessionFactory;

    @Autowired
    public processPayment(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    public void processPayment(Long orderId, Long walletId, double totalAmount) {
        Session session = sessionFactory.openSession();
        Transaction tx = null;
        try {
            tx = session.beginTransaction();

            Order order = session.find(Order.class, orderId);
            if (order == null) {
                throw new IllegalArgumentException("Order not found: " + orderId);
            }

            Wallet wallet = session.find(Wallet.class, walletId);
            if (wallet == null) {
                throw new IllegalArgumentException("Wallet not found: " + walletId);
            }
            if (wallet.getBalance() < totalAmount) {
                throw new IllegalArgumentException("Insufficient balance");
            }

            wallet.setBalance(wallet.getBalance() - totalAmount);

            order.setStatus("PAID");

            tx.commit();
        } catch (Exception e) {
            if (tx != null) {
                try {
                    tx.rollback();
                } catch (Exception rollbackEx) {
                    System.out.println("Rollback failed: " + rollbackEx.getMessage());
                }
            }
            System.out.println("Lỗi hệ thống: " + e.getMessage());
        } finally {
            session.close();
        }
    }
}
