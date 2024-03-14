package com.qiuzhitech.onlineshopping_04.config;

import com.qiuzhitech.onlineshopping_04.model.OnlineShoppingUser;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class UserConfig {
    @Bean(name = "nobody")
    public OnlineShoppingUser userProvider() {
        return new OnlineShoppingUser("0", "Nobody", "@");
    }

    @Bean(name = "lisi")
    public OnlineShoppingUser userProvider2() {
        return new OnlineShoppingUser("0", "lisi", "@");
    }
}
