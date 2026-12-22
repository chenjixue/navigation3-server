package com.example.navigation3.admin.controller;

import cn.hutool.core.collection.CollUtil;
import com.example.navigation3.admin.server.UmsAdminManagementService;
import com.example.navigation3.admin.data.AdminManagementRepository;
import com.example.navigation3.admin.dto.UmsAdminParam;
import com.example.navigation3.admin.dao.UmsAdminRoleRelationDao;
import com.example.navigation3.admin.dao.UmsRoleDao;
import com.example.navigation3.admin.data.UserDataRepository;
import com.example.navigation3.mbg.model.UmsRole;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import com.example.navigation3.mbg.model.UmsAdmin;

import java.security.Principal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import com.example.navigation3.admin.dto.UmsAdminLoginParam;
import com.example.navigation3.common.CommonResult;

/**
 * 后台用户管理Controller
 * Created by macro on 2018/4/26.
 */
@Controller
@Tag(name = "UmsAdminController", description = "后台用户管理")
@RequestMapping("/admin")
public class UmsAdminController {
    @Value("${jwt.tokenHeader}")
    private String tokenHeader;
    @Value("${jwt.tokenHead}")
    private String tokenHead;
    @Autowired
    private UserDataRepository userDataRepository;
    @Autowired
    private UmsRoleDao roleDao;
    @Autowired
    private UmsAdminRoleRelationDao adminRoleRelationDao;
    @Autowired
    private UmsAdminManagementService managementService;
    @Autowired
    private AdminManagementRepository managementRepository;

    @Operation(summary = "分页查询管理员，按用户名或昵称筛选")
    @GetMapping("/list")
    @ResponseBody
    public CommonResult<UmsAdminManagementService.AdminPage> list(@RequestParam(required = false) String keyword,
                                                                  @RequestParam(defaultValue = "5") int pageSize, @RequestParam(defaultValue = "1") int pageNum) {
        if (pageSize < 1 || pageSize > 100 || pageNum < 1) return CommonResult.validateFailed("分页参数无效");
        return CommonResult.success(managementService.list(keyword, pageNum, pageSize));
    }

    @Operation(summary = "注册管理员，初始不分配角色")
    @PostMapping("/register")
    @ResponseBody
    public CommonResult<UmsAdmin> register(@Validated(UmsAdminParam.Registration.class) @RequestBody UmsAdminParam param) {
        UmsAdmin admin = managementService.register(param);
        return admin == null ? CommonResult.failed("用户名已存在") : CommonResult.success(admin);
    }

    @Operation(summary = "修改管理员资料，密码留空时保持不变")
    @PostMapping("/update/{id}")
    @ResponseBody
    public CommonResult<Integer> update(@PathVariable long id, @Validated @RequestBody UmsAdminParam param) {
        return affected(managementService.update(id, param));
    }

    @Operation(summary = "修改管理员状态：0 禁用，1 启用")
    @PostMapping("/updateStatus/{id}")
    @ResponseBody
    public CommonResult<Integer> updateStatus(@PathVariable long id, @RequestParam int status) {
        if (status != 0 && status != 1) return CommonResult.validateFailed("status 只能是 0 或 1");
        UmsAdminParam param = new UmsAdminParam();
        param.setStatus(status);
        return affected(managementService.update(id, param));
    }

    @Operation(summary = "删除管理员及其角色关联")
    @PostMapping("/delete/{id}")
    @ResponseBody
    public CommonResult<Integer> delete(@PathVariable long id) {
        return affected(managementRepository.delete(id));
    }

    @Operation(summary = "查询管理员的角色")
    @GetMapping("/role/{id}")
    @ResponseBody
    public CommonResult<List<UmsRole>> getRoles(@PathVariable long id) {
        return CommonResult.success(managementRepository.getRoles(id));
    }

    @Operation(summary = "替换管理员角色，传空列表清除全部角色")
    @PostMapping("/role/update")
    @ResponseBody
    public CommonResult<Integer> updateRoles(@RequestParam long adminId, @RequestParam List<Long> roleIds) {
        int count = managementRepository.replaceRoles(adminId, roleIds);
        return count < 0 ? CommonResult.failed("用户或角色不存在") : CommonResult.success(count);
    }

    private CommonResult<Integer> affected(int count) {
        return count > 0 ? CommonResult.success(count) : CommonResult.failed();
    }

    @Operation(summary = "登录以后返回token")
    @RequestMapping(value = "/login", method = RequestMethod.POST)
    @ResponseBody
    public CommonResult login(@Validated @RequestBody UmsAdminLoginParam umsAdminLoginParam) {
        String token = managementService.login(umsAdminLoginParam.getUsername(), umsAdminLoginParam.getPassword());
        if (token == null) {
            return CommonResult.validateFailed("用户名或密码错误");
        }
        Map<String, String> tokenMap = new HashMap<>();
        tokenMap.put("token", token);
        tokenMap.put("tokenHead", tokenHead);
        return CommonResult.success(tokenMap);
    }

    @Operation(summary = "管理员退出登录", description = "成功后客户端应删除 JWT；该接口不吊销已签发的令牌。")
    @PostMapping("/logout")
    @ResponseBody
    public CommonResult<Void> logout(Principal principal) {
        if (principal == null) return CommonResult.unauthorized(null);
        SecurityContextHolder.clearContext();
        return CommonResult.success(null);
    }

    @Operation(summary = "获取当前登录用户信息")
    @RequestMapping(value = "/info", method = RequestMethod.GET)
    @ResponseBody
    public CommonResult getAdminInfo(Principal principal) {
        if(principal==null){
            return CommonResult.unauthorized(null);
        }
        String username = principal.getName();
        UmsAdmin umsAdmin = userDataRepository.getAdminByUsername(username);
        Map<String, Object> data = new HashMap<>();
        data.put("username", umsAdmin.getUsername());
        data.put("menus", roleDao.getMenuList(umsAdmin.getId()));
        data.put("icon", umsAdmin.getIcon());
        List<UmsRole> roleList = adminRoleRelationDao.getRoleList(umsAdmin.getId());
        if(CollUtil.isNotEmpty(roleList)){
            List<String> roles = roleList.stream().map(UmsRole::getName).collect(Collectors.toList());
            data.put("roles",roles);
        }
        return CommonResult.success(data);
    }

}
