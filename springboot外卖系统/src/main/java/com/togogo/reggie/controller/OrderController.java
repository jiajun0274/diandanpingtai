package com.togogo.reggie.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.togogo.reggie.common.BaseContext;
import com.togogo.reggie.common.R;
import com.togogo.reggie.entity.Orders;
import com.togogo.reggie.service.OrderService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.Map;

/**
 * 订单
 */
@Slf4j
@RestController
@RequestMapping("/order")
public class OrderController {
    @Autowired
    private OrderService orderService;

    /**
     * 用户下单
     * @param orders
     * @return
     */
    @PostMapping("/submit")
    public R<String> submit(@RequestBody Orders orders){
        log.info("订单数据：{}",orders);
        orderService.submit(orders);
        return R.success("下单成功");
    }

    @GetMapping("/userPage")
    public R<Page> userPage(Integer page,Integer pageSize){
        return orderService.page(page, pageSize);

    }

    @GetMapping("/page")
    public R<Page> page(Integer page, Integer pageSize, String number, String beginTime, String  endTime){
        R<Page> pageR = orderService.ordersPage(page, pageSize, number, beginTime, endTime);
        return pageR;
    }

    /**
     * 再来一单：将历史订单中的商品重新加入购物车
     * @param params
     * @return
     */
    @PostMapping("/again")
    public R<String> again(@RequestBody Map<String, Object> params){
        Object idObj = params.get("id");
        if (idObj == null) {
            return R.error("订单id不能为空");
        }
        Long id = Long.valueOf(idObj.toString());
        orderService.again(id);
        return R.success("再来一单成功，商品已加入购物车");
    }

    @PutMapping
    public R<String> editOrderStatus(@RequestBody Map<String, Object> params){
        Object id = params.get("id");
        Long aLong = Long.valueOf((String) id);
        Object status = params.get("status");
        Integer status1 = (Integer) status;
        System.out.println(status);
        System.out.println(id);
        LambdaUpdateWrapper<Orders> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(Orders::getId,aLong);
        wrapper.set(Orders::getStatus,status1);
        boolean update = orderService.update(wrapper);
        if (update){
            return R.success("修改成功！");
        }else return R.error("修改失败！");
    }
}