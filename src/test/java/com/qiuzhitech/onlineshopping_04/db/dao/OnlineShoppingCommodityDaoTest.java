package com.qiuzhitech.onlineshopping_04.db.dao;

import com.qiuzhitech.onlineshopping_04.db.po.OnlineShoppingCommodity;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import javax.annotation.Resource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Slf4j
class OnlineShoppingCommodityDaoTest {
    @Resource
    OnlineShoppingCommodityDao commodityDao;

    @Test
    void insertCommodity() {
        OnlineShoppingCommodity commodity = OnlineShoppingCommodity.builder()
//                .commodityId(125L)
                .commodityName("TestCommodity")
                .commodityDesc("desc")
                .availableStock(111)
                .totalStock(111)
                .price(999)
                .lockStock(0)
                .creatorUserId(123L)
                .build();
        commodityDao.insertCommodity(commodity);
    }

    @Test
    void listCommoditiesByUserId() {
        List<OnlineShoppingCommodity> onlineShoppingCommodities = commodityDao.listCommoditiesByUserId(123L);
        log.info(onlineShoppingCommodities.toString());
    }
}