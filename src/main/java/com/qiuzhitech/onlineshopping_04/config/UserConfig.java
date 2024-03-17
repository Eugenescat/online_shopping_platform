package com.qiuzhitech.onlineshopping_04.config;

import com.qiuzhitech.onlineshopping_04.model.OnlineShoppingTestUser;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class UserConfig {
    @Bean(name = "nobody")
    public OnlineShoppingTestUser userProvider() {
        return new OnlineShoppingTestUser("0", "Nobody", "@");
    }

    @Bean(name = "lisi")
    public OnlineShoppingTestUser userProvider2() {
        return new OnlineShoppingTestUser("0", "lisi", "@");
    }
}
