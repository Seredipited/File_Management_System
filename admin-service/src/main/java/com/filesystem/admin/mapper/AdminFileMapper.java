package com.filesystem.admin.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.filesystem.admin.entity.FileInfo;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface AdminFileMapper extends BaseMapper<FileInfo> {
}
