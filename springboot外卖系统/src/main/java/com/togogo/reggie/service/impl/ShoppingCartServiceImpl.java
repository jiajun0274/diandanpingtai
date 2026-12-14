package com.togogo.reggie.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.togogo.reggie.common.BaseContext;
import com.togogo.reggie.common.CustomException;
import com.togogo.reggie.entity.ShoppingCart;
import com.togogo.reggie.mapper.ShoppingCartMapper;
import com.togogo.reggie.service.ShoppingCartService;
import org.springframework.stereotype.Service;

@Service
public class ShoppingCartServiceImpl extends ServiceImpl<ShoppingCartMapper, ShoppingCart> implements ShoppingCartService {
    @Override
    public ShoppingCart sub(ShoppingCart shoppingCart) {
        Long dishId = shoppingCart.getDishId();
        Long setmealId = shoppingCart.getSetmealId();
        //获取当前登录用户id
        Long currentId = BaseContext.getCurrentId();
        LambdaQueryWrapper<ShoppingCart> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ShoppingCart::getUserId,currentId);
//        System.out.println(dishId);
//        System.out.println(setmealId);
        if (dishId != null){
            //查dishId
            wrapper.eq(ShoppingCart::getDishId,dishId);
        }
        if (setmealId != null){
            //查setMealId
            wrapper.eq(ShoppingCart::getSetmealId,setmealId);
        }
        if (dishId == null && setmealId == null){
            throw new CustomException("数据传输错误！");
        }
        ShoppingCart one = this.getOne(wrapper);
        if (one == null){
            throw new CustomException("购物车中不存在此商品！");
        }

        Integer number = one.getNumber();
        if (number > 1){
            one.setNumber(number - 1);
            this.updateById(one);
            return one;
        }else {
            this.removeById(one.getId());
            one.setNumber(0);
            return one;
        }
    }
}