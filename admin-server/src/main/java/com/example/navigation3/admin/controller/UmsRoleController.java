package com.example.navigation3.admin.controller;

import com.example.navigation3.admin.server.UmsRoleManagementService;
import com.example.navigation3.common.CommonResult;
import com.example.navigation3.mbg.model.UmsMenu;
import com.example.navigation3.mbg.model.UmsResource;
import com.example.navigation3.mbg.model.UmsRole;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/role")
@Tag(name = "UmsRoleController", description = "后台角色管理")
@RequiredArgsConstructor
public class UmsRoleController {
    private final UmsRoleManagementService roles;

    @GetMapping("/list")
    @Operation(summary = "按名称分页查询角色")
    public CommonResult<UmsRoleManagementService.RolePage> list(@RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "5") int pageSize, @RequestParam(defaultValue = "1") int pageNum) {
        if (pageSize < 1 || pageSize > 100 || pageNum < 1) return CommonResult.validateFailed("分页参数无效");
        return CommonResult.success(roles.list(keyword, pageNum, pageSize));
    }

    @GetMapping("/listAll")
    @Operation(summary = "查询所有角色")
    public CommonResult<List<UmsRole>> listAll() {
        return CommonResult.success(roles.listAll());
    }

    @PostMapping("/create")
    @Operation(summary = "添加角色")
    public CommonResult<Integer> create(@RequestBody UmsRole role) {
        return affected(roles.create(role));
    }

    @PostMapping("/update/{id}")
    @Operation(summary = "修改角色")
    public CommonResult<Integer> update(@PathVariable long id, @RequestBody UmsRole role) {
        return affected(roles.update(id, role));
    }

    @PostMapping("/updateStatus/{id}")
    @Operation(summary = "修改角色状态：0 禁用，1 启用")
    public CommonResult<Integer> updateStatus(@PathVariable long id, @RequestParam int status) {
        if (status != 0 && status != 1) return CommonResult.validateFailed("status 只能是 0 或 1");
        UmsRole role = new UmsRole();
        role.setStatus(status);
        return affected(roles.update(id, role));
    }

    @PostMapping("/delete")
    @Operation(summary = "批量删除角色及其关联")
    public CommonResult<Integer> delete(@RequestParam List<Long> ids) {
        return affected(roles.delete(ids));
    }

    @GetMapping("/listMenu/{roleId}")
    @Operation(summary = "获取角色的菜单")
    public CommonResult<List<UmsMenu>> listMenu(@PathVariable long roleId) {
        return CommonResult.success(roles.listMenu(roleId));
    }

    @GetMapping("/listResource/{roleId}")
    @Operation(summary = "获取角色的资源")
    public CommonResult<List<UmsResource>> listResource(@PathVariable long roleId) {
        return CommonResult.success(roles.listResource(roleId));
    }

    @PostMapping("/allocMenu")
    @Operation(summary = "替换角色菜单，显式传空列表可清空")
    public CommonResult<Integer> allocMenu(@RequestParam long roleId, @RequestParam List<Long> menuIds) {
        int count = roles.allocMenu(roleId, menuIds);
        return count < 0 ? CommonResult.failed("角色或菜单不存在") : CommonResult.success(count);
    }

    @PostMapping("/allocResource")
    @Operation(summary = "替换角色资源，显式传空列表可清空")
    public CommonResult<Integer> allocResource(@RequestParam long roleId, @RequestParam List<Long> resourceIds) {
        int count = roles.allocResource(roleId, resourceIds);
        return count < 0 ? CommonResult.failed("角色或资源不存在") : CommonResult.success(count);
    }

    private CommonResult<Integer> affected(int count) {
        return count > 0 ? CommonResult.success(count) : CommonResult.failed();
    }
}
