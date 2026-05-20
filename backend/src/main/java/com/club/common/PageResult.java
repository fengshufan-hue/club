package com.club.common;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PageResult<T> {
    private long current;
    private long size;
    private long total;
    private java.util.List<T> records;

    public static <T> PageResult<T> of(long current, long size, long total, java.util.List<T> records) {
        return new PageResult<>(current, size, total, records);
    }
}
