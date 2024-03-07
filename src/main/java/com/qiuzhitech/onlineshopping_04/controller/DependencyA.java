package com.qiuzhitech.onlineshopping_04.controller;

import org.springframework.stereotype.Service;

@Service
public class DependencyA
{
    public int add(int a, int b) {
        return a + b;
    }
}
