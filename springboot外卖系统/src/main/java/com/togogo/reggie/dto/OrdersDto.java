package com.togogo.reggie.dto;

import com.togogo.reggie.entity.OrderDetail;
import com.togogo.reggie.entity.Orders;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class OrdersDto extends Orders {

    private List<OrderDetail> orderDetails = new ArrayList<>();

}
