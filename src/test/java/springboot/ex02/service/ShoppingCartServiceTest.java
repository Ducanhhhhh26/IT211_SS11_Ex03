package springboot.ex02.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import springboot.ex02.model.CartItem;
import springboot.ex02.model.Product;
import springboot.ex02.model.ShoppingCart;
import springboot.ex02.repository.CartRepository;
import springboot.ex02.repository.ProductRepository;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ShoppingCartServiceTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private CartRepository cartRepository;

    @InjectMocks
    private ShoppingCartService shoppingCartService;

    private Product product;

    @BeforeEach
    void setUp() {
        product = new Product(1L, "Product X", new BigDecimal("100.00"), 10);
    }

    @Test
    void addProductToCart_shouldCreateNewCartWhenNotFound() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(cartRepository.findByUserId("u1")).thenReturn(Optional.empty());
        when(cartRepository.save(org.mockito.ArgumentMatchers.any(ShoppingCart.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ShoppingCart result = shoppingCartService.addProductToCart("u1", 1L, 2);

        ArgumentCaptor<ShoppingCart> cartCaptor = ArgumentCaptor.forClass(ShoppingCart.class);
        verify(cartRepository).save(cartCaptor.capture());
        ShoppingCart saved = cartCaptor.getValue();

        assertEquals("u1", saved.getUserId());
        assertEquals(1, saved.getItems().size());
        assertEquals(2, saved.getItems().get(0).getQuantity());
        assertEquals(new BigDecimal("200.00"), saved.getTotalAmount());
        assertEquals(saved.getTotalAmount(), result.getTotalAmount());
    }

    @Test
    void addProductToCart_shouldIncreaseQuantityForExistingItem() {
        ShoppingCart cart = new ShoppingCart("u1");
        cart.setItems(new ArrayList<>(List.of(new CartItem(1L, 3))));

        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(cartRepository.findByUserId("u1")).thenReturn(Optional.of(cart));
        when(cartRepository.save(cart)).thenReturn(cart);

        ShoppingCart result = shoppingCartService.addProductToCart("u1", 1L, 2);

        assertEquals(5, result.getItems().get(0).getQuantity());
        assertEquals(new BigDecimal("500.00"), result.getTotalAmount());
        verify(productRepository, times(2)).findById(1L);
        verify(cartRepository).save(cart);
    }

    @Test
    void addProductToCart_shouldFailWhenQuantityNonPositive() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> shoppingCartService.addProductToCart("u1", 1L, 0));
        assertEquals("Quantity must be greater than zero", ex.getMessage());
        verifyNoInteractions(cartRepository, productRepository);
    }

    @Test
    void addProductToCart_shouldFailWhenProductNotFound() {
        when(productRepository.findById(1L)).thenReturn(Optional.empty());

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> shoppingCartService.addProductToCart("u1", 1L, 1));
        assertEquals("Product not found", ex.getMessage());
        verify(productRepository).findById(1L);
        verifyNoInteractions(cartRepository);
    }

    @Test
    void updateProductQuantity_shouldSucceedWithCurrentPrice() {
        ShoppingCart cart = new ShoppingCart("u1");
        cart.setItems(new ArrayList<>(List.of(new CartItem(1L, 1))));
        Product newPriceProduct = new Product(1L, "Product X", new BigDecimal("120.00"), 10);

        when(productRepository.findById(1L)).thenReturn(Optional.of(newPriceProduct));
        when(cartRepository.findByUserId("u1")).thenReturn(Optional.of(cart));
        when(cartRepository.save(cart)).thenReturn(cart);

        ShoppingCart result = shoppingCartService.updateProductQuantity("u1", 1L, 3);

        assertEquals(3, result.getItems().get(0).getQuantity());
        assertEquals(new BigDecimal("360.00"), result.getTotalAmount());
        verify(productRepository, times(2)).findById(1L);
    }

    @Test
    void updateProductQuantity_shouldFailWhenExceedsNewStockAfterExternalPurchase() {
        ShoppingCart cart = new ShoppingCart("u1");
        cart.setItems(new ArrayList<>(List.of(new CartItem(1L, 5))));
        Product reducedStockProduct = new Product(1L, "Product X", new BigDecimal("100.00"), 6);

        when(productRepository.findById(1L)).thenReturn(Optional.of(reducedStockProduct));
        when(cartRepository.findByUserId("u1")).thenReturn(Optional.of(cart));

        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> shoppingCartService.updateProductQuantity("u1", 1L, 7));

        assertEquals("Requested quantity exceeds stock", ex.getMessage());
        verify(cartRepository, times(0)).save(org.mockito.ArgumentMatchers.any());
    }

    @Test
    void updateProductQuantity_shouldFailWhenProductNotInCart() {
        ShoppingCart cart = new ShoppingCart("u1");
        cart.setItems(new ArrayList<>(List.of(new CartItem(2L, 1))));

        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(cartRepository.findByUserId("u1")).thenReturn(Optional.of(cart));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> shoppingCartService.updateProductQuantity("u1", 1L, 2));
        assertEquals("Product is not in cart", ex.getMessage());
    }

    @Test
    void removeProductFromCart_shouldSucceedEvenWhenProductDeletedFromSystem() {
        ShoppingCart cart = new ShoppingCart("u1");
        cart.setItems(new ArrayList<>(List.of(new CartItem(1L, 2))));
        cart.setTotalAmount(new BigDecimal("200.00"));

        when(cartRepository.findByUserId("u1")).thenReturn(Optional.of(cart));
        when(cartRepository.save(cart)).thenReturn(cart);

        ShoppingCart result = shoppingCartService.removeProductFromCart("u1", 1L);
        assertEquals(0, result.getItems().size());
        assertEquals(BigDecimal.ZERO, result.getTotalAmount());
        verify(productRepository, times(0)).findById(1L);
    }

    @Test
    void removeProductFromCart_shouldSucceedAndPersistExpectedCartState() {
        ShoppingCart cart = new ShoppingCart("u1");
        cart.setItems(new ArrayList<>(List.of(new CartItem(1L, 2), new CartItem(2L, 1))));
        when(cartRepository.findByUserId("u1")).thenReturn(Optional.of(cart));
        when(productRepository.findById(2L)).thenReturn(Optional.of(new Product(2L, "Y", new BigDecimal("50.00"), 5)));
        when(cartRepository.save(cart)).thenReturn(cart);

        ShoppingCart result = shoppingCartService.removeProductFromCart("u1", 1L);

        ArgumentCaptor<ShoppingCart> cartCaptor = ArgumentCaptor.forClass(ShoppingCart.class);
        verify(cartRepository).save(cartCaptor.capture());
        ShoppingCart saved = cartCaptor.getValue();

        assertEquals(1, saved.getItems().size());
        assertEquals(2L, saved.getItems().get(0).getProductId());
        assertEquals(new BigDecimal("50.00"), saved.getTotalAmount());
        assertEquals(1, result.getItems().size());
    }

    @Test
    void removeProductFromCart_shouldFailWhenItemNotInCart() {
        ShoppingCart cart = new ShoppingCart("u1");
        cart.setItems(new ArrayList<>(List.of(new CartItem(2L, 1))));
        when(cartRepository.findByUserId("u1")).thenReturn(Optional.of(cart));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> shoppingCartService.removeProductFromCart("u1", 1L));

        assertEquals("Product is not in cart", ex.getMessage());
        verify(cartRepository, times(0)).save(org.mockito.ArgumentMatchers.any());
    }
}
