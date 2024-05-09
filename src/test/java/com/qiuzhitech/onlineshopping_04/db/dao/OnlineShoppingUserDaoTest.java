package com.qiuzhitech.onlineshopping_04.db.dao;

import com.qiuzhitech.onlineshopping_04.db.po.OnlineShoppingUser;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import javax.annotation.Resource;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class OnlineShoppingUserDaoTest {
    @Resource
    OnlineShoppingUserDao userDao;

    @Test
    void insertUser() {
        OnlineShoppingUser user = OnlineShoppingUser.builder()
//                .userId(123L)
                .userType(1)
                .name("zhangsan")
                .email("zs@hotmail.com")
                .address("302 abc")
                .phone("1234")
                .build();
        userDao.insertUser(user);
    }
}