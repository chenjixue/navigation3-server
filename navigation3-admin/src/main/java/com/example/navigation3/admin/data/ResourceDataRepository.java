package com.example.navigation3.admin.data;


import com.example.navigation3.mbg.model.UmsAdmin;
import com.example.navigation3.mbg.model.UmsResource;

import java.util.List;

/**
 * 后台用户与角色关系管理自定义Dao
 * Created by macro on 2018/10/8.
 */
public interface ResourceDataRepository {
    public List<UmsResource> getResourceList(Long adminId);
}
