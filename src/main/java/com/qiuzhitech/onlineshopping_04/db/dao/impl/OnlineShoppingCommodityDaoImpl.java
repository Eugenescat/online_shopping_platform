package com.qiuzhitech.onlineshopping_04.db.dao.impl;

import com.qiuzhitech.onlineshopping_04.db.dao.OnlineShoppingCommodityDao;
import com.qiuzhitech.onlineshopping_04.db.mappers.OnlineShoppingCommodityMapper;
import com.qiuzhitech.onlineshopping_04.db.po.OnlineShoppingCommodity;
import org.springframework.stereotype.Repository;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Repository
public class OnlineShoppingCommodityDaoImpl implements OnlineShoppingCommodityDao {
    @Resource
    OnlineShoppingCommodityMapper commodityMapper;

    @Override
    public int insertCommodity(OnlineShoppingCommodity commodity) {
        return commodityMapper.insert(commodity);
    }

    @Override
    public int updateCommodity(OnlineShoppingCommodity commodity) {
        return commodityMapper.updateByPrimaryKey(commodity);
    }

    @Override
    public List<OnlineShoppingCommodity> listCommoditiesByUserId(long userId) {
        return commodityMapper.listCommoditiesByUserId(userId);
    }

    @Override
    public List<OnlineShoppingCommodity> listCommodities() {
        return commodityMapper.listCommodities();
    }

    @Override
    public OnlineShoppingCommodity getCommodityDetail(long commodityId) {
        return commodityMapper.selectByPrimaryKey(commodityId);
    }

    @Override
    public int deductStock(long commodityId) {
        return commodityMapper.updateCommodityStock(commodityId);
    }

    @Override
    public int deductStockSP(long commodityId) {
        return 0;
    }

    @Override
    public void revertStock(Long commodityId) {
        commodityMapper.revertStock(commodityId);
    }

    @Override
    public List<OnlineShoppingCommodity> queryCommodityByKeyword(String keyword) {
        String keywordPattern = "%" + keyword + "%";
        return commodityMapper.queryCommodityByKeyword(keywordPattern);
    }

    @Override
    public int updateCommodityStock(long commodityId) {
        return commodityMapper.updateCommodityStock(commodityId);
    }

    @Override
    public int deductStockSp(long commodityId) {
        Map<String,Object> params = new HashMap<>();
        params.put("commodityId", commodityId);
        params.put("res", 0);
        commodityMapper.deductStockSp(params);
        Object res = params.getOrDefault("res", 0);
        return (int) res;
    }
}
