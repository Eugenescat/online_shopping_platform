package com.qiuzhitech.onlineshopping_04.service.mq;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import javax.annotation.Resource;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class RocketMQServiceTest {
    @Resource
    RocketMQService rocketMQService;

//    @Test
//    public void testMessage() throws Exception {
//        int i = 20;
//        while (i>0) {
//            i--;
//            rocketMQService.sendMessage(
//                    "consumerTopic", "message" + i + ": Today is " + new Date());
//        }
//    }
}