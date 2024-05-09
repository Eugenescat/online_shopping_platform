package com.qiuzhitech.onlineshopping_04.controller;

import com.qiuzhitech.onlineshopping_04.db.dao.OnlineShoppingCommodityDao;
import com.qiuzhitech.onlineshopping_04.db.dao.OnlineShoppingOrderDao;
import com.qiuzhitech.onlineshopping_04.db.po.OnlineShoppingCommodity;
import com.qiuzhitech.onlineshopping_04.db.po.OnlineShoppingOrder;
import com.qiuzhitech.onlineshopping_04.service.OrderService;

import com.qiuzhitech.onlineshopping_04.service.RedisService;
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

    @Resource
    OrderService orderService;

    @Resource
    RedisService redisService;

    @RequestMapping("/commodity/buy/{userId}/{commodityId}")
    public String buyCommodity(@PathVariable("userId") String userIdStr,
                               @PathVariable("commodityId") String commodityIdStr,
                               Map<String, Object> resultMap) throws Exception {
        long commodityId = Long.parseLong(commodityIdStr);
        long userId = Long.parseLong(userIdStr);

        if (redisService.isInDenyList(userId, commodityId)) {
            resultMap.put("resultInfo", "Each user have only one quote for this commodity");
            resultMap.put("orderNo", "000");
            return "order_result";
        }
//        OnlineShoppingOrder order = orderService.placeOrderOriginal(commodityId, userId);
//        OnlineShoppingOrder order = orderService.placeOrderOneSQL(commodityId, userId);
//        OnlineShoppingOrder order = orderService.processOrderSP(commodityId, userId);
        OnlineShoppingOrder order = orderService.processOrderRedisWithMessageQ(commodityId, userId);
 //         OnlineShoppingOrder order  = orderService.processOrderDistributedLock(commodityId, userId);
        if (order != null) {
            resultMap.put("resultInfo", "Create Order successfully！ OrderNum:" + order.getOrderNo());
            resultMap.put("orderNo", order.getOrderNo());
            redisService.addToDenyList(userId, commodityId);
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
