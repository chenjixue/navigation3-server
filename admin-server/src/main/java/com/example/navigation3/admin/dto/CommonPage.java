package com.example.navigation3.admin.dto;

import com.github.pagehelper.PageInfo;
import java.util.List;

public record CommonPage<T>(int pageNum, int pageSize, int totalPage, long total, List<T> list) {
    public static <T> CommonPage<T> restPage(List<T> list) {
        PageInfo<T> page = new PageInfo<>(list);
        return new CommonPage<>(page.getPageNum(), page.getPageSize(), page.getPages(), page.getTotal(), list);
    }
}
