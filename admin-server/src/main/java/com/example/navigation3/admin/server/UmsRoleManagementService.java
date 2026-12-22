package com.example.navigation3.admin.server;

import com.example.navigation3.admin.dao.UmsRoleDao;
import com.example.navigation3.mbg.mapper.*;
import com.example.navigation3.mbg.model.*;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.Date;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UmsRoleManagementService {
    private final UmsRoleMapper roles;
    private final UmsRoleDao roleDao;
    private final UmsRoleMenuRelationMapper roleMenus;
    private final UmsRoleResourceRelationMapper roleResources;
    private final UmsAdminRoleRelationMapper adminRoles;
    private final UmsMenuMapper menus;
    private final UmsResourceMapper resources;

    public record RolePage(int pageNum, int pageSize, int totalPage, long total, List<UmsRole> list) {}

    public RolePage list(String keyword, int pageNum, int pageSize) {
        UmsRoleExample example = orderedRoles();
        if (StringUtils.hasText(keyword)) example.createCriteria().andNameLike("%" + keyword + "%");
        PageInfo<UmsRole> page = PageHelper.startPage(pageNum, pageSize)
                .doSelectPageInfo(() -> roles.selectByExample(example));
        return new RolePage(page.getPageNum(), page.getPageSize(), page.getPages(), page.getTotal(), page.getList());
    }

    public List<UmsRole> listAll() {
        return roles.selectByExample(orderedRoles());
    }

    private UmsRoleExample orderedRoles() {
        UmsRoleExample example = new UmsRoleExample();
        example.setOrderByClause("sort asc, id asc");
        return example;
    }

    public int create(UmsRole role) {
        if (!StringUtils.hasText(role.getName()) || !validStatus(role.getStatus())) return 0;
        role.setId(null);
        role.setAdminCount(0);
        role.setSort(0);
        role.setCreateTime(new Date());
        if (role.getStatus() == null) role.setStatus(1);
        return roles.insertSelective(role);
    }

    public int update(long id, UmsRole role) {
        if (!validStatus(role.getStatus()) || (role.getName() != null && !StringUtils.hasText(role.getName()))) return 0;
        if (role.getName() == null && role.getDescription() == null && role.getStatus() == null && role.getSort() == null) return 0;
        role.setId(id);
        role.setCreateTime(null);
        role.setAdminCount(null);
        return roles.updateByPrimaryKeySelective(role);
    }

    private boolean validStatus(Integer status) {
        return status == null || status == 0 || status == 1;
    }

    @Transactional
    public int delete(List<Long> ids) {
        if (ids.isEmpty() || !validIds(ids)) return 0;
        UmsAdminRoleRelationExample admins = new UmsAdminRoleRelationExample();
        admins.createCriteria().andRoleIdIn(ids);
        adminRoles.deleteByExample(admins);
        UmsRoleMenuRelationExample menuLinks = new UmsRoleMenuRelationExample();
        menuLinks.createCriteria().andRoleIdIn(ids);
        roleMenus.deleteByExample(menuLinks);
        UmsRoleResourceRelationExample resourceLinks = new UmsRoleResourceRelationExample();
        resourceLinks.createCriteria().andRoleIdIn(ids);
        roleResources.deleteByExample(resourceLinks);
        UmsRoleExample example = new UmsRoleExample();
        example.createCriteria().andIdIn(ids);
        return roles.deleteByExample(example);
    }

    public List<UmsMenu> listMenu(long id) {
        return roleDao.getMenuListByRoleId(id);
    }

    public List<UmsResource> listResource(long id) {
        return roleDao.getResourceListByRoleId(id);
    }

    @Transactional
    public int allocMenu(long roleId, List<Long> menuIds) {
        if (!validIds(menuIds) || roles.selectByPrimaryKey(roleId) == null) return -1;
        List<Long> ids = menuIds.stream().distinct().toList();
        if (!ids.isEmpty()) {
            UmsMenuExample example = new UmsMenuExample();
            example.createCriteria().andIdIn(ids);
            if (menus.countByExample(example) != ids.size()) return -1;
        }
        UmsRoleMenuRelationExample previous = new UmsRoleMenuRelationExample();
        previous.createCriteria().andRoleIdEqualTo(roleId);
        roleMenus.deleteByExample(previous);
        for (Long id : ids) {
            UmsRoleMenuRelation link = new UmsRoleMenuRelation();
            link.setRoleId(roleId);
            link.setMenuId(id);
            roleMenus.insertSelective(link);
        }
        return ids.size();
    }

    @Transactional
    public int allocResource(long roleId, List<Long> resourceIds) {
        if (!validIds(resourceIds) || roles.selectByPrimaryKey(roleId) == null) return -1;
        List<Long> ids = resourceIds.stream().distinct().toList();
        if (!ids.isEmpty()) {
            UmsResourceExample example = new UmsResourceExample();
            example.createCriteria().andIdIn(ids);
            if (resources.countByExample(example) != ids.size()) return -1;
        }
        UmsRoleResourceRelationExample previous = new UmsRoleResourceRelationExample();
        previous.createCriteria().andRoleIdEqualTo(roleId);
        roleResources.deleteByExample(previous);
        for (Long id : ids) {
            UmsRoleResourceRelation link = new UmsRoleResourceRelation();
            link.setRoleId(roleId);
            link.setResourceId(id);
            roleResources.insertSelective(link);
        }
        return ids.size();
    }

    private boolean validIds(List<Long> ids) {
        return ids.stream().allMatch(id -> id != null && id > 0);
    }
}
