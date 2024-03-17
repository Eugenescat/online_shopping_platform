package com.qiuzhitech.onlineshopping_04.db.dao.impl;

import com.qiuzhitech.onlineshopping_04.db.dao.OnlineShoppingUserDao;
import com.qiuzhitech.onlineshopping_04.db.mappers.OnlineShoppingUserMapper;
import com.qiuzhitech.onlineshopping_04.db.po.OnlineShoppingUser;
import org.springframework.stereotype.Repository;

import javax.annotation.Resource;


@Repository
public class OnlineShoppingUserDaoImpl implements OnlineShoppingUserDao {

    @Resource
    OnlineShoppingUserMapper userMapper;
    @Override
    public int insertUser(OnlineShoppingUser user) {
        return userMapper.insert(user);
    }
}
