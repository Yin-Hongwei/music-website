package com.yin.music.controller;

import jakarta.servlet.http.HttpSession;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.yin.music.model.R;
import com.yin.music.model.request.AiReviewRequest;
import com.yin.music.service.AiMusicService;
import com.yin.music.support.SessionUser;

import lombok.RequiredArgsConstructor;

/**
 * 管理端：AI 音乐广场发布审核。
 */
@RequiredArgsConstructor
@RestController
public class AdminAiMusicController {

    private final AiMusicService aiMusicService;

    @GetMapping("/admin/ai-music/reviews")
    public R<?> reviews(@RequestParam(required = false) String status, HttpSession session) {
        SessionUser.requireAdmin(session);
        return R.success("查询成功", aiMusicService.listReviews(status));
    }

    @PostMapping("/admin/ai-music/{id}/review")
    public R<?> review(@PathVariable Integer id, @RequestBody AiReviewRequest request, HttpSession session) {
        SessionUser.requireAdmin(session);
        boolean approved = Boolean.TRUE.equals(request.getApproved());
        if (!aiMusicService.review(id, approved, request.getNote())) {
            return R.error("记录不存在或已审核");
        }
        return R.success(approved ? "已通过审核" : "已驳回", true);
    }

    @PostMapping("/admin/ai-music/{id}/offline")
    public R<?> offline(@PathVariable Integer id, HttpSession session) {
        SessionUser.requireAdmin(session);
        if (!aiMusicService.takeOffline(id)) {
            return R.error("记录不存在或未上架");
        }
        return R.success("已下架", true);
    }
}
