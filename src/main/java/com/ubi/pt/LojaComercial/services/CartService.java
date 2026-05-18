package com.ubi.pt.LojaComercial.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.ubi.pt.LojaComercial.repositories.ProductRepository;
import com.ubi.pt.LojaComercial.repositories.UserRepository;
import com.ubi.pt.LojaComercial.entities.ShoppingCart;
import com.ubi.pt.LojaComercial.entities.User;
import com.ubi.pt.LojaComercial.entities.CartItem;
import com.ubi.pt.LojaComercial.entities.Product;

import jakarta.transaction.Transactional;

import java.util.Map;

import com.ubi.pt.LojaComercial.repositories.CartRepository;

@Service
public class CartService {
    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private CartRepository shoppingCartRepository;

    @Transactional
    public void addProductToCart(Long productId, int quantity) {
        // ir buscar o user que esta no security context como user atual
        String email = SecurityContextHolder.getContext().getAuthentication().getName();

        System.out.println(email);

        // ir a base de dados buscar o id do user
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found!"));

        // verificar se existe um carrinho de compras associado ao user
        // se existir ir buscar, se nao criar um novo
        ShoppingCart cart = user.getShoppingCart();
        if (cart == null) {
            cart = new ShoppingCart();
            cart.setUser(user);
            user.setShoppingCart(cart);
        }

        // verificar se o item existe e se esta com o stock certo
        Product prod = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found."));

        if (quantity <= 0) {
            throw new RuntimeException("Quantity must be greater than 0!");
        }

        // verificar se o item ja existe no carrinho
        boolean alreadyExists = false;

        for (CartItem i : cart.getCartItems()) {
            if (i.getProduct().getId().equals(productId)) {
                int futureQuantity = i.getQuantity() + quantity;

                // verificar se quando retirar a quantidade desejada continua com o stock sme ir
                // negativo
                if (futureQuantity > prod.getQuantity()) {
                    throw new RuntimeException("Not enough stock available! Maximum available: " + prod.getQuantity());
                }

                i.setQuantity(futureQuantity);
                alreadyExists = true;
                break;
            }
        }

        // adicionar item ao carrinho, criar um cart item
        if (!alreadyExists) {
            if (quantity > prod.getQuantity()) {
                throw new RuntimeException("Not enough stock available! Maximum available: " + prod.getQuantity());
            }

            CartItem item = new CartItem(prod, cart, quantity);
            cart.getCartItems().add(item);
        }

        // salvar na base de dados
        shoppingCartRepository.save(cart);
    }

    @Transactional
    public void deleteProductFromCart(Long productId, int quantity) {
        // ir buscar o user que esta no security context como user atual
        String email = SecurityContextHolder.getContext().getAuthentication().getName();

        // ir a base de dados buscar o id do user
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found!"));

        // verificar se existe um carrinho de compras associado ao user
        // se existir ir buscar, se nao fazer nada
        ShoppingCart cart = user.getShoppingCart();
        if (cart == null) {
            throw new RuntimeException("Shopping cart not found.");
        }

        // verificar se o item existe no carrinho
        boolean alreadyExists = false;
        CartItem itemToRemove = null;

        for (CartItem i : cart.getCartItems()) {
            if (i.getProduct().getId().equals(productId)) {
                int futureQuantity = i.getQuantity() - quantity;

                if (futureQuantity <= 0) {
                    itemToRemove = i;
                } else {
                    i.setQuantity(futureQuantity);
                }

                alreadyExists = true;
                break;
            }
        }

        // adicionar item ao carrinho, criar um cart item
        if (!alreadyExists) {
            throw new RuntimeException("Product not found in shopping cart");
        }

        if (itemToRemove != null) {
            cart.getCartItems().remove(itemToRemove);
        }

        // salvar na base de dados
        shoppingCartRepository.save(cart);
    }

    public User getAuthenticatedUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found with email: " + email));
    }

    // como eu guardo o shoppingcart direto na venda
    // vou criar um novo para o user de forma a que o outro nao sofra mudancas
    @Transactional
    public void clearCart(long cartId, String email) {
        // buscar i carrinho antigo
        ShoppingCart cart = shoppingCartRepository.findById(cartId)
                .orElseThrow(() -> new RuntimeException("Cart not found."));

        // tiro o user do carrinho para o unico link agora ser a venda ja completa
        cart.setUser(null);
        shoppingCartRepository.saveAndFlush(cart);

        // crio um novo carrinho e dou ao user e agora salvo tudo
        ShoppingCart newCart = new ShoppingCart();
        User user = getAuthenticatedUser(email);

        user.setShoppingCart(newCart);
        newCart.setUser(user);

        userRepository.save(user);
        shoppingCartRepository.save(newCart);
    }

    @Transactional
    public void updateProdQuantity(Map<Long, Integer> prodIds) {
        // salvar os novos produtos
        prodIds.forEach((prodId, quantity) -> {
            Product p = productRepository.findById(prodId)
                    .orElseThrow(() -> new RuntimeException("Product not found with id: " + prodId));

            int newQuant = p.getQuantity() - quantity;

            //preciso verificar de novo, caso dois utilizadores tenho o ultimo do mesmo produto no carro
            //e um deles pague primeiro, o outro nao vai poder comprar
            if (newQuant < 0) {
                throw new IllegalArgumentException("Insufficient stock for product: " + p.getName());
            }

            p.setQuantity(newQuant);
            productRepository.save(p);
        });
    }

}
