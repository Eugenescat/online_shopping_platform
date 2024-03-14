package com.qiuzhitech.onlineshopping_04.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

@Data
@AllArgsConstructor
@Builder
public class OnlineShoppingUser {
    public String id;
    public String name;
    public String email;

}
