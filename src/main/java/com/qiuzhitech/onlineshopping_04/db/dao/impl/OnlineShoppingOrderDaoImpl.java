package com.qiuzhitech.onlineshopping_04.db.dao.impl;

import com.qiuzhitech.onlineshopping_04.db.dao.OnlineShoppingOrderDao;
import com.qiuzhitech.onlineshopping_04.db.mappers.OnlineShoppingOrderMapper;
import com.qiuzhitech.onlineshopping_04.db.po.OnlineShoppingOrder;
import org.springframework.stereotype.Repository;

import javax.annotation.Resource;

@Repository
public class OnlineShoppingOrderDaoImpl implements OnlineShoppingOrderDao {
    @Resource
    OnlineShoppingOrderMapper orderMapper;
    @Override
    public int insertOrder(OnlineShoppingOrder order) {
        return orderMapper.insert(order);
    }

    @Override
    public OnlineShoppingOrder queryOrderById(long orderId) {
        return orderMapper.selectByPrimaryKey(orderId);
    }

    @Override
    public OnlineShoppingOrder queryOrderByOrderNo(String orderNo) {
        return orderMapper.queryOrderByOrderNo(orderNo);
    }

    @Override
    public int updateOrder(OnlineShoppingOrder order) {
        return orderMapper.updateByPrimaryKey(order);
    }

    @Override
    public int deleteOrder(long orderId) {
        return 0;
    }
}
