package com.theo.cn.petdictionary.model.enums;

import lombok.Getter;

@Getter
public enum UserRoleEnum {
    ADMIN("ADMIN", "管理员"),
    USER("USER", "用户");

    private final String value;
    private final String text;

    UserRoleEnum(String value, String text) {
        this.value = value;
        this.text = text;
    }

    public static UserRoleEnum getEnumTypeByValue(String value){
        if(value == null) {
            return null;
        }
        for(UserRoleEnum roleEnum : UserRoleEnum.values()){
            if(roleEnum.getValue().equals(value)){
                return roleEnum;
            }
        }
        return null;
    }
}
