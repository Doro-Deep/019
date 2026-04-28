package com.university.competition.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 枚举选项VO
 * 统一封装枚举类型的选项，用于前端下拉框、单选框等
 *
 * 设计说明：
 * - 使用泛型支持任意类型的代码值
 * - code和name是必填字段，其他字段可选
 * - 支持排序（sort字段）
 * - 支持扩展信息（extra字段）
 *
 * @author competition-system
 * @version 1.0.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(description = "枚举选项")
public class EnumOptionVO<T> implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "选项代码", required = true, example = "ADMIN")
    private T code;

    @ApiModelProperty(value = "选项名称", required = true, example = "管理员")
    private String name;

    @ApiModelProperty(value = "选项描述", example = "系统管理员，拥有所有权限")
    private String description;

    @ApiModelProperty(value = "排序值", example = "1")
    private Integer sort;

    @ApiModelProperty(value = "是否禁用", example = "false")
    private Boolean disabled;

    @ApiModelProperty(value = "扩展信息（JSON格式存储额外数据）")
    private Object extra;

    /**
     * 简化的构造方法
     * @param code 代码
     * @param name 名称
     */
    public EnumOptionVO(T code, String name) {
        this.code = code;
        this.name = name;
    }

    /**
     * 带描述的构造方法
     * @param code 代码
     * @param name 名称
     * @param description 描述
     */
    public EnumOptionVO(T code, String name, String description) {
        this.code = code;
        this.name = name;
        this.description = description;
    }
}
