package com.qiuzhitech.onlineshopping_04.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.boot.test.context.SpringBootTest;

import javax.annotation.Resource;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.when;

@SpringBootTest
@RunWith(MockitoJUnitRunner.class)
class HelloWolrdControllerTest {
    @Resource
    HelloWolrdController helloWolrdController;

    @Mock
    DependencyA fakeDependencyA;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    void add() {
        int result = helloWolrdController.addPlug2(3,5);
        assertEquals(10, result);
    }
    @Test
    void add2() {
        HelloWolrdController helloWolrdController2 =
                new HelloWolrdController(fakeDependencyA);
        when(fakeDependencyA.add(anyInt(), anyInt()))
                .thenReturn(10);
        int result = helloWolrdController2.addPlug2(121212,121215);
        assertEquals(12, result);
    }
}