package com.example.navigation3.admin.data;


import com.example.navigation3.admin.service.UmsAdminService;
import com.example.navigation3.mbg.mapper.UmsAdminMapper;
import com.example.navigation3.mbg.model.UmsAdmin;
import com.example.navigation3.mbg.model.UmsAdminExample;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * 后台用户与角色关系管理自定义Dao
 * Created by macro on 2018/10/8.
 */
@Configuration
public class UserDataRepositoryImp implements UserDataRepository {
    @Autowired
    private UmsAdminMapper adminMapper;

    public UmsAdmin getAdminByUsername(String username) {
        UmsAdmin admin = null;
        //缓存中没有从数据库中获取
        UmsAdminExample example = new UmsAdminExample();
        example.createCriteria().andUsernameEqualTo(username);
        List<UmsAdmin> adminList = adminMapper.selectByExample(example);
        if (adminList != null && adminList.size() > 0) {
            admin = adminList.get(0);
            return admin;
        }
        return null;
    }
}
