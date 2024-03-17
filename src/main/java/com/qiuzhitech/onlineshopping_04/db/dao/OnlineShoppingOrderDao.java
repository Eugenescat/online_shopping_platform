package com.qiuzhitech.onlineshopping_04.db.dao;

import com.qiuzhitech.onlineshopping_04.db.po.OnlineShoppingOrder;

public interface OnlineShoppingOrderDao {
    int insertOrder(OnlineShoppingOrder order);

    OnlineShoppingOrder queryOrderById(long orderId);

    OnlineShoppingOrder queryOrderByOrderNo(String orderNo);
    int updateOrder(OnlineShoppingOrder order);

    int deleteOrder(long orderId);
}
