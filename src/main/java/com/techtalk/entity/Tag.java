package com.techtalk.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("t_tag")
public class Tag {

    @TableId(type = IdType.AUTO)
    private Integer id;

    private String name;

    private LocalDateTime createdAt;
}
