package com.theo.cn.petdictionary.aop;

import com.theo.cn.petdictionary.annotation.AuthCheck;
import com.theo.cn.petdictionary.common.BusinessException;
import com.theo.cn.petdictionary.common.ErrorCode;
import com.theo.cn.petdictionary.common.constant.UserConstant;
import com.theo.cn.petdictionary.model.entity.User;
import com.theo.cn.petdictionary.model.enums.UserRoleEnum;
import jakarta.servlet.http.HttpServletRequest;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Aspect
@Component
public class AuthInterceptor {
    @Before("@annotation(authCheck)")
    public void doInterceptor(AuthCheck authCheck) throws Throwable {
        String mustRole = authCheck.mustRole();
        RequestAttributes requestAttributes = RequestContextHolder.currentRequestAttributes();
        HttpServletRequest request = ((ServletRequestAttributes) requestAttributes).getRequest();

        //当前登录用户
        User loginUser = (User) request.getSession().getAttribute(UserConstant.USER);
        UserRoleEnum mustRoleEnum = UserRoleEnum.getEnumTypeByValue(mustRole);

        //不需要权限，放行
        if (mustRoleEnum == null) {
            return;
        }

        //以下为：必须有权限才能通过
        //获取当前用户具有的权限
        String userRole = loginUser.getRole();
        UserRoleEnum userRoleEnum = UserRoleEnum.getEnumTypeByValue(userRole);
        //没有权限：拒绝
        if(userRoleEnum==null){
            throw new BusinessException(ErrorCode.NO_AUTH_ERROR);
        }
        //要求必须有管理员权限，但用户没有管理员权限：拒绝
        if(UserRoleEnum.ADMIN.equals(mustRoleEnum) && !UserRoleEnum.ADMIN.equals(userRoleEnum)){
            throw new BusinessException(ErrorCode.NO_AUTH_ERROR);
        }
        //通过权限校验，放行
        return;
    }
}
