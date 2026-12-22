package com.example.navigation3.admin.data;

import com.example.navigation3.admin.dao.UmsAdminRoleRelationDao;
import com.example.navigation3.mbg.mapper.UmsAdminMapper;
import com.example.navigation3.mbg.mapper.UmsAdminRoleRelationMapper;
import com.example.navigation3.mbg.mapper.UmsRoleMapper;
import com.example.navigation3.mbg.model.*;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Objects;

@Repository
@RequiredArgsConstructor
public class AdminManagementRepository {
    private final UmsAdminMapper admins;
    private final UmsAdminRoleRelationMapper relations;
    private final UmsAdminRoleRelationDao roleDao;
    private final UmsRoleMapper roles;

    public PageInfo<UmsAdmin> list(String keyword, int pageNum, int pageSize) {
        UmsAdminExample example = new UmsAdminExample();
        if (StringUtils.hasText(keyword)) {
            String pattern = "%" + keyword + "%";
            example.createCriteria().andUsernameLike(pattern);
            example.or().andNickNameLike(pattern);
        }
        example.setOrderByClause("id asc");
        return PageHelper.startPage(pageNum, pageSize)
                .doSelectPageInfo(() -> admins.selectByExample(example));
    }

    @Transactional
    public void register(UmsAdmin admin) {
        admins.insertSelective(admin);
        // The original seed contains role assignments for IDs with no account.
        clearRoles(admin.getId());
    }

    public int update(UmsAdmin admin) {
        return admins.updateByPrimaryKeySelective(admin);
    }

    @Transactional
    public int delete(long id) {
        int count = admins.deleteByPrimaryKey(id);
        if (count > 0) clearRoles(id);
        return count;
    }

    public List<UmsRole> getRoles(long id) {
        return roleDao.getRoleList(id);
    }

    @Transactional
    public int replaceRoles(long id, List<Long> roleIds) {
        if (admins.selectByPrimaryKey(id) == null || roleIds.stream().anyMatch(Objects::isNull)) return -1;
        List<Long> ids = roleIds.stream().distinct().toList();
        if (!ids.isEmpty()) {
            UmsRoleExample example = new UmsRoleExample();
            example.createCriteria().andIdIn(ids);
            if (roles.countByExample(example) != ids.size()) return -1;
        }
        clearRoles(id);
        if (ids.isEmpty()) return 0;
        return roleDao.insertList(ids.stream().map(roleId -> {
            UmsAdminRoleRelation relation = new UmsAdminRoleRelation();
            relation.setAdminId(id);
            relation.setRoleId(roleId);
            return relation;
        }).toList());
    }

    private void clearRoles(long id) {
        UmsAdminRoleRelationExample example = new UmsAdminRoleRelationExample();
        example.createCriteria().andAdminIdEqualTo(id);
        relations.deleteByExample(example);
    }
}
