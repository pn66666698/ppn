package com.ppn.bishe.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

/***
 @auth 潘
 com.ppn.bishe.dto,
 30925
 2025/10/9
 */
@Data
@AllArgsConstructor
public class PageResult<E> {
 private Long total;
 private List<E> data;
}
