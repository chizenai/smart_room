package com.zixishi.server.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zixishi.server.entity.ChatSessionMember;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ChatSessionMemberMapper extends BaseMapper<ChatSessionMember> {
}
