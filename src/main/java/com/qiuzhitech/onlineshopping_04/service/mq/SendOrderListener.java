package com.qiuzhitech.onlineshopping_04.service.mq;

import com.alibaba.fastjson.JSON;
import com.qiuzhitech.onlineshopping_04.db.dao.OnlineShoppingCommodityDao;
import com.qiuzhitech.onlineshopping_04.db.dao.OnlineShoppingOrderDao;
import com.qiuzhitech.onlineshopping_04.db.po.OnlineShoppingCommodity;
import com.qiuzhitech.onlineshopping_04.db.po.OnlineShoppingOrder;

import org.apache.rocketmq.client.consumer.DefaultMQPushConsumer;
import org.apache.rocketmq.common.message.MessageExt;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.apache.rocketmq.spring.core.RocketMQPushConsumerLifecycleListener;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.concurrent.locks.LockSupport;

import javax.annotation.Resource;

import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
@RocketMQMessageListener(topic = "sendOrder", consumerGroup = "sendOrderGroup")
public class SendOrderListener implements RocketMQListener<MessageExt>, RocketMQPushConsumerLifecycleListener {

    @Resource
    OnlineShoppingCommodityDao onlineShoppingCommodityDao;

    @Resource
    OnlineShoppingOrderDao onlineShoppingOrderDao;

    @Override
    public void onMessage(MessageExt messageExt) {
        String body = new String(messageExt.getBody());
        OnlineShoppingOrder onlineShoppingOrder = JSON.parseObject(body, OnlineShoppingOrder.class);
        onlineShoppingOrder.setCreateTime(new Date());
        int result = onlineShoppingCommodityDao.deductStock(onlineShoppingOrder.getCommodityId());
        if (result == 1) {
            onlineShoppingOrder.setOrderStatus(1);
            OnlineShoppingCommodity commodityDetail = onlineShoppingCommodityDao.getCommodityDetail(onlineShoppingOrder.getCommodityId());
            onlineShoppingOrder.setOrderAmount(commodityDetail.getPrice().longValue());
            onlineShoppingOrderDao.insertOrder(onlineShoppingOrder);
        }
        log.info("Received message, msg body:" + body );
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
