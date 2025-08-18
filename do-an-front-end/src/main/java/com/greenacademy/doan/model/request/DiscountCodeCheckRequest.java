package com.greenacademy.doan.model.request;

import java.util.List;

public class DiscountCodeCheckRequest {
    private String code;
    private Double total;
    private List<CartItemRequest> cartItems;
package com.greenacademy.doan.model.request;

import java.util.List;

public class DiscountCodeCheckRequest {
    private String code;
    private Double total;
    private List<CartItemRequest> cartItems;

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public Double getTotal() { return total; }
    public void setTotal(Double total) { this.total = total; }
    public List<CartItemRequest> getCartItems() { return cartItems; }
    public void setCartItems(List<CartItemRequest> cartItems) { this.cartItems = cartItems; }
}
}

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public Double getTotal() { return total; }
    public void setTotal(Double total) { this.total = total; }
    public List<CartItemRequest> getCartItems() { return cartItems; }
    public void setCartItems(List<CartItemRequest> cartItems) { this.cartItems = cartItems; }
}
