package com.example.mybackend.mapper;

import com.example.mybackend.entity.SysUser;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface SysUserMapper {

    SysUser selectByUsername(@Param("username") String username);

    SysUser selectById(@Param("id") Long id);

    int insert(SysUser sysUser);

    int update(SysUser sysUser);

    Long countByUsername(@Param("username") String username);
}
