package com.hrms.dto;

import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * 一道题。go 版把结构体直接序列化成 {"Num":..,"Title":..,"Items":[..],"Ans":..}，
 * 这里用别名同时接受大小写两种键，兼容历史数据。
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class ExampleItem {

    @JsonAlias("Num")
    private int num;

    @JsonAlias("Title")
    private String title;

    @JsonAlias("Items")
    private List<String> items = new ArrayList<>();

    @JsonAlias("Ans")
    private String ans;

    public int getNum() { return num; }
    public void setNum(int num) { this.num = num; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public List<String> getItems() { return items; }
    public void setItems(List<String> items) { this.items = items; }
    public String getAns() { return ans; }
    public void setAns(String ans) { this.ans = ans; }
}
