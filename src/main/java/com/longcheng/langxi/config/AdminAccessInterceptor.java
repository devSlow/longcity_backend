package com.longcheng.langxi.config;

import com.longcheng.langxi.common.exception.BusinessException;
import com.longcheng.langxi.common.result.ResultCodeEnum;
import com.longcheng.langxi.model.entity.SysUser;
import com.longcheng.langxi.service.SysUserService;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jws;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@Component
@RequiredArgsConstructor
public class AdminAccessInterceptor implements HandlerInterceptor {

    public static final String CURRENT_ADMIN_USER_ATTR = "currentAdminUser";

    private final SysUserService sysUserService;
    private final JwtTokenService jwtTokenService;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if ("GET".equalsIgnoreCase(request.getMethod())) {
            return true;
        }
        if ("/admin/login".equals(request.getRequestURI())) {
            return true;
        }
        String authorization = request.getHeader("Authorization");
        if (authorization == null || !authorization.startsWith("Bearer ")) {
            throw new BusinessException(ResultCodeEnum.FORBIDDEN, "未登录或登录已失效");
        }
        String token = authorization.substring(7).trim();
        if (token.isEmpty()) {
            throw new BusinessException(ResultCodeEnum.FORBIDDEN, "未登录或登录已失效");
        }
        Jws<Claims> claimsJws;
        try {
            claimsJws = jwtTokenService.parseToken(token);
        } catch (ExpiredJwtException e) {
            throw new BusinessException(ResultCodeEnum.FORBIDDEN, "登录已过期，请重新登录");
        } catch (JwtException | IllegalArgumentException e) {
            throw new BusinessException(ResultCodeEnum.FORBIDDEN, "登录凭证无效");
        }
        String userId = claimsJws.getBody().getSubject();
        SysUser user = sysUserService.getById(userId);
        if (user == null || !Boolean.TRUE.equals(user.getStatus())) {
            throw new BusinessException(ResultCodeEnum.FORBIDDEN, "当前登录用户无效");
        }
        request.setAttribute(CURRENT_ADMIN_USER_ATTR, user);
        return true;
    }
}
