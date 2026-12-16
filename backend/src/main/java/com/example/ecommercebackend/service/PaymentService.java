package com.example.ecommercebackend.service;

import com.example.ecommercebackend.anotation.NotNullParam;
import com.example.ecommercebackend.config.EncryptionUtils;
import com.example.ecommercebackend.dto.PaymentCreditCardRequestDto;
import com.example.ecommercebackend.dto.PaymentRefundCreateDto;
import com.example.ecommercebackend.dto.RefundCreateDto;
import com.example.ecommercebackend.dto.*;
import com.example.ecommercebackend.dto.OrderCreateDto;
import com.example.ecommercebackend.dto.OrderItemCreateDto;
import com.example.ecommercebackend.dto.OrderItemRefundDto;
import com.example.ecommercebackend.entity.Payment;
import com.example.ecommercebackend.entity.Card;
import com.example.ecommercebackend.entity.Invoice;
import com.example.ecommercebackend.entity.Order;
import com.example.ecommercebackend.entity.OrderItem;
import com.example.ecommercebackend.entity.OrderStatus;
import com.example.ecommercebackend.entity.Product;
import com.example.ecommercebackend.entity.Sell;
import com.example.ecommercebackend.entity.Customer;
import com.example.ecommercebackend.exception.BadRequestException;
import com.example.ecommercebackend.exception.NotFoundException;
import com.example.ecommercebackend.exception.ResourceAlreadyExistException;
import com.example.ecommercebackend.repository.PaymentRepository;
import com.example.ecommercebackend.service.InvoiceService;
import com.example.ecommercebackend.service.MerchantService;
import com.example.ecommercebackend.service.CardService;
import com.example.ecommercebackend.service.OrderService;
import com.example.ecommercebackend.service.SellService;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class PaymentService {
    private static final Logger log = LoggerFactory.getLogger(PaymentService.class);
    private final OrderService orderService;
    private final PaymentRepository paymentRepository;
    private final SellService sellService;
    private final CardService cardService;
    private final MerchantService merchantService;

    @Value("${domain.name}")
    private String domainName;

    public PaymentService(OrderService orderService, PaymentRepository paymentRepository, SellService sellService, CardService cardService, MerchantService merchantService) {
        this.orderService = orderService;
        this.paymentRepository = paymentRepository;
        this.sellService = sellService;
        this.cardService = cardService;
        this.merchantService = merchantService;
    }

    public String processIBAN(@NotNullParam OrderCreateDto orderCreateDto){
        Order order = orderService.createOrder(orderCreateDto);

        System.out.println("payment 10");
        String conversationId = UUID.randomUUID().toString();
        Payment payment = new Payment(
                order.getFirstName(),
                order.getLastName(),
                order.getUsername(),
                order.getPhoneNumber(),
                order.getCountry(),
                order.getCity(),
                order.getPostalCode(),
                orderCreateDto.getPaymentCreditCardRequestDto().getCreditCardRequestDto().getCardHolderName(),
                conversationId,
                "İslem Baslatılıyor-"+UUID.randomUUID().toString(),
                BigDecimal.ZERO,
                "İşlem Başlatılıyor-"+UUID.randomUUID().toString(),
                Payment.PaymentMethod.IBAN,
                order,
                Payment.PaymentStatus.CHECKED
        );

        paymentRepository.save(payment);
        return "Sipariş kaydedildi, Onay işleminden itibaren kargoya verilecektir!";
    }

    public String checkedIBAN(String orderCode,Boolean check){
        Order order = orderService.findByOrderCode(orderCode);
        if(check){
            order.getPayments().setPaymentStatus(Payment.PaymentStatus.SUCCESS);
            orderService.save(order);
            return "Sipariş onaylandı!";
        } else{
            order.getPayments().setPaymentStatus(Payment.PaymentStatus.FAILED);
            orderService.save(order);
            return "Sipariş Reddedildi!";
        }
    }

    /**
     * Ödeme sağlayıcısı yoktur: kart bilgisi ne olursa olsun ödeme başarılı sayılır,
     * sipariş otomatik olarak onaylanır. Kart bilgileri kaydedilmez.
     * @return oluşturulan siparişin kodu
     */
    @Transactional
    public String processCreditCardPayment(@NotNullParam OrderCreateDto orderCreateDto) {
        Order order = orderService.createOrder(orderCreateDto);

        Payment payment = new Payment(
                order.getFirstName(),
                order.getLastName(),
                order.getUsername(),
                order.getPhoneNumber(),
                order.getCountry(),
                order.getCity(),
                order.getPostalCode(),
                orderCreateDto.getPaymentCreditCardRequestDto().getCreditCardRequestDto().getCardHolderName(),
                UUID.randomUUID().toString(),
                "PAYMENT-" + UUID.randomUUID(),
                BigDecimal.ZERO,
                "TransactionId-" + UUID.randomUUID(),
                Payment.PaymentMethod.CREDIT_CARD,
                order,
                Payment.PaymentStatus.PROCESS
        );
        Payment savePayment = paymentRepository.save(payment);
        order.setPayments(savePayment);

        BigDecimal totalPrice = order.getTotalPrice();
        savePayment.setTotalAmount(totalPrice);
        order.setCustomerPrice(totalPrice);

        completePayment(savePayment, order);
        return order.getOrderCode();
    }

    private void completePayment(Payment payment, Order order) {
        payment.setPaymentStatus(Payment.PaymentStatus.SUCCESS);
        payment.setPaymentId("PAYMENT-" + UUID.randomUUID());
        paymentRepository.save(payment);

        if (order.getCustomerCoupon() != null) {
            order.getCustomerCoupon().setUsed(true);
            order.getCustomerCoupon().setUsedAt(Instant.now());
            order.getCustomerCoupon().getCoupon().setTimesUsed(order.getCustomerCoupon().getCoupon().getTimesUsed() + 1);
        }

        Set<Sell> sells = new HashSet<>();
        for (OrderItem orderItem : order.getOrderItems()) {
            sells.add(sellService.save(orderItem, new OrderItemTansactionId(
                    String.valueOf(orderItem.getId()),
                    "TRX-" + UUID.randomUUID(),
                    orderItem.getPrice(),
                    orderItem.getDiscountPrice(),
                    order.getOrderCode()
            )));
        }
        payment.setSells(sells);

        Invoice invoice = order.getInvoice();
        invoice.setPayment(payment);

        OrderStatus orderStatus = order.getOrderStatus();
        orderStatus.setStatus(OrderStatus.Status.APPROVED);
        orderStatus.setColor(OrderStatus.Color.GREEN);
        orderService.updateOrderStatus(orderStatus);

        if (order.getUser() instanceof Customer customer) {
            Card card = cardService.findByCustomer(customer);
            card.getItems().clear();
            card.setCoupon(null);
            cardService.save(card);
        }

    }


    public BigDecimal maxRefund(@NotNullParam String orderCode){
        Order order = orderService.findByOrderCode(orderCode);
        return order.getTotalPrice().subtract(order.getRefundPrice());
    }


    /*
    %100 iade senaryosu

Parça iade (partial refund)

Fazla tutar talebi (geçersiz olmalı)

Kuruş farkı olan geçerli istek

Kuruş farkı toleransı aşan geçersiz istek
     */

    public String refund(PaymentRefundCreateDto orderItemRefund) {
        Order order = orderService.findByOrderCode(orderItemRefund.getOrderCode());

        if (!order.getPayments().getPaymentStatus().equals(Payment.PaymentStatus.SUCCESS))
            throw new BadRequestException("Bu sipariş üzerinde iade veya iptal işlemi zaten yapılmıştır!");

        BigDecimal tolerance = new BigDecimal("0.01");
        BigDecimal requestedRefund = orderItemRefund.getRefundAmount().setScale(2, RoundingMode.HALF_UP);

        // Toplam iade miktarının müşteri ödemesini aşmadığını kontrol et
        BigDecimal newTotalRefunded = order.getRefundPrice().add(requestedRefund).setScale(2, RoundingMode.HALF_UP);
        if (newTotalRefunded.compareTo(order.getTotalPrice()) > 0) {
            throw new BadRequestException("Toplam iade miktarı, Ödeme alınan tutarı aşamaz.");
        }

        String refundTransactionId = "REFUND-" + UUID.randomUUID();

        order.setRefundPrice(order.getRefundPrice().add(orderItemRefund.getRefundAmount()));

        BigDecimal difference = order.getTotalPrice().subtract(order.getRefundPrice()).abs();

        if (difference.compareTo(tolerance) <= 0) {
            // Tutar tamamen iade edilmiş ama ürünler eksik iade edilmiş

            order.getPayments().setPaymentStatus(Payment.PaymentStatus.REFUNDED);
        } else {
            // Hem ürün hem para kısmı eksik iade edilmiş
            order.getPayments().setPaymentStatus(Payment.PaymentStatus.PARTIAL_REFUNDED);
        }


        Set<Sell> refundSells = order.getRefundOrderItems().stream()
                .map(item -> sellService.saveRefund(item, new OrderItemTansactionId(
                        String.valueOf(item.getId()),
                        refundTransactionId,
                        item.getPrice(),
                        item.getDiscountPrice(),
                        orderItemRefund.getOrderCode()
                )))
                .collect(Collectors.toSet());

        order.getPayments().setRefundSells(refundSells);
        orderService.save(order);

        return "İade başarıyla yapıldı: " + orderItemRefund.getRefundAmount();
    }

    public String cancel(String orderCode){
        Order order = orderService.findByOrderCode(orderCode);
        if (!order.getPayments().getPaymentStatus().equals(Payment.PaymentStatus.SUCCESS))
            throw new BadRequestException("Ödeme zaten başarısız!");

        String cancelTransactionId = "CANCEL-" + UUID.randomUUID();
        order.getOrderStatus().setColor(OrderStatus.Color.RED);
        order.getPayments().setPaymentStatus(Payment.PaymentStatus.CANCEL);

        order.setRefundPrice(order.getCustomerPrice());
        Order save = orderService.save(order);

        Set<Sell> refundSells = save.getRefundOrderItems().stream()
                .map(item -> sellService.saveCancel(item, new OrderItemTansactionId(
                        String.valueOf(item.getId()),
                        cancelTransactionId,
                        item.getPrice(),
                        item.getDiscountPrice(),
                        orderCode
                )))
                .collect(Collectors.toSet());

        order.getPayments().setRefundSells(refundSells);
        orderService.save(order);

        return "Sipariş iptali başarılıdır. " + order.getCustomerPrice();
    }

    private Payment findByConversationId(String conversationId) {
        return paymentRepository.findByConversationId(conversationId).orElseThrow(()-> new NotFoundException("Geçersiz Ödeme işlemi"));
    }




}
