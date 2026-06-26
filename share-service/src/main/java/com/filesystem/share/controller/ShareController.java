package com.filesystem.share.controller;

import com.filesystem.common.result.R;
import com.filesystem.share.dto.ShareVO;
import com.filesystem.share.service.ShareService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

@Tag(name = "分享服务", description = "文件分享、取消分享、通过分享码访问")
@RestController
@RequestMapping("/share")
@RequiredArgsConstructor
public class ShareController {

    private final ShareService shareService;

    @Operation(summary = "创建分享链接")
    @PostMapping("/create")
    public R<ShareVO> createShare(
            @RequestParam Long fileId,
            @RequestParam String fileName,
            @RequestParam(required = false) Long fileSize,
            @RequestParam(required = false) Integer expireDays,
            HttpServletRequest request) {
        Long userId = Long.parseLong(request.getHeader("X-User-Id"));
        return R.ok(shareService.createShare(fileId, userId, fileName, fileSize, expireDays));
    }

    @Operation(summary = "我的分享列表")
    @GetMapping("/my-list")
    public R<List<ShareVO>> myShareList(HttpServletRequest request) {
        Long userId = Long.parseLong(request.getHeader("X-User-Id"));
        return R.ok(shareService.listMyShares(userId));
    }

    @Operation(summary = "取消分享")
    @DeleteMapping("/cancel/{shareId}")
    public R<Void> cancelShare(
            @PathVariable Long shareId,
            HttpServletRequest request) {
        Long userId = Long.parseLong(request.getHeader("X-User-Id"));
        shareService.cancelShare(shareId, userId);
        return R.ok();
    }

    @Operation(summary = "通过分享码获取分享信息（公开）")
    @GetMapping("/s/{shareCode}")
    public R<ShareVO> getShareByCode(@PathVariable String shareCode) {
        return R.ok(shareService.getShareByCode(shareCode));
    }

    @Operation(summary = "验证提取码（公开）")
    @PostMapping("/verify")
    public R<ShareVO> verifyExtractCode(
            @RequestParam String shareCode,
            @RequestParam String extractCode) {
        return R.ok(shareService.verifyExtractCode(shareCode, extractCode));
    }
}
