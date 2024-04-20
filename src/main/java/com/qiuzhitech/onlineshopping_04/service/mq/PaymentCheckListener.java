package com.qiuzhitech.onlineshopping_04.service.mq;

import com.alibaba.fastjson.JSON;
import com.qiuzhitech.onlineshopping_04.db.dao.OnlineShoppingCommodityDao;
import com.qiuzhitech.onlineshopping_04.db.dao.OnlineShoppingOrderDao;
import com.qiuzhitech.onlineshopping_04.db.po.OnlineShoppingOrder;
import com.qiuzhitech.onlineshopping_04.service.RedisService;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.client.consumer.DefaultMQPushConsumer;
import org.apache.rocketmq.common.message.MessageExt;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.apache.rocketmq.spring.core.RocketMQPushConsumerLifecycleListener;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.locks.LockSupport;

@Component
@Slf4j
@RocketMQMessageListener(topic = "paymentCheck", consumerGroup = "paymentCheckGroup")
public class PaymentCheckListener implements RocketMQListener<MessageExt>, RocketMQPushConsumerLifecycleListener {

    @Resource
    OnlineShoppingOrderDao orderDao;

    @Resource
    OnlineShoppingCommodityDao commodityDao;

    @Resource
    RedisService redisService;

    @Override
    public void onMessage(MessageExt messageExt) {
        String message = new String(messageExt.getBody(), StandardCharsets.UTF_8);
        log.info("paymentCheck Message body: " + message);
        OnlineShoppingOrder orderMsg = JSON.parseObject(message, OnlineShoppingOrder.class);
        OnlineShoppingOrder order = orderDao.queryOrderByOrderNo(orderMsg.getOrderNo());

        if (order == null) {
            log.error("Can't find order in DB");
            return;
        }
        // 0: invalid order
        // 1. pending payment
        // 2. finish payment
        // 99. overtime order

        // 1. check current Order status in DB
        if (order.getOrderStatus() != 2) {
            log.info("Didn't pay the order on time, order number：" + order.getOrderNo());
            //2. change order status to 99, timeout the order
            order.setOrderStatus(99);
            //3. Update Commodity, order Table
            orderDao.updateOrder(order);
            commodityDao.revertStock(order.getCommodityId());
            //4. Update Redis stock
            String redisKey = "commodity:" + order.getCommodityId();
            redisService.revertStock(redisKey);
            redisService.removeFromDenyList(order.getUserId(), order.getCommodityId());
        } else {
            log.info("Skip Check Order operation for order:" + JSON.toJSON(order));
        }

    }

    @Override
    public void prepareStart(DefaultMQPushConsumer consumer) {
        // 在此方法中可以设置一些消费者的属性
        consumer.setMaxReconsumeTimes(3);  // 设置最大重试次数
        consumer.setConsumeTimeout(5000); // 设置消费超时时间为5秒
        consumer.setConsumeThreadMin(2);
        consumer.setConsumeThreadMax(2);
    }
}
