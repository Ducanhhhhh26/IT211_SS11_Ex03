package springboot.ex02.service;

import org.springframework.stereotype.Service;
import springboot.ex02.model.CartItem;
import springboot.ex02.model.Product;
import springboot.ex02.model.ShoppingCart;
import springboot.ex02.repository.CartRepository;
import springboot.ex02.repository.ProductRepository;

import java.math.BigDecimal;
import java.util.Optional;

@Service
public class ShoppingCartService {
    private final ProductRepository productRepository;
    private final CartRepository cartRepository;

    public ShoppingCartService(ProductRepository productRepository, CartRepository cartRepository) {
        this.productRepository = productRepository;
        this.cartRepository = cartRepository;
    }

    public ShoppingCart addProductToCart(String userId, Long productId, int quantity) {
        validatePositiveQuantity(quantity);

        Product product = findExistingProduct(productId);
        ShoppingCart cart = cartRepository.findByUserId(userId).orElseGet(() -> new ShoppingCart(userId));

        CartItem existingItem = findCartItem(cart, productId);
        int newQuantity = existingItem == null ? quantity : existingItem.getQuantity() + quantity;
        ensureStock(product, newQuantity);

        if (existingItem == null) {
            cart.getItems().add(new CartItem(productId, quantity));
        } else {
            existingItem.setQuantity(newQuantity);
        }

        recalculateTotal(cart);
        return cartRepository.save(cart);
    }

    public ShoppingCart updateProductQuantity(String userId, Long productId, int newQuantity) {
        validatePositiveQuantity(newQuantity);

        Product product = findExistingProduct(productId);
        ShoppingCart cart = findExistingCart(userId);
        CartItem item = findExistingCartItem(cart, productId);
        ensureStock(product, newQuantity);

        item.setQuantity(newQuantity);
        recalculateTotal(cart);
        return cartRepository.save(cart);
    }

    public ShoppingCart removeProductFromCart(String userId, Long productId) {
        ShoppingCart cart = findExistingCart(userId);
        CartItem existingItem = findCartItem(cart, productId);
        if (existingItem == null) {
            throw new IllegalArgumentException("Product is not in cart");
        }

        cart.getItems().remove(existingItem);
        recalculateTotal(cart);
        return cartRepository.save(cart);
    }

    private ShoppingCart findExistingCart(String userId) {
        return cartRepository.findByUserId(userId)
                .orElseThrow(() -> new IllegalArgumentException("Cart not found"));
    }

    private Product findExistingProduct(Long productId) {
        return productRepository.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("Product not found"));
    }

    private CartItem findExistingCartItem(ShoppingCart cart, Long productId) {
        CartItem item = findCartItem(cart, productId);
        if (item == null) {
            throw new IllegalArgumentException("Product is not in cart");
        }
        return item;
    }

    private CartItem findCartItem(ShoppingCart cart, Long productId) {
        return cart.getItems()
                .stream()
                .filter(item -> item.getProductId().equals(productId))
                .findFirst()
                .orElse(null);
    }

    private void ensureStock(Product product, int requestedQuantity) {
        if (requestedQuantity > product.getStock()) {
            throw new IllegalStateException("Requested quantity exceeds stock");
        }
    }

    private void validatePositiveQuantity(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero");
        }
    }

    private void recalculateTotal(ShoppingCart cart) {
        BigDecimal total = BigDecimal.ZERO;

        for (CartItem item : cart.getItems()) {
            Optional<Product> productOpt = productRepository.findById(item.getProductId());
            Product currentProduct = productOpt.orElseThrow(() ->
                    new IllegalStateException("Product no longer exists: " + item.getProductId()));
            total = total.add(currentProduct.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())));
        }

        cart.setTotalAmount(total);
    }
}
