package com.example.navigation3.admin;

import com.example.navigation3.admin.controller.*;
import com.example.navigation3.admin.server.*;
import com.example.navigation3.security.DynamicAuthorizationManager;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class MenuResourceMvcTest {
    private final UmsMenuService menus = mock(UmsMenuService.class);
    private final UmsResourceService resources = mock(UmsResourceService.class);
    private final UmsResourceCategoryService categories = mock(UmsResourceCategoryService.class);
    private final DynamicAuthorizationManager rules = mock(DynamicAuthorizationManager.class);
    private final MockMvc mvc;

    MenuResourceMvcTest() {
        var menu = new UmsMenuController();
        var resource = new UmsResourceController();
        var category = new UmsResourceCategoryController();
        ReflectionTestUtils.setField(menu, "menuService", menus);
        ReflectionTestUtils.setField(resource, "resourceService", resources);
        ReflectionTestUtils.setField(resource, "authorizationManager", rules);
        ReflectionTestUtils.setField(category, "resourceCategoryService", categories);
        mvc = MockMvcBuilders.standaloneSetup(menu, resource, category).build();
    }

    private void postJson(String path) throws Exception {
        mvc.perform(post(path).contentType(MediaType.APPLICATION_JSON).content("{\"name\":\"test\"}"))
                .andExpect(jsonPath("$.data").value(1));
    }

    @Test
    void menuRoutes() throws Exception {
        when(menus.create(any())).thenReturn(1);
        when(menus.update(eq(7L), any())).thenReturn(1);
        when(menus.updateHidden(7L, 1)).thenReturn(1);
        when(menus.delete(7L)).thenReturn(1);
        mvc.perform(get("/menu/list/0")).andExpect(jsonPath("$.data.list").isArray());
        verify(menus).list(0L, 5, 1);
        postJson("/menu/create");
        postJson("/menu/update/7");
        mvc.perform(get("/menu/7")).andExpect(status().isOk());
        verify(menus).getItem(7L);
        mvc.perform(post("/menu/updateHidden/7").param("hidden", "1")).andExpect(jsonPath("$.data").value(1));
        mvc.perform(post("/menu/delete/7")).andExpect(jsonPath("$.data").value(1));
        mvc.perform(get("/menu/treeList")).andExpect(jsonPath("$.data").isArray());
    }

    @Test
    void resourceRoutesInvalidateOnlyAfterSuccessfulWrites() throws Exception {
        when(resources.create(any())).thenReturn(1);
        when(resources.update(eq(7L), any())).thenReturn(1);
        when(resources.delete(7L)).thenReturn(1, 0);
        mvc.perform(get("/resource/list").param("categoryId", "2").param("nameKeyword", "name").param("urlKeyword", "/menu"))
                .andExpect(jsonPath("$.data.list").isArray());
        verify(resources).list(2L, "name", "/menu", 5, 1);
        mvc.perform(get("/resource/listAll")).andExpect(jsonPath("$.data").isArray());
        postJson("/resource/create");
        postJson("/resource/update/7");
        mvc.perform(post("/resource/delete/7")).andExpect(jsonPath("$.data").value(1));
        mvc.perform(post("/resource/delete/7")).andExpect(jsonPath("$.data").doesNotExist());
        verify(rules, times(3)).clearDataSource();
    }

    @Test
    void resourceCategoryRoutes() throws Exception {
        when(categories.create(any())).thenReturn(1);
        when(categories.update(eq(7L), any())).thenReturn(1);
        when(categories.delete(7L)).thenReturn(1);
        mvc.perform(get("/resourceCategory/listAll")).andExpect(jsonPath("$.data").isArray());
        postJson("/resourceCategory/create");
        postJson("/resourceCategory/update/7");
        mvc.perform(post("/resourceCategory/delete/7")).andExpect(jsonPath("$.data").value(1));
    }
}
