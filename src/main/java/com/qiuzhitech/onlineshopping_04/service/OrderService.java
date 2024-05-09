package com.qiuzhitech.onlineshopping_04.service;

import com.alibaba.fastjson.JSON;
import com.qiuzhitech.onlineshopping_04.db.dao.OnlineShoppingCommodityDao;
import com.qiuzhitech.onlineshopping_04.db.dao.OnlineShoppingOrderDao;
import com.qiuzhitech.onlineshopping_04.db.po.OnlineShoppingCommodity;
import com.qiuzhitech.onlineshopping_04.db.po.OnlineShoppingOrder;

import com.qiuzhitech.onlineshopping_04.service.mq.RocketMQService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;
import java.util.UUID;
import java.util.concurrent.locks.LockSupport;

import static jdk.nashorn.internal.objects.NativeMath.random;

@Service
@Slf4j
public class OrderService {
    @Resource
    OnlineShoppingCommodityDao commodityDao;
    @Resource
    OnlineShoppingOrderDao orderDao;
    @Resource
    RedisService redisService;

    @Resource
    RocketMQService rocketMQService;

    public OnlineShoppingOrder placeOrderOriginal(long commodityId, long userId) {
        OnlineShoppingCommodity commodityDetail = commodityDao.getCommodityDetail(commodityId);
        int availableStock = commodityDetail.getAvailableStock();
        if (availableStock > 0) {
            availableStock--;
            commodityDetail.setAvailableStock(availableStock);
            commodityDao.updateCommodity(commodityDetail);
            OnlineShoppingOrder order = createOrder(commodityId,commodityDetail.getPrice(), userId);
            orderDao.insertOrder(order);
            return order;
        } else {
            return null;
        }
    }

    public OnlineShoppingOrder placeOrderOneSQL(long commodityId, long userId) {
        int result = commodityDao.updateCommodityStock(commodityId);
        if (result > 0) {
            OnlineShoppingCommodity commodityDetail = commodityDao.getCommodityDetail(commodityId);
            OnlineShoppingOrder order = createOrder(commodityId,commodityDetail.getPrice(), userId);
            orderDao.insertOrder(order);
            return order;
        } else {
            return null;
        }
    }

    public OnlineShoppingOrder processOrderSP(long commodityId, long userId) {
        int result = commodityDao.deductStockSp(commodityId);
        if (result  > 0) {
            log.info("Process order success for commodityId:" + commodityId);
            OnlineShoppingCommodity commodityDetail = commodityDao.getCommodityDetail(commodityId);
            return createOrder(commodityId,commodityDetail.getPrice(), userId);
        }
        log.info("Process order failed due to no available stock, commodityId:" + commodityId);
        return null;
    }

    private OnlineShoppingOrder createOrder(long commodityId, long orderAmount, long userId) {
        OnlineShoppingOrder order = OnlineShoppingOrder.builder()
                .orderNo(UUID.randomUUID().toString())
                .commodityId(commodityId)
                .orderAmount(orderAmount)
                // 0: invalid order
                // 1. pending payment
                // 2. finish payment
                // 99. overtime order
                .orderStatus(1)
                .createTime(new Date())
                .userId(userId)
                .build();
        orderDao.insertOrder(order);
        return order;
    }

    public OnlineShoppingOrder processOrderRedis(long commodityId, long userId) {
        String redisKey = "commodity:" + commodityId;
        long deductedStock = redisService.stockDeduct(redisKey); // 100 K
        if (deductedStock >= 0) {
            //10k
            OnlineShoppingCommodity onlineShoppingCommodity = commodityDao.getCommodityDetail(commodityId);
            commodityDao.deductStock(commodityId);
            return createOrder(commodityId, onlineShoppingCommodity.getPrice(), userId);
        }
        log.info("processOrderRedis failed due to no available stock, commodityId:" + commodityId);
        return null;
    }
    public OnlineShoppingOrder processOrderDistributedLock(long commodityId, long userId) {
        String lockKey = "lock_commodity:" + commodityId;
        String requestId = UUID.randomUUID().toString();
        int retry = 0;
        boolean result = false;
        while (!result && retry < 3) {
            result = redisService.tryToGetDistributedLock(lockKey, requestId, 5000);
            if (result) break;
            long nanos = 3_000_000_000L + (long)(random(100000) * 1000_000L);
            // 3 seconds in nanoseconds
            LockSupport.parkNanos(nanos);
            retry++;
        }
        if (result) {
            OnlineShoppingCommodity onlineShoppingCommodity = commodityDao.getCommodityDetail(commodityId);
            int affectedRowCount = commodityDao.updateCommodityStock(commodityId);
            OnlineShoppingOrder order = null;
            if (affectedRowCount >= 0) {
                order = createOrder(commodityId, onlineShoppingCommodity.getPrice(), userId);
            }
            redisService.releaseDistributedLock(lockKey, requestId);
            return order;
        }
        log.info("processOrderRedis failed due to not fetching Lock, commodityId:" + commodityId);
        return null;
    }

    public OnlineShoppingOrder processOrderRedisWithMQ(long commodityId, long userId) {
        String redisKey = "commodity:" + commodityId;
        long deductedStock = redisService.stockDeduct(redisKey); // 100 K
        if (deductedStock >= 0) {
            //10k
            OnlineShoppingOrder order = OnlineShoppingOrder.builder()
                    .orderNo(UUID.randomUUID().toString())
                    .commodityId(commodityId)
                    // 0: invalid order
                    // 1. pending payment
                    // 2. finish payment
                    // 99. overtime order
                    .userId(userId)
                    .build();
            try {
                rocketMQService.sendMessage("createOrder", JSON.toJSONString(order));
                return order;
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
        log.info("processOrderRedis failed due to no available stock, commodityId:" + commodityId);
        return null;
    }

    public OnlineShoppingOrder processOrderRedisWithMessageQ(long commodityId, long userId) throws Exception {
        String redisKey = "commodity:" + commodityId;
        long deductedStock = redisService.stockDeduct(redisKey); // 100 K
        if (deductedStock >= 0) {
            //10k
            OnlineShoppingOrder order = OnlineShoppingOrder.builder()
                    .orderNo(UUID.randomUUID().toString())
                    .commodityId(commodityId)
                    // 0: invalid order
                    // 1. pending payment
                    // 2. finish payment
                    // 99. overtime order
                    .userId(userId)
                    .build();
//            OnlineShoppingCommodity onlineShoppingCommodity = commodityDao.getCommodityDetail(commodityId);
//            commodityDao.deductStock(commodityId);
//            return createOrder(commodityId, onlineShoppingCommodity.getPrice(), userId);

            rocketMQService.sendMessage("sendOrder", JSON.toJSONString(order));
            return order;
        }
        log.info("processOrderRedisWithMessageQ failed due to no available stock, commodityId:" + commodityId);
        return null;
    }
}
