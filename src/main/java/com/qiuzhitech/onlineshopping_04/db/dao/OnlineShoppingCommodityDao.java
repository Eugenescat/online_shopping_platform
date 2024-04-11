package com.qiuzhitech.onlineshopping_04.db.dao;

import com.qiuzhitech.onlineshopping_04.db.po.OnlineShoppingCommodity;

import java.util.List;

public interface OnlineShoppingCommodityDao {
    int insertCommodity(OnlineShoppingCommodity commodity);

    int updateCommodity(OnlineShoppingCommodity commodity);

    List<OnlineShoppingCommodity> listCommoditiesByUserId(long userId);

    List<OnlineShoppingCommodity> listCommodities();

    OnlineShoppingCommodity  getCommodityDetail(long commodityId);
    int deductStock(long commodityId);

    int deductStockSP(long commodityId);

    void revertStock(Long commodityId);

    List<OnlineShoppingCommodity> queryCommodityByKeyword(String keyword);

    int updateCommodityStock(long commodityId);

    int deductStockSp(long commodityId);
}
