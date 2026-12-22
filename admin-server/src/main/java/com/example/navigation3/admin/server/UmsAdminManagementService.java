package com.example.navigation3.admin.server;

import com.example.navigation3.admin.data.AdminManagementRepository;
import com.example.navigation3.admin.data.UserDataRepository;
import com.example.navigation3.admin.dto.UmsAdminParam;
import com.example.navigation3.admin.service.UmsAdminService;
import com.example.navigation3.mbg.model.UmsAdmin;
import com.example.navigation3.security.JwtTokenUtil;
import com.github.pagehelper.PageInfo;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Date;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UmsAdminManagementService {
    private final AdminManagementRepository repository;
    private final UserDataRepository userDataRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenUtil jwtTokenUtil;
    private final UmsAdminService umsAdminService;

    private static final Logger LOGGER = LoggerFactory.getLogger(UmsAdminManagementService.class);

    public String login(String username, String password) {
        String token = null;
        //密码需要客户端加密后传递
        try {
            UserDetails userDetails = umsAdminService.loadUserByUsername(username);
            if (!passwordEncoder.matches(password, userDetails.getPassword())) {
                throw new RuntimeException("密码不正确");
            }
            if (!userDetails.isEnabled()) {
                throw new RuntimeException("帐号已被禁用");
            }
            UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
            SecurityContextHolder.getContext().setAuthentication(authentication);
            token = jwtTokenUtil.generateToken(userDetails);
//            updateLoginTimeByUsername(username);
//            insertLoginLog(username);
        } catch (AuthenticationException e) {
            LOGGER.warn("登录异常:{}", e.getMessage());
        }
        return token;
    }

    public record AdminPage(int pageNum, int pageSize, int totalPage, long total, List<UmsAdmin> list) {}

    public AdminPage list(String keyword, int pageNum, int pageSize) {
        PageInfo<UmsAdmin> page = repository.list(keyword, pageNum, pageSize);
        page.getList().forEach(admin -> admin.setPassword(null));
        return new AdminPage(page.getPageNum(), page.getPageSize(), page.getPages(), page.getTotal(), page.getList());
    }

    public UmsAdmin register(UmsAdminParam param) {
        if (userDataRepository.getAdminByUsername(param.getUsername()) != null) return null;
        UmsAdmin admin = toRecord(param);
        admin.setCreateTime(new Date());
        admin.setStatus(1);
        try {
            repository.register(admin);
        } catch (DuplicateKeyException ex) {
            return null;
        }
        admin.setPassword(null);
        return admin;
    }

    public int update(long id, UmsAdminParam param) {
        UmsAdmin admin = toRecord(param);
        if (admin.getUsername() != null && !StringUtils.hasText(admin.getUsername())) return 0;
        if (admin.getUsername() == null && admin.getPassword() == null && admin.getIcon() == null
                && admin.getEmail() == null && admin.getNickName() == null && admin.getNote() == null
                && admin.getStatus() == null) return 0;
        admin.setId(id);
        try {
            return repository.update(admin);
        } catch (DuplicateKeyException ex) {
            return 0;
        }
    }

    private UmsAdmin toRecord(UmsAdminParam param) {
        UmsAdmin admin = new UmsAdmin();
        BeanUtils.copyProperties(param, admin, "password");
        if (StringUtils.hasText(param.getPassword())) {
            admin.setPassword(passwordEncoder.encode(param.getPassword()));
        }
        return admin;
    }
}
