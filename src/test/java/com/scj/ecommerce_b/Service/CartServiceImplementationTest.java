package com.scj.ecommerce_b.Service;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.scj.ecommerce_b.Model.Cart;
import com.scj.ecommerce_b.Repository.CartItemRepo;
import com.scj.ecommerce_b.Repository.CartRepo;

@ExtendWith(MockitoExtension.class)
class CartServiceImplementationTest {

    @Mock
    private CartRepo cartRepo;

    @Mock
    private CartItemRepo cartItemRepo;

    @Mock
    private ProductService productService;

    @Mock
    private CartItemService cartItemService;

    @InjectMocks
    private CartServiceImplementation cartService;

    @Test
    void clearsCartItemsAndStoredTotalsAfterPayment() {
        Cart cart = new Cart();
        cart.setId(99L);
        cart.setTotalPrice(2406);
        cart.setTotalDiscountedPrice(2406);
        cart.setTotalItem(3);
        cart.setDiscount(0);
        when(cartRepo.findCartByUserId(12L)).thenReturn(cart);
        when(cartItemRepo.deleteByCartId(99L)).thenReturn(3);
        when(cartRepo.resetTotalsById(99L)).thenReturn(1);

        cartService.clearCart(12L);

        verify(cartItemRepo).deleteByCartId(99L);
        verify(cartRepo).resetTotalsById(99L);
    }
}
