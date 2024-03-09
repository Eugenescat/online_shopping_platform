package com.qiuzhitech.onlineshopping_04.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.boot.test.context.SpringBootTest;

import javax.annotation.Resource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.when;

@SpringBootTest
public class HelloWorldControllerTest {
    @Resource
    HelloWorldController helloWorldController;

    @Mock
    DependencyA fakeDependencyA;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    void add() {
        int result = helloWorldController.addPlug2(3,5);
        assertEquals(10, result);
    }
    @Test
    void add2() {
        HelloWorldController helloWorldController2 =
                new HelloWorldController(fakeDependencyA);
        when(fakeDependencyA.add(anyInt(), anyInt()))
                .thenReturn(10);
        int result = helloWorldController2.addPlug2(121212,121215);
        assertEquals(12,result);
    }
}