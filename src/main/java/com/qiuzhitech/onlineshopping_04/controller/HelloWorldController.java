package com.qiuzhitech.onlineshopping_04.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

@Controller
class HelloWorldController {
    @Resource
    DependencyA dependencyA;
    public HelloWorldController(DependencyA a) {
        this.dependencyA = a;
    }

    public int addPlug2(int a, int b) {
        return dependencyA.add(a,b) + 2;
    }
    @ResponseBody
    @PostMapping("/hello")
    public String postHello() {
        return "Insert a Hello world!";
    }

    @ResponseBody
    @GetMapping("/hello")
    public String getHello() {
        return "get a Hello world!";
    }
    @RequestMapping("/hello2")
    public String hello2() {
        return "hello";
    }

    @RequestMapping("/echo/{text}")
    public String hello(@PathVariable("text") String text) {
        return "Your Input: " + text;
    }
}