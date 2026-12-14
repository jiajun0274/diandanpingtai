package com.togogo.reggie.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.togogo.reggie.common.R;
import com.togogo.reggie.entity.OrderDetail;
import com.togogo.reggie.service.OrderDetailService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 订单明细
 */
@Slf4j
@RestController
@RequestMapping("/orderDetail")
public class OrderDetailController {

    @Autowired
    private OrderDetailService orderDetailService;

    /**
     * 根据订单id查询订单明细列表
     * @param orderId
     * @return
     */
    @GetMapping("/{orderId}")
    public R<List<OrderDetail>> listByOrderId(@PathVariable Long orderId){
        LambdaQueryWrapper<OrderDetail> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(OrderDetail::getOrderId, orderId);
        return R.success(orderDetailService.list(queryWrapper));
    }
}
