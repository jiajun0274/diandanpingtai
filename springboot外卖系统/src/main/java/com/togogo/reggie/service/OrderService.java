package com.togogo.reggie.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.togogo.reggie.common.R;
import com.togogo.reggie.entity.Orders;

import java.util.Date;

public interface OrderService extends IService<Orders> {
    /**
     * 用户下单
     * @param orders
     */
    public void submit(Orders orders);
    public R<Page> page(Integer page, Integer pageSize);
    public R<Page> ordersPage(Integer page, Integer pageSize, String number, String beginTime, String endTime);

    /**
     * 再来一单：将历史订单中的商品重新加入购物车
     * @param orderId
     */
    public void again(Long orderId);
}