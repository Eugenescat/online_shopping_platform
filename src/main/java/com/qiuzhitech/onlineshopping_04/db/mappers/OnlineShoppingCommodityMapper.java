package com.qiuzhitech.onlineshopping_04.db.mappers;

import com.qiuzhitech.onlineshopping_04.db.po.OnlineShoppingCommodity;

import java.util.List;
import java.util.Map;

public interface OnlineShoppingCommodityMapper {
    int deleteByPrimaryKey(Long commodityId);

    int insert(OnlineShoppingCommodity record);

    int insertSelective(OnlineShoppingCommodity record);

    OnlineShoppingCommodity selectByPrimaryKey(Long commodityId);

    int updateByPrimaryKeySelective(OnlineShoppingCommodity record);

    int updateByPrimaryKey(OnlineShoppingCommodity record);

    List<OnlineShoppingCommodity> listCommoditiesByUserId(long userId);

    List<OnlineShoppingCommodity> listCommodities();

    int updateCommodityStock(long commodityId);

    void deductStockSp(Map<String, Object> params);

    void revertStock(Long commodityId);

    List<OnlineShoppingCommodity> queryCommodityByKeyword(String keywordPattern);
}