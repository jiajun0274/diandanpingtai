package com.togogo.reggie.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.togogo.reggie.entity.ShoppingCart;

public interface ShoppingCartService extends IService<ShoppingCart> {
    public ShoppingCart sub(ShoppingCart shoppingCart);
}