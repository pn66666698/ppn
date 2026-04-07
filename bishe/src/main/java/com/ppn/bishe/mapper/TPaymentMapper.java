package com.ppn.bishe.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ppn.bishe.entity.TPayment;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

@Repository
@Mapper
public interface TPaymentMapper extends BaseMapper<TPayment> {
    int deleteByPrimaryKey(Integer paymentId);

    int insert(TPayment record);

    int insertSelective(TPayment record);

    TPayment selectByPrimaryKey(Integer paymentId);

    int updateByPrimaryKeySelective(TPayment record);

    int updateByPrimaryKey(TPayment record);
}