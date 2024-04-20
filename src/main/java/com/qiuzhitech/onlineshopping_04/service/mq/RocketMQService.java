package com.qiuzhitech.onlineshopping_04.service.mq;

import org.apache.rocketmq.common.message.Message;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

// MQ for handling burst traffic
// decouple
@Service
public class RocketMQService {
    @Resource
    private RocketMQTemplate rocketMQTemplate;
    // topic/agent 邮局（分类），body 信件内容
    public void sendMessage(String topic,String body) throws Exception{
        Message message = new Message(topic,body.getBytes());
        rocketMQTemplate.getProducer().send(message);
    }

    public void sendDelayMessage(String topic, String body, int delayTimeLevel)
            throws Exception {
        Message message = new Message(topic, body.getBytes());
        // 每个level都set好了
        // messageDelayLevel=1s 5s 10s 30s 1m 2m 3m 4m 5m 6m 7m 8m 9m 10m 20m 30m 1h 2h
        // 延迟收信
        message.setDelayTimeLevel(delayTimeLevel);
        rocketMQTemplate.getProducer().send(message);
    }

}
