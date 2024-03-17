package com.qiuzhitech.onlineshopping_04.controller;

import com.qiuzhitech.onlineshopping_04.model.OnlineShoppingTestUser;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.Map;

@Controller
public class UserController {
    @Resource(name = "nobody")
    OnlineShoppingTestUser user;

    Map<String, OnlineShoppingTestUser> users = new HashMap<>();
    @PostMapping("/users")
    public String createUser(@RequestParam("id") String id,
                             @RequestParam("name") String name,
                             @RequestParam("email") String email,
                             Map<String, Object> resultMap) {
        OnlineShoppingTestUser user = OnlineShoppingTestUser.builder()
                .id(id)
                .email(email)
                .name(name)
                .build();
        users.put(id, user);
        resultMap.put("abc", user);
        return "user_detail";
    }

    @GetMapping("/users/{id}")
    public String getUser(@PathVariable("id") String id,
                          Map<String, Object> resultMap) {
        OnlineShoppingTestUser onlineShoppingUser = users.getOrDefault(id, user);
        resultMap.put("abc", onlineShoppingUser);
        return "user_detail";
    }

    @DeleteMapping("/users/{id}")
    public String deleteUser(@PathVariable("id") String id,
                          Map<String, Object> resultMap) {
        users.remove(id);
        resultMap.put("users", users.values());
        return "user_list";
    }
    @GetMapping("/users")
    public String getUsers(Map<String, Object> resultMap) {
        resultMap.put("users", users.values());
        return "user_list";
    }

    @PutMapping("/users/{id}")
    public String updateUser(@PathVariable("id") String id,
                           @RequestParam("name") String name,
                           @RequestParam("email") String email,
                           Map<String, Object> resultMap) {
        OnlineShoppingTestUser user = users.remove(id);
        user.setName(name);
        user.setEmail(email);
        users.put(id, user);
        resultMap.put("abc", user);
        return "user_detail";
    }
    @GetMapping("/users2")
    public ModelAndView getUser2(@RequestParam("name") String name) {
        OnlineShoppingTestUser onlineShoppingUser = users.getOrDefault(name, user);
        ModelAndView modelAndView = new ModelAndView();
        modelAndView.addObject("abc", onlineShoppingUser);
        modelAndView.setViewName("user_detail");
        return modelAndView;
    }
}
