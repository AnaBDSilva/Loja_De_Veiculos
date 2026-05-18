package com.ubi.pt.LojaComercial.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.ubi.pt.LojaComercial.services.PdfService;
import com.ubi.pt.LojaComercial.services.CartService;
import com.ubi.pt.LojaComercial.services.OrderService;
import com.ubi.pt.LojaComercial.entities.CartItem;
import com.ubi.pt.LojaComercial.entities.ShoppingCart;
import com.ubi.pt.LojaComercial.entities.User;
import com.ubi.pt.LojaComercial.entities.Order;

import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
public class ReceiptController {
    @Autowired
    private PdfService pdfService;

    @Autowired
    private CartService cartService;

    @Autowired
    private OrderService orderService;

    @PostMapping("/receipt/download")
    public ResponseEntity<?> downloadReceipt(@RequestBody Map<String, String> payload) {
        try {
            // antes de iniciaar o processo de compra verificar se a data bate certo e se da
            // para pagar
            String expiryDate = payload.get("expiry");
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM/yyyy");

            if (expiryDate == null || expiryDate.trim().isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("error", "Expiry date is required"));
            }

            try {
                YearMonth yearMonth = YearMonth.parse(expiryDate, formatter);
                YearMonth now = YearMonth.now();

                if (yearMonth.isBefore(now)) {
                    return ResponseEntity.badRequest().body(Map.of("error", "The payment card is expired."));
                }
            } catch (DateTimeParseException e) {
                return ResponseEntity.badRequest().body(Map.of("error", "Invalid format. Use the format MM/yyyy."));
            }

            // buscar o user que esta loggado
            String email = SecurityContextHolder.getContext().getAuthentication().getName();
            User user = cartService.getAuthenticatedUser(email);

            // tirar o carro de compras
            ShoppingCart cart = user.getShoppingCart();

            // verificar se temos tudo
            if (cart == null || cart.getCartItems() == null || cart.getCartItems().isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("error", "The cart is empty."));
            }

            // vamos juntar os pordutos de dentro do carrinho
            List<Map<String, Object>> itensHTML = new ArrayList<>();
            double totalToPay = 0.0;

            Map<Long, Integer> prodIds = new HashMap<>();

            for (CartItem item : cart.getCartItems()) {
                Map<String, Object> itemMap = new HashMap<>();

                String prodname = item.getProduct().getName();
                int prodquantity = item.getQuantity();
                double prodprice = item.getProduct().getPrice();
                double totalprodprice = prodprice * prodquantity;

                totalToPay += totalprodprice;

                itemMap.put("prodname", prodname);
                itemMap.put("prodquantity", prodquantity);
                itemMap.put("prodprice", String.format("%.2f€", prodprice));
                itemMap.put("totalprodprice", String.format("%.2f€", totalprodprice));

                itensHTML.add(itemMap);

                // map a list with product id and quantity
                prodIds.put(item.getProduct().getId(), prodquantity);
            }

            // dados de pagamento com taxas e afins
            double tax = 0.0;
            double totalTax = totalToPay * (tax / 100);
            double shipping = 10.00;
            double grandTotal = totalToPay + totalTax + shipping;
            LocalDateTime date = LocalDateTime.now();
            
            cartService.updateProdQuantity(prodIds);

            // criar o objeto venda e guardar
            Order order = orderService.createOrderFromCart(cart, user, payload, grandTotal, date);


            // iniciar o mapa onde vamos por todos os dados
            Map<String, Object> receiptData = new HashMap<>();
            String dateStr = date.format(DateTimeFormatter.ofPattern("yyyy-MM-dd 'at' HH:mm"));

            // dados iniciais do recibo
            receiptData.put("receiptId", "RCP-" + order.getId());
            receiptData.put("date", dateStr);

            // dados do cliente
            String clientName = payload.getOrDefault("customerName", user.getUsername());
            receiptData.put("clientName", clientName);
            receiptData.put("clientEmail", email);
            receiptData.put("orderId", "ORD-" + order.getId());
            receiptData.put("itens", itensHTML);

            receiptData.put("subtotal", String.format("%.2f€", totalToPay));
            receiptData.put("tax", String.format("%.1f", tax));
            receiptData.put("totalTax", String.format("%.2f€", totalTax));
            receiptData.put("shipping", String.format("%.2f€", shipping));
            receiptData.put("grandTotal", String.format("%.2f€", grandTotal));

            // tratar dos dados do pagamento com cuidado
            String cardNumber = payload.get("cardNumber");
            String paymentMethod = "Visa ending in 0000";
            if (cardNumber != null && cardNumber.replaceAll("\\s+", "").length() >= 4) {
                String cleanNumber = cardNumber.replaceAll("\\s+", "");
                String lastDigits = cleanNumber.substring(cleanNumber.length() - 4);
                paymentMethod = "Card ending in " + lastDigits;
            }
            receiptData.put("paymentMethod", paymentMethod);

            byte[] pdfBytes = pdfService.generateReceiptPdf(receiptData);

            // adicionar o pagamento a order
            order.setExpiryDate(expiryDate);
            order.setPaymentMethod(paymentMethod);
            // salvar os bytes do pdf na base de dados
            order.setReceiptPdf(pdfBytes);

            // atualizar a venda
            orderService.saveOrder(order);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_PDF);

            headers.setContentDispositionFormData("attachment", "receipt-" + order.getId() + ".pdf");

            return ResponseEntity.ok()
                    .headers(headers)
                    .body(pdfBytes);

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().build();
        }
    }
}
