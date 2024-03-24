package com.qiuzhitech.onlineshopping_04.controller;

import com.qiuzhitech.onlineshopping_04.db.dao.OnlineShoppingCommodityDao;
import com.qiuzhitech.onlineshopping_04.db.dao.OnlineShoppingOrderDao;
import com.qiuzhitech.onlineshopping_04.db.po.OnlineShoppingCommodity;
import com.qiuzhitech.onlineshopping_04.db.po.OnlineShoppingOrder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import javax.annotation.Resource;
import java.util.Date;
import java.util.Map;
import java.util.UUID;

@Controller
public class OrderController {

    @Resource
    OnlineShoppingOrderDao orderDao;

    @Resource
    OnlineShoppingCommodityDao commodityDao;

    @RequestMapping("/commodity/buy/{userId}/{commodityId}")
    public String buyCommodity(@PathVariable("userId") String userId,
                               @PathVariable("commodityId") String commodityIdStr,
                               Map<String, Object> resultMap) {
        long commodityId = Long.parseLong(commodityIdStr);
        OnlineShoppingCommodity commodityDetail = commodityDao.getCommodityDetail(commodityId);
        int availableStock = commodityDetail.getAvailableStock();
        if (availableStock > 0) {
            availableStock--;
            commodityDetail.setAvailableStock(availableStock);
            commodityDao.updateCommodity(commodityDetail);

            OnlineShoppingOrder order = OnlineShoppingOrder.builder()
                    .orderNo(UUID.randomUUID().toString())
                    .commodityId(commodityId)
                    .orderAmount(commodityDetail.getPrice().longValue())
                    // 0: invalid order
                    // 1. pending payment
                    // 2. finish payment
                    // 99. overtime order
                    .orderStatus(1)
                    .createTime(new Date())
                    .userId(Long.parseLong(userId))
                    .build();
            orderDao.insertOrder(order);
            resultMap.put("resultInfo", "Create Order successfully！ OrderNum:" + order.getOrderNo());
            resultMap.put("orderNo", order.getOrderNo());
        } else {
            resultMap.put("resultInfo", "Commodity is out of stock");
            resultMap.put("orderNo", "000");
        }
        return "order_result";
    }

    @GetMapping("/commodity/orderQuery/{orderNum}")
    public String orderQuery(@PathVariable("orderNum") String orderNum,
                             Map<String, Object> resultMap) {
        OnlineShoppingOrder onlineShoppingOrder = orderDao.queryOrderByOrderNo(orderNum);
        OnlineShoppingCommodity commodityDetail = commodityDao.getCommodityDetail(onlineShoppingOrder.getCommodityId());
        resultMap.put("order", onlineShoppingOrder);
        resultMap.put("commodity", commodityDetail);
        return "order_check";
    }

    @GetMapping("/commodity/payOrder/{orderNum}")
    public String payOrder(@PathVariable("orderNum") String orderNum,
                             Map<String, Object> resultMap) {
        OnlineShoppingOrder onlineShoppingOrder = orderDao.queryOrderByOrderNo(orderNum);
        onlineShoppingOrder.setOrderStatus(2);
        onlineShoppingOrder.setPayTime(new Date());
        // 0: invalid order
        // 1. pending payment
        // 2. finish payment
        // 99. overtime order
        orderDao.updateOrder(onlineShoppingOrder);
        OnlineShoppingCommodity commodityDetail = commodityDao.getCommodityDetail(onlineShoppingOrder.getCommodityId());
        resultMap.put("order", onlineShoppingOrder);
        resultMap.put("commodity", commodityDetail);
        return "order_check";
    }
}
