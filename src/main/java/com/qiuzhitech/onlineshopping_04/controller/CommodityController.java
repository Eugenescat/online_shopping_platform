package com.qiuzhitech.onlineshopping_04.controller;

import com.alibaba.csp.sentinel.Entry;
import com.alibaba.csp.sentinel.EntryType;
import com.alibaba.csp.sentinel.SphU;
import com.alibaba.csp.sentinel.slots.block.BlockException;
import com.alibaba.csp.sentinel.slots.block.RuleConstant;
import com.alibaba.csp.sentinel.slots.block.flow.FlowRule;
import com.alibaba.csp.sentinel.slots.block.flow.FlowRuleManager;
import com.qiuzhitech.onlineshopping_04.db.dao.OnlineShoppingCommodityDao;
import com.qiuzhitech.onlineshopping_04.db.po.OnlineShoppingCommodity;
import com.qiuzhitech.onlineshopping_04.service.EsService;
import com.qiuzhitech.onlineshopping_04.service.SearchService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

@Controller
public class CommodityController {

    @Resource
    OnlineShoppingCommodityDao commodityDao;
    @Resource
    SearchService searchService;

    @Resource
    EsService esService;

    @RequestMapping("/addItem")
    public String addItem() {
        return   "add_commodity";
    }

    @PostMapping("/addItemAction")
    public String addItemHandler(@RequestParam("commodityId") long commdityId,
                                 @RequestParam("commodityName") String commodityName,
                                 @RequestParam("commodityDesc") String commodityDesc,
                                 @RequestParam("price") int price,
                                 @RequestParam("availableStock") int availableStock,
                                 @RequestParam("creatorUserId") long creatorUserId,
                                 Map<String, Object> resultMap
                                 ) {
        OnlineShoppingCommodity commodity = OnlineShoppingCommodity.builder()
                .commodityId(commdityId)
                .commodityName(commodityName)
                .commodityDesc(commodityDesc)
                .price(price)
                .availableStock(availableStock)
                .creatorUserId(creatorUserId)
                .totalStock(availableStock)
                .lockStock(0)
                .build();

        resultMap.put("Item", commodity);
        commodityDao.insertCommodity(commodity);
        esService.addCommodityToEs(commodity);
        return   "add_commodity_success";
    }

    @GetMapping({"/commodities", "/"})
    public String listItems(Map<String, Object> resultMap) {
        try (Entry entry = SphU.entry("listItemsRule", EntryType.IN, 1)) {
            List<OnlineShoppingCommodity> onlineShoppingCommodities = commodityDao.listCommodities();
            resultMap.put("itemList", onlineShoppingCommodities);
            return "list_items";
        } catch (BlockException e) {
            return "wait";
        }
    }
    @GetMapping("/commodities/{sellerId}")
    public String listItemsBySellerId(@PathVariable("sellerId") String sellerId,
                                      Map<String, Object> resultMap) {
        try (Entry entry = SphU.entry("listItemsRuleWithSellerId", EntryType.IN, 1 , sellerId)){
            List<OnlineShoppingCommodity> onlineShoppingCommodities = commodityDao.listCommoditiesByUserId(Long.parseLong(sellerId));
            resultMap.put("itemList", onlineShoppingCommodities);
            return "list_items";
        } catch (BlockException e) {
            return "wait";
        }
    }

    @GetMapping("/item/{commodityId}")
    public String getCommodityById(@PathVariable("commodityId") String commodityId,
                                      Map<String, Object> resultMap) {
        OnlineShoppingCommodity commodityDetail = commodityDao.getCommodityDetail(Long.parseLong(commodityId));
        resultMap.put("commodity", commodityDetail);
        return "item_detail";
    }
    @PostMapping("/searchAction")
    public String search(@RequestParam("keyWord") String keyWord,
                         Map<String, Object> resultMap) {
        List<OnlineShoppingCommodity> onlineShoppingCommodities = searchService.searchCommoditiesWithEs(keyWord, 0, 10);
        resultMap.put("itemList", onlineShoppingCommodities);
        return "search_items";
    }

    @PostConstruct
    public void CommodityControllerFlow() {
        FlowRule flowRule = new FlowRule();
        flowRule.setResource("listItemsRule");
        flowRule.setGrade(RuleConstant.FLOW_GRADE_QPS);
        flowRule.setCount(1);

        FlowRule flowRule2 = new FlowRule();
        flowRule2.setResource("listItemsRuleWithSellerId");
        flowRule2.setGrade(RuleConstant.FLOW_GRADE_QPS);
        flowRule2.setCount(2);

        List<FlowRule> flowRuleList = new ArrayList<>();
        flowRuleList.add(flowRule);
        flowRuleList.add(flowRule2);

        FlowRuleManager.loadRules(flowRuleList);
    }

}
