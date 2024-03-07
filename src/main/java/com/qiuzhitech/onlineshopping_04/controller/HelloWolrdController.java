package com.qiuzhitech.onlineshopping_04.controller;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

@RestController
class HelloWolrdController {
    @Resource
    DependencyA dependencyA;
    public HelloWolrdController(DependencyA a) {
        this.dependencyA = a;
    }

    public int addPlug2(int a, int b) {
        return dependencyA.add(a,b) + 2;
    }

    @RequestMapping("/hello")
    public String hello() {
        return "Hello world!";
    }

    @RequestMapping("/echo/{text}")
    public String hello(@PathVariable("text") String text) {
        return "Your Input: " + text;
    }
}