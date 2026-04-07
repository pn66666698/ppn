package com.ppn.bishe.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ppn.bishe.entity.TUser;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Repository
@Mapper
public interface TUserMapper extends BaseMapper<TUser> {

    int deleteByPrimaryKey(Integer userId);

    int insert(TUser record);

    int insertSelective(TUser record);

    TUser selectByPrimaryKey(Integer userId);

    int updateByPrimaryKeySelective(TUser record);

    int updateByPrimaryKey(TUser record);

    @Select("select * from t_user where username = #{username}")
    TUser getUserByName(String username);

    @Select("select * from t_user where phone = #{phone}")
    TUser selectByPhone(String phone);

    @Update("update t_user set avatar = #{avatar},update_time = now() where user_id = #{userId}")
    int updateAvatar(TUser user);

    @Update("update t_user set password = #{password},update_time = now() where user_id = #{userId}")
    void updatePassword(TUser user);

    @Update("update t_user set nickname = #{nickname},phone = #{phone},email = #{email},update_time = now() where user_id = #{userId}")
    int updateUserInfo(TUser user);

    /**
     * 按条件查询总条数
     */
    Long countByCondition(Map<String, Object> params);

    /**
     * 按条件分页查询数据
     */
    List<TUser> selectByPage(Map<String, Object> params);
}