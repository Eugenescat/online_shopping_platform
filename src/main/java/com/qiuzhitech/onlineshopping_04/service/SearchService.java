package com.qiuzhitech.onlineshopping_04.service;

import com.qiuzhitech.onlineshopping_04.db.dao.OnlineShoppingCommodityDao;
import com.qiuzhitech.onlineshopping_04.db.po.OnlineShoppingCommodity;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

@Service
public class SearchService {
    @Resource
    OnlineShoppingCommodityDao onlineShoppingCommodityDao;

    @Resource
    EsService esService;

    public List<OnlineShoppingCommodity> searchCommoditiesWithMySQL(String keyWord) {
        return onlineShoppingCommodityDao.queryCommodityByKeyword(keyWord);
    }

    public List<OnlineShoppingCommodity> searchCommoditiesWithEs(String keyWord, int from, int size) {
        return esService.searchCommodity(keyWord, from, size);
    }
}
