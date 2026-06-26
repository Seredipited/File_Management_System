package com.filesystem.share.service;

import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.RandomUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.filesystem.common.exception.BusinessException;
import com.filesystem.common.result.ResultCode;
import com.filesystem.share.dto.ShareVO;
import com.filesystem.share.entity.ShareInfo;
import com.filesystem.share.mapper.ShareInfoMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ShareService {

    private final ShareInfoMapper shareInfoMapper;

    /**
     * 创建分享链接
     */
    public ShareVO createShare(Long fileId, Long userId, String fileName, Long fileSize, Integer expireDays) {
        String shareCode = RandomUtil.randomString(8);
        String extractCode = RandomUtil.randomString(4);
        LocalDateTime expireTime = LocalDateTime.now().plusDays(expireDays != null ? expireDays : 7);

        ShareInfo share = new ShareInfo();
        share.setShareCode(shareCode);
        share.setShareUrl("/share/s/" + shareCode);
        share.setFileId(fileId);
        share.setUserId(userId);
        share.setExtractCode(extractCode);
        share.setExpireTime(expireTime);
        share.setViewCount(0);
        share.setDownloadCount(0);
        share.setStatus(1);

        shareInfoMapper.insert(share);

        ShareVO vo = ShareVO.fromEntity(share);
        vo.setFileName(fileName);
        vo.setFileSize(fileSize);
        return vo;
    }

    /**
     * 获取我的分享列表
     */
    public List<ShareVO> listMyShares(Long userId) {
        List<ShareInfo> shares = shareInfoMapper.selectList(new LambdaQueryWrapper<ShareInfo>()
                .eq(ShareInfo::getUserId, userId)
                .eq(ShareInfo::getStatus, 1)
                .orderByDesc(ShareInfo::getCreateTime));

        return shares.stream().map(ShareVO::fromEntity).collect(Collectors.toList());
    }

    /**
     * 取消分享
     */
    public void cancelShare(Long shareId, Long userId) {
        ShareInfo share = shareInfoMapper.selectById(shareId);
        if (share == null || !share.getUserId().equals(userId)) {
            throw new BusinessException(ResultCode.SHARE_NOT_FOUND);
        }
        share.setStatus(0);
        shareInfoMapper.updateById(share);
    }

    /**
     * 通过分享码获取分享信息
     */
    public ShareVO getShareByCode(String shareCode) {
        ShareInfo share = shareInfoMapper.selectOne(new LambdaQueryWrapper<ShareInfo>()
                .eq(ShareInfo::getShareCode, shareCode)
                .eq(ShareInfo::getStatus, 1));

        if (share == null) {
            throw new BusinessException(ResultCode.SHARE_NOT_FOUND);
        }
        if (share.getExpireTime() != null && share.getExpireTime().isBefore(LocalDateTime.now())) {
            throw new BusinessException(ResultCode.SHARE_EXPIRED);
        }

        // 增加浏览次数
        share.setViewCount(share.getViewCount() + 1);
        shareInfoMapper.updateById(share);

        return ShareVO.fromEntity(share);
    }

    /**
     * 验证提取码
     */
    public ShareVO verifyExtractCode(String shareCode, String extractCode) {
        ShareInfo share = shareInfoMapper.selectOne(new LambdaQueryWrapper<ShareInfo>()
                .eq(ShareInfo::getShareCode, shareCode)
                .eq(ShareInfo::getStatus, 1));

        if (share == null) {
            throw new BusinessException(ResultCode.SHARE_NOT_FOUND);
        }
        if (share.getExpireTime() != null && share.getExpireTime().isBefore(LocalDateTime.now())) {
            throw new BusinessException(ResultCode.SHARE_EXPIRED);
        }
        if (!share.getExtractCode().equals(extractCode)) {
            throw new BusinessException("提取码错误");
        }

        // 增加下载次数
        share.setDownloadCount(share.getDownloadCount() + 1);
        shareInfoMapper.updateById(share);

        return ShareVO.fromEntity(share);
    }
}
