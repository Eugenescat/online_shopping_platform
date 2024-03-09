package com.qiuzhitech.onlineshopping_04.controller;

import com.qiuzhitech.onlineshopping_04.model.OnlineShoppingUser;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
public class UserController {
    Map<String, OnlineShoppingUser> users = new HashMap<>();
    @PostMapping("/users")
    public String createUser(@RequestParam("name") String name,
                             @RequestParam("email") String email,
                             Map<String, Object> resultMap) {
        OnlineShoppingUser user = new OnlineShoppingUser(name, email);
        users.put(name, user);
        resultMap.put("abc", user);
        return "user_detail";
    }

    @GetMapping("/users")
    public String getUser(@RequestParam("name") String name,
                          Map<String, Object> resultMap) {
        OnlineShoppingUser onlineShoppingUser = users.getOrDefault(name, new OnlineShoppingUser("No such Person", "@"));
        resultMap.put("abc", onlineShoppingUser);
        return "user_detail";
    }

    @GetMapping("/users2")
    public ModelAndView getUser2(@RequestParam("name") String name) {
        OnlineShoppingUser onlineShoppingUser = users.getOrDefault(name, new OnlineShoppingUser("No such Person", "@"));
        ModelAndView modelAndView = new ModelAndView();
        modelAndView.addObject("abc", onlineShoppingUser);
        modelAndView.setViewName("user_detail");
        return modelAndView;
    }
}
