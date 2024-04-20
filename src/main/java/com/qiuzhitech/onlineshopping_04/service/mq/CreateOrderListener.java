package com.qiuzhitech.onlineshopping_04.service.mq;

import com.alibaba.fastjson.JSON;
import com.qiuzhitech.onlineshopping_04.db.dao.OnlineShoppingCommodityDao;
import com.qiuzhitech.onlineshopping_04.db.dao.OnlineShoppingOrderDao;
import com.qiuzhitech.onlineshopping_04.db.po.OnlineShoppingCommodity;
import com.qiuzhitech.onlineshopping_04.db.po.OnlineShoppingOrder;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.client.consumer.DefaultMQPushConsumer;
import org.apache.rocketmq.common.message.MessageExt;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.apache.rocketmq.spring.core.RocketMQPushConsumerLifecycleListener;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.concurrent.locks.LockSupport;

@Component
@Slf4j
@RocketMQMessageListener(topic = "createOrder", consumerGroup = "createOrderGroup")
public class CreateOrderListener implements RocketMQListener<MessageExt>, RocketMQPushConsumerLifecycleListener {

    @Resource
    OnlineShoppingCommodityDao commodityDao;

    @Resource
    OnlineShoppingOrderDao orderDao;

    @Resource
    RocketMQService rocketMQService;

    @Override
    public void onMessage(MessageExt messageExt) {
        String message = new String(messageExt.getBody(), StandardCharsets.UTF_8);
        log.info("createOrder Message body: " + message);
        OnlineShoppingOrder order = JSON.parseObject(message, OnlineShoppingOrder.class);
        order.setCreateTime(new Date());
        // 0: invalid order
        // 1. pending payment
        // 2. finish payment
        // 99. overtime order
        int res = commodityDao.deductStock(order.getCommodityId());
        if (res == 1) {
            order.setOrderStatus(1);
            OnlineShoppingCommodity commodityDetail = commodityDao.getCommodityDetail(order.getCommodityId());
            order.setOrderAmount(commodityDetail.getPrice().longValue());
            orderDao.insertOrder(order);
            try {
                rocketMQService.sendDelayMessage("paymentCheck", JSON.toJSONString(order), 4);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
    }

    @Override
    public void prepareStart(DefaultMQPushConsumer consumer) {
        // 在此方法中可以设置一些消费者的属性
        consumer.setMaxReconsumeTimes(3);  // 设置最大重试次数
        consumer.setConsumeTimeout(10000); // 设置消费超时时间为10秒
        consumer.setConsumeThreadMin(2);
        consumer.setConsumeThreadMax(2);
    }
}
