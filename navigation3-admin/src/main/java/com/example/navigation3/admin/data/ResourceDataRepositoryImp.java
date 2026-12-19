package com.example.navigation3.admin.data;


import com.example.navigation3.admin.dao.UmsAdminRoleRelationDao;
import com.example.navigation3.mbg.mapper.UmsAdminMapper;
import com.example.navigation3.mbg.model.UmsAdmin;
import com.example.navigation3.mbg.model.UmsAdminExample;
import com.example.navigation3.mbg.model.UmsResource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * 后台用户与角色关系管理自定义Dao
 * Created by macro on 2018/10/8.
 */
@Configuration
public class ResourceDataRepositoryImp implements ResourceDataRepository {
    @Autowired
    private UmsAdminRoleRelationDao adminRoleRelationDao;
    @Override
    public List<UmsResource> getResourceList(Long adminId) {
        //缓存中没有从数据库中获取
        List<UmsResource> resourceList = adminRoleRelationDao.getResourceList(adminId);
        return resourceList;
    }
}
