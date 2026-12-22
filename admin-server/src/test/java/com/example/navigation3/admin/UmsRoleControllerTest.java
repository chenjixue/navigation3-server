package com.example.navigation3.admin;

import com.example.navigation3.admin.controller.UmsRoleController;
import com.example.navigation3.admin.server.UmsRoleManagementService;
import com.example.navigation3.mbg.model.UmsRole;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class UmsRoleControllerTest {
    private final UmsRoleManagementService roles = mock(UmsRoleManagementService.class);
    private final MockMvc mvc = MockMvcBuilders.standaloneSetup(new UmsRoleController(roles)).build();

    @Test
    void listUsesMallPaginationAndBindsRoleQueries() throws Exception {
        when(roles.list("editor", 1, 5)).thenReturn(new UmsRoleManagementService.RolePage(1, 5, 0, 0, List.of()));
        mvc.perform(get("/role/list").param("keyword", "editor")).andExpect(jsonPath("$.data.pageSize").value(5));
        mvc.perform(get("/role/listAll")).andExpect(jsonPath("$.data").isArray());
        mvc.perform(get("/role/listMenu/7")).andExpect(jsonPath("$.data").isArray());
        mvc.perform(get("/role/listResource/7")).andExpect(jsonPath("$.data").isArray());
        verify(roles).listMenu(7);
        verify(roles).listResource(7);
    }

    @Test
    void acceptsJsonForRoleAndParametersForStatusAndDelete() throws Exception {
        when(roles.create(any())).thenReturn(1);
        when(roles.update(eq(7L), any())).thenReturn(1);
        when(roles.delete(List.of(7L, 8L))).thenReturn(2);
        mvc.perform(post("/role/create").contentType(MediaType.APPLICATION_JSON).content("{\"name\":\"editor\"}"))
                .andExpect(jsonPath("$.data").value(1));
        mvc.perform(post("/role/update/7").contentType(MediaType.APPLICATION_JSON).content("{\"description\":\"edit\"}"))
                .andExpect(jsonPath("$.data").value(1));
        mvc.perform(post("/role/updateStatus/7").param("status", "0")).andExpect(jsonPath("$.data").value(1));
        verify(roles).update(eq(7L), argThat((UmsRole r) -> Integer.valueOf(0).equals(r.getStatus())));
        mvc.perform(post("/role/delete").param("ids", "7,8")).andExpect(jsonPath("$.data").value(2));
    }

    @Test
    void allocationRequiresExplicitListEvenWhenClearing() throws Exception {
        when(roles.allocMenu(7, List.of(2L, 3L))).thenReturn(2);
        mvc.perform(post("/role/allocMenu").param("roleId", "7").param("menuIds", "2,3"))
                .andExpect(jsonPath("$.data").value(2));
        mvc.perform(post("/role/allocResource").param("roleId", "7")).andExpect(status().isBadRequest());
        verify(roles, never()).allocResource(anyLong(), anyList());
        mvc.perform(post("/role/allocResource").param("roleId", "7").param("resourceIds", ""))
                .andExpect(jsonPath("$.data").value(0));
        verify(roles).allocResource(7, List.of());
    }
}
