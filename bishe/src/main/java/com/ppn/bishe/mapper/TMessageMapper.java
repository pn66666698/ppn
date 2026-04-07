package com.ppn.bishe.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ppn.bishe.dto.AdminChatDTO;
import com.ppn.bishe.entity.TMessage;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@Mapper
public interface TMessageMapper extends BaseMapper<TMessage> {
    int deleteByPrimaryKey(Long messageId);

    int insert(TMessage record);

    int insertSelective(TMessage record);

    TMessage selectByPrimaryKey(Long messageId);

    int updateByPrimaryKeySelective(TMessage record);

    int updateByPrimaryKey(TMessage record);

    List<AdminChatDTO> getAllHistory(@Param("userId") Integer currentUserId);


    /**
     * 批量更新消息状态为已读，并设置阅读时间
     * @param messageIds 未读消息ID列表
     * @param adminId 管理员ID（确保只更新接收者为当前管理员的消息）
     */
    void updateStatus(@Param("messageIds") List<Long> messageIds, @Param("adminId") Integer adminId);
}