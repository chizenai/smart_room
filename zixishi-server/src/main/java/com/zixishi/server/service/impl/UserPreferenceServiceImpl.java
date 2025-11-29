package com.zixishi.server.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zixishi.server.entity.UserPreference;
import com.zixishi.server.mapper.UserPreferenceMapper;
import com.zixishi.server.service.UserPreferenceService;
import org.springframework.stereotype.Service;

@Service
public class UserPreferenceServiceImpl extends ServiceImpl<UserPreferenceMapper, UserPreference> implements UserPreferenceService {
}
