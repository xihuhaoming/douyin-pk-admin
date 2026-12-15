package com.douyin.pkadmin.web;

import com.douyin.pkadmin.common.api.ApiResponse;
import com.douyin.pkadmin.service.AdminService;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.LinkedHashMap;
import java.util.Map;

/** 后台统一入口：登录、查询、积分补发、礼物补录、对账、操作日志。 */
@RestController
@RequestMapping("/api")
public class AdminController {

    private final AdminService service;

    @Value("${admin.token:}")
    private String adminToken;

    public AdminController(AdminService service) {
        this.service = service;
    }

    @PostConstruct
    public void logTokenState() {
        System.out.println("[admin] 后台接口鉴权 " +
            (adminToken == null || adminToken.isBlank() ? "未配置 token（所有请求将被拒绝）" : "已启用"));
    }

    // ---------------------------------------------------------------- 登录

    @PostMapping("/auth/login")
    public ApiResponse<Map<String, Object>> login(@RequestBody(required = false) Map<String, Object> body) {
        String token = body == null ? "" : String.valueOf(body.getOrDefault("token", ""));
        if (!authorized(token)) return ApiResponse.fail(401, "token 无效");
        return ApiResponse.ok(Map.of("token", token, "displayName", "运营管理员"));
    }

    // ---------------------------------------------------------------- 查询

    @GetMapping("/matches")
    public ApiResponse<Object> matches(
        @RequestParam(defaultValue = "") String anchor,
        @RequestParam(defaultValue = "50") int limit
    ) {
        return ApiResponse.ok(service.recentMatches(anchor, clamp(limit, 1, 200)));
    }

    @GetMapping("/matches/{matchId}")
    public ApiResponse<Object> match(@PathVariable String matchId) {
        Map<String, Object> detail = service.matchDetail(matchId);
        return detail == null ? ApiResponse.fail(404, "战绩不存在") : ApiResponse.ok(detail);
    }

    @GetMapping("/viewers")
    public ApiResponse<Object> viewers(
        @RequestParam(defaultValue = "") String keyword,
        @RequestParam(defaultValue = "") String anchor,
        @RequestParam(defaultValue = "50") int limit
    ) {
        return ApiResponse.ok(service.viewers(keyword, anchor, clamp(limit, 1, 200)));
    }

    @GetMapping("/viewers/{openid}")
    public ApiResponse<Object> viewer(@PathVariable String openid) {
        Map<String, Object> detail = service.viewerDetail(openid);
        return detail == null ? ApiResponse.fail(404, "观众不存在") : ApiResponse.ok(detail);
    }

    @GetMapping("/points/{userId}")
    public ApiResponse<Object> points(@PathVariable String userId) {
        return ApiResponse.ok(service.pointAccount(userId));
    }

    @GetMapping("/points/{userId}/history")
    public ApiResponse<Object> pointHistory(
        @PathVariable String userId,
        @RequestParam(defaultValue = "50") int limit
    ) {
        return ApiResponse.ok(service.pointHistory(userId, clamp(limit, 1, 200)));
    }

    @GetMapping("/admin/reconcile")
    public ApiResponse<Object> reconcile(
        @RequestParam(defaultValue = "") String anchor,
        @RequestParam String openid
    ) {
        return ApiResponse.ok(service.reconcile(anchor, openid));
    }

    @GetMapping("/admin/operations")
    public ApiResponse<Object> operations(@RequestParam(defaultValue = "50") int limit) {
        return ApiResponse.ok(service.operations(clamp(limit, 1, 200)));
    }

    // ---------------------------------------------------------------- 周/月榜

    /**
     * 周榜 / 月榜百强。周榜每周五 19:00 清空，月榜每月 1 日 00:00 清空。
     * 每行同时给出官方积分 points 与送礼积分 gift_score。
     */
    @GetMapping("/leaderboard")
    public ApiResponse<Object> leaderboard(
        @RequestParam(defaultValue = "week") String period,
        @RequestParam(defaultValue = "100") int limit,
        @RequestParam(defaultValue = "") String anchor
    ) {
        try {
            return ApiResponse.ok(service.leaderboard(period, clamp(limit, 1, 100), anchor));
        } catch (Exception e) {
            return ApiResponse.fail(500, "榜单读取失败: " + e.getMessage());
        }
    }

    @PostMapping("/leaderboard/reset")
    public ApiResponse<Object> resetLeaderboard(
        @RequestParam(defaultValue = "week") String period,
        @RequestParam(defaultValue = "") String operator
    ) {
        try {
            return ApiResponse.ok(service.resetLeaderboard(period, operator));
        } catch (Exception e) {
            return ApiResponse.fail(500, "榜单清空失败: " + e.getMessage());
        }
    }

    // ---------------------------------------------------------------- 补偿写入

    @PostMapping("/admin/points/adjust")
    public ApiResponse<Object> adjust(@RequestBody(required = false) Map<String, Object> body) {
        try {
            if (body == null) throw new IllegalArgumentException("请求体不能为空");
            Map<String, Object> data = service.adjustPoints(
                str(body.get("user_id")),
                lng(body.get("delta")),
                str(body.get("reason")),
                str(body.get("request_id")),
                str(body.get("anchor")),
                str(body.get("operator")),
                str(body.get("nickname"))
            );
            return ApiResponse.ok(data);
        } catch (IllegalArgumentException e) {
            return ApiResponse.fail(400, e.getMessage());
        }
    }

    @PostMapping("/admin/gifts/repair")
    public ApiResponse<Object> repair(@RequestBody(required = false) Map<String, Object> body) {
        try {
            if (body == null) throw new IllegalArgumentException("请求体不能为空");
            Map<String, Object> data = service.repairGift(
                str(body.get("msg_id")),
                str(body.get("openid")),
                str(body.get("nickname")),
                str(body.get("anchor")),
                str(body.get("room_id")),
                str(body.get("gift_name")),
                (int) lng(body.get("gift_count")),
                lng(body.get("gift_value")),
                lng(body.get("gift_score")),
                str(body.get("team")),
                str(body.get("reason")),
                str(body.get("operator"))
            );
            return ApiResponse.ok(data);
        } catch (IllegalArgumentException e) {
            return ApiResponse.fail(400, e.getMessage());
        }
    }

    // ---------------------------------------------------------------- helpers

    private boolean authorized(String token) {
        if (adminToken == null || adminToken.isBlank() || token.isBlank()) return false;
        return MessageDigest.isEqual(
            adminToken.getBytes(StandardCharsets.UTF_8),
            token.getBytes(StandardCharsets.UTF_8));
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    private static String str(Object value) {
        return value == null ? "" : String.valueOf(value).trim();
    }

    private static long lng(Object value) {
        if (value instanceof Number n) return n.longValue();
        if (value == null) return 0L;
        try {
            return Long.parseLong(String.valueOf(value).trim());
        } catch (NumberFormatException e) {
            return 0L;
        }
    }
}
