package com.douyin.pkadmin.service;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 运营后台只读查询 + 补偿写入。
 *
 * 补偿写入必须与游戏服务保持一致：
 *  - 积分：point_account 余额与 point_ledger 流水同事务，ref_id 唯一防重；
 *  - 礼物：viewer_gift_record 以 msg_id 唯一防重，同时累加 viewer_profile；
 *  - 局内榜单：礼物补录还要同步 Redis 的 pk:user_tenths / pk:pool_tenths / pk:joined。
 */
@Service
public class AdminService {

    private final JdbcTemplate jdbc;
    private final StringRedisTemplate redis;

    public AdminService(JdbcTemplate jdbc, StringRedisTemplate redis) {
        this.jdbc = jdbc;
        this.redis = redis;
    }

    // ---------------------------------------------------------------- 查询

    public List<Map<String, Object>> recentMatches(String anchor, int limit) {
        String sql = """
            SELECT match_id, anchor_open_id, room_id, red_score, blue_score,
                   pool_score, winner, status, started_at, ended_at
            FROM match_record
            """ + (anchor == null || anchor.isBlank() ? "" : " WHERE anchor_open_id = ?")
            + " ORDER BY ended_at DESC LIMIT ?";
        List<Map<String, Object>> rows = anchor == null || anchor.isBlank()
            ? jdbc.queryForList(sql, limit)
            : jdbc.queryForList(sql, anchor, limit);
        fillAnchorNicknames(rows);
        return rows;
    }

    public Map<String, Object> matchDetail(String matchId) {
        List<Map<String, Object>> rows = jdbc.queryForList("""
            SELECT match_id, anchor_open_id, room_id, red_score, blue_score,
                   pool_score, winner, status, started_at, ended_at
            FROM match_record WHERE match_id = ?
            """, matchId);
        if (rows.isEmpty()) return null;
        Map<String, Object> out = new LinkedHashMap<>(rows.get(0));
        fillAnchorNicknames(List.of(out));
        out.put("players", jdbc.queryForList("""
            SELECT openid, nickname, team, score, rank_no
            FROM match_player WHERE match_id = ? ORDER BY rank_no ASC, id ASC
            """, matchId));
        return out;
    }

    /** 主播昵称由游戏服务在 start_game 时写入 Redis pk:anchor_nick:<anchor_open_id>。 */
    private void fillAnchorNicknames(List<Map<String, Object>> rows) {
        if (rows == null || rows.isEmpty()) return;
        try {
            Map<String, String> cache = new LinkedHashMap<>();
            for (Map<String, Object> row : rows) {
                Object raw = row.get("anchor_open_id");
                String anchor = raw == null ? "" : raw.toString().trim();
                if (anchor.isEmpty()) {
                    row.put("anchor_nickname", "");
                    continue;
                }
                String nickname = cache.get(anchor);
                if (nickname == null) {
                    String value = redis.opsForValue().get("pk:anchor_nick:" + anchor);
                    nickname = value == null ? "" : value.trim();
                    cache.put(anchor, nickname);
                }
                row.put("anchor_nickname", nickname);
            }
        } catch (Exception e) {
            System.err.println("[admin] 读取主播昵称失败: " + e.getMessage());
        }
    }

    public List<Map<String, Object>> viewers(String keyword, String anchor, int limit) {
        StringBuilder sql = new StringBuilder("""
            SELECT p.user_id, p.nickname, p.avatar_url, p.total_gift_count,
                   p.total_gift_value, p.total_score, p.win_points, p.level,
                   p.level_name, p.default_power, p.last_anchor, p.last_room_id,
                   p.last_seen_at, COALESCE(a.balance, 0) AS balance
            FROM viewer_profile p
            LEFT JOIN point_account a ON a.user_id = p.user_id
            WHERE 1 = 1
            """);
        List<Object> args = new ArrayList<>();
        if (keyword != null && !keyword.isBlank()) {
            sql.append(" AND (p.user_id LIKE ? OR p.nickname LIKE ?) ");
            String like = "%" + keyword.trim() + "%";
            args.add(like);
            args.add(like);
        }
        if (anchor != null && !anchor.isBlank()) {
            sql.append(" AND p.last_anchor = ? ");
            args.add(anchor);
        }
        sql.append(" ORDER BY p.total_score DESC, p.last_seen_at DESC LIMIT ? ");
        args.add(limit);
        return jdbc.queryForList(sql.toString(), args.toArray());
    }

    public Map<String, Object> viewerDetail(String openid) {
        List<Map<String, Object>> rows = jdbc.queryForList("""
            SELECT p.*, COALESCE(a.balance, 0) AS balance
            FROM viewer_profile p
            LEFT JOIN point_account a ON a.user_id = p.user_id
            WHERE p.user_id = ?
            """, openid);
        if (rows.isEmpty()) return null;
        Map<String, Object> out = new LinkedHashMap<>(rows.get(0));
        out.put("gifts", jdbc.queryForList("""
            SELECT msg_id, gift_name, gift_count, gift_value, gift_score,
                   team, anchor, room_id, created_at
            FROM viewer_gift_record WHERE user_id = ? ORDER BY id DESC LIMIT 100
            """, openid));
        out.put("matches", jdbc.queryForList("""
            SELECT m.match_id, m.pool_score, m.winner, m.ended_at,
                   p.team, p.score, p.rank_no
            FROM match_player p JOIN match_record m ON m.match_id = p.match_id
            WHERE p.openid = ? ORDER BY m.ended_at DESC LIMIT 50
            """, openid));
        return out;
    }

    public Map<String, Object> pointAccount(String userId) {
        List<Map<String, Object>> rows = jdbc.queryForList("""
            SELECT user_id, nickname, balance, updated_at
            FROM point_account WHERE user_id = ?
            """, userId);
        return rows.isEmpty() ? Map.of("user_id", userId, "exists", false, "balance", 0L) : rows.get(0);
    }

    public List<Map<String, Object>> pointHistory(String userId, int limit) {
        return jdbc.queryForList("""
            SELECT id, delta, balance_after, source, ref_id, operator, reason, anchor, created_at
            FROM point_ledger WHERE user_id = ? ORDER BY id DESC LIMIT ?
            """, userId, limit);
    }

    public List<Map<String, Object>> operations(int limit) {
        return jdbc.queryForList("SELECT * FROM admin_operation_log ORDER BY id DESC LIMIT ?", limit);
    }

    // ---------------------------------------------------------------- 周/月榜

    /**
     * 周榜 / 月榜百强。
     *
     * 周期规则与游戏服务一致：周榜每周五 19:00 清空，月榜每月 1 日 00:00 清空。
     * 榜单数据由游戏服务累计在 leaderboard_score 表里，按 (period, period_key) 分桶，
     * 清空即删桶，下一周期自然从零开始。
     *
     * 每行同时给出官方积分 points 与送礼积分 gift_score，运营可对照两个口径。
     */
    public Map<String, Object> leaderboard(String period, int limit, String anchor) {
        String key = AdminLeaderboardPeriod.normalizePeriod(period);
        int size = Math.max(1, Math.min(limit, 100));
        java.time.LocalDateTime now = AdminLeaderboardPeriod.now();
        String periodKey = AdminLeaderboardPeriod.periodKey(key, now);

        StringBuilder sql = new StringBuilder("""
            SELECT user_id, nickname, points, gift_score, anchor, updated_at
            FROM leaderboard_score
            WHERE period = ? AND period_key = ?
            """);
        List<Object> args = new ArrayList<>();
        args.add(key);
        args.add(periodKey);
        if (anchor != null && !anchor.isBlank()) {
            sql.append(" AND anchor = ? ");
            args.add(anchor.trim());
        }
        sql.append(" ORDER BY points DESC, gift_score DESC, user_id ASC LIMIT ? ");
        args.add(size);

        List<Map<String, Object>> rows = jdbc.queryForList(sql.toString(), args.toArray());

        List<Map<String, Object>> items = new ArrayList<>(rows.size());
        int rank = 1;
        for (Map<String, Object> row : rows) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("rank", rank++);
            item.put("user_id", row.get("user_id"));
            item.put("nickname", row.get("nickname"));
            item.put("points", row.get("points"));
            item.put("gift_score", row.get("gift_score"));
            item.put("anchor", row.get("anchor"));
            item.put("updated_at", row.get("updated_at"));
            items.add(item);
        }

        Map<String, Object> out = new LinkedHashMap<>();
        out.put("period", key);
        out.put("period_key", periodKey);
        out.put("from", AdminLeaderboardPeriod.currentStart(key, now).toString().replace('T', ' '));
        out.put("to", AdminLeaderboardPeriod.currentEnd(key, now).toString().replace('T', ' '));
        out.put("next_reset_at", AdminLeaderboardPeriod.currentEnd(key, now).toString().replace('T', ' '));
        out.put("limit", size);
        out.put("items", items);
        return out;
    }

    /** 运营手动清空当前周期榜单。 */
    public Map<String, Object> resetLeaderboard(String period, String operator) {
        String key = AdminLeaderboardPeriod.normalizePeriod(period);
        java.time.LocalDateTime now = AdminLeaderboardPeriod.now();
        String periodKey = AdminLeaderboardPeriod.periodKey(key, now);
        int removed = jdbc.update(
            "DELETE FROM leaderboard_score WHERE period = ? AND period_key = ?", key, periodKey);
        audit(operator, "LEADERBOARD_RESET", "", "",
            "period=" + key + ", period_key=" + periodKey + ", removed=" + removed);
        return Map.of("period", key, "period_key", periodKey, "removed", removed);
    }

    // ---------------------------------------------------------------- 补偿写入

    /** 给观众补发积分；requestId 作为幂等键，重复提交只入账一次。 */
    @Transactional
    public Map<String, Object> adjustPoints(
        String userId, long delta, String reason, String requestId,
        String anchor, String operator, String nickname
    ) {
        if (delta == 0) throw new IllegalArgumentException("delta 不能为 0");
        String ref = "admin:" + (requestId == null ? "" : requestId.trim());
        if (ref.isBlank()) throw new IllegalArgumentException("requestId 不能为空");

        Integer exists = jdbc.queryForObject(
            "SELECT COUNT(*) FROM point_ledger WHERE ref_id = ?", Integer.class, ref);
        if (exists != null && exists > 0) {
            return Map.of("applied", false, "duplicate", true, "request_id", requestId);
        }

        jdbc.update("""
            INSERT INTO point_account(user_id, nickname, balance, version, created_at, updated_at)
            VALUES(?, ?, ?, 1, NOW(), NOW())
            ON DUPLICATE KEY UPDATE
                balance = balance + ?,
                version = version + 1,
                nickname = CASE WHEN ? = '' THEN nickname ELSE ? END,
                updated_at = NOW()
            """, userId, safe(nickname), delta, delta, safe(nickname), safe(nickname));

        Long balance = jdbc.queryForObject(
            "SELECT balance FROM point_account WHERE user_id = ?", Long.class, userId);
        try {
            jdbc.update("""
                INSERT INTO point_ledger(
                    user_id, delta, balance_after, source, ref_id, operator, reason, anchor, created_at
                ) VALUES(?, ?, ?, 'admin', ?, ?, ?, ?, NOW())
                """, userId, delta, balance == null ? 0L : balance, ref,
                safe(operator), safe(reason), safe(anchor));
        } catch (DuplicateKeyException e) {
            throw new IllegalArgumentException("同一 requestId 已处理，不能重复补发");
        }

        // 补发的官方积分同样计入周榜/月榜，和游戏服务侧口径一致
        addLeaderboardPoints(userId, nickname, delta, anchor);

        audit(operator, "POINTS_ADJUST", userId, anchor,
            "delta=" + delta + ", reason=" + safe(reason) + ", requestId=" + requestId);
        return Map.of("applied", true, "duplicate", false,
            "balance", balance == null ? 0L : balance, "request_id", requestId);
    }

    /** 官方积分计入当前周榜与月榜的周期桶。 */
    private void addLeaderboardPoints(
        String userId, String nickname, long delta, String anchor
    ) {
        try {
            java.time.LocalDateTime now = AdminLeaderboardPeriod.now();
            String periodKey = AdminLeaderboardPeriod.periodKey(AdminLeaderboardPeriod.PERIOD_WEEK, now);
            String monthKey = AdminLeaderboardPeriod.periodKey(AdminLeaderboardPeriod.PERIOD_MONTH, now);
            upsertLeaderboard(AdminLeaderboardPeriod.PERIOD_WEEK, periodKey, userId, nickname, delta, anchor);
            upsertLeaderboard(AdminLeaderboardPeriod.PERIOD_MONTH, monthKey, userId, nickname, delta, anchor);
        } catch (Exception e) {
            System.err.println("[admin] 榜单积分累计失败 user=" + userId + ": " + e.getMessage());
        }
    }

    private void upsertLeaderboard(
        String period, String periodKey, String userId, String nickname, long delta, String anchor
    ) {
        jdbc.update("""
            INSERT INTO leaderboard_score(
                period, period_key, user_id, nickname, points, gift_score, anchor
            ) VALUES(?, ?, ?, ?, ?, 0, ?)
            ON DUPLICATE KEY UPDATE
                points = points + ?,
                nickname = CASE WHEN ? = '' THEN nickname ELSE ? END,
                anchor = CASE WHEN ? = '' THEN anchor ELSE ? END,
                updated_at = NOW()
            """, period, periodKey, userId, nickname, delta, anchor,
            delta, nickname, nickname, anchor, anchor);
    }

    /**
     * 补录一条丢失的礼物。MySQL 与 Redis 都要成功；Redis 不可用时保留 DB 成功标记，
     * 前台可据此提示“库已补，局内榜未同步”。
     */
    @Transactional
    public Map<String, Object> repairGift(
        String msgId, String openid, String nickname, String anchor, String roomId,
        String giftName, int giftCount, long giftValue, long giftScore,
        String team, String reason, String operator
    ) {
        if (msgId == null || msgId.isBlank()) throw new IllegalArgumentException("msg_id 不能为空");
        if (openid == null || openid.isBlank()) throw new IllegalArgumentException("openid 不能为空");
        if (giftCount <= 0) throw new IllegalArgumentException("gift_count 必须大于 0");

        Integer exists = jdbc.queryForObject(
            "SELECT COUNT(*) FROM viewer_gift_record WHERE msg_id = ?", Integer.class, msgId);
        if (exists != null && exists > 0) {
            return Map.of("applied", false, "duplicate", true, "msg_id", msgId);
        }

        jdbc.update("""
            INSERT INTO viewer_gift_record(
                msg_id, user_id, anchor, room_id, gift_id, gift_name,
                gift_count, gift_value, gift_score, team, created_at
            ) VALUES(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, NOW())
            """, msgId, openid, safe(anchor), safe(roomId), "", safe(giftName),
            giftCount, giftValue, giftScore, safe(team));

        jdbc.update("""
            INSERT INTO viewer_profile(
                user_id, nickname, total_gift_count, total_gift_value, total_score,
                win_points, level, level_name, default_power,
                last_anchor, last_room_id, first_seen_at, last_seen_at
            ) VALUES(?, ?, ?, ?, ?, 0, 0, '无', 1, ?, ?, NOW(), NOW())
            ON DUPLICATE KEY UPDATE
                nickname = COALESCE(NULLIF(?, ''), nickname),
                total_gift_count = total_gift_count + ?,
                total_gift_value = total_gift_value + ?,
                total_score = total_score + ?,
                last_anchor = COALESCE(NULLIF(?, ''), last_anchor),
                last_room_id = COALESCE(NULLIF(?, ''), last_room_id),
                last_seen_at = NOW()
            """, openid, safe(nickname), giftCount, giftValue, giftScore,
            safe(anchor), safe(roomId), safe(nickname), giftCount, giftValue,
            giftScore, safe(anchor), safe(roomId));

        boolean redisOk = syncLiveBoard(anchor, openid, team, giftScore);
        // 补录的送礼积分同样计入周榜/月榜
        addLeaderboardGiftScore(openid, nickname, giftScore, anchor);
        audit(operator, "GIFT_REPAIR", openid, anchor,
            "msg=" + msgId + ", gift=" + safe(giftName) + " x" + giftCount
                + ", score=" + giftScore + ", redis=" + redisOk + ", reason=" + safe(reason));

        return Map.of("applied", true, "duplicate", false, "msg_id", msgId, "redis_synced", redisOk);
    }

    /** 送礼积分计入当前周榜与月榜的周期桶。 */
    private void addLeaderboardGiftScore(
        String userId, String nickname, long giftScore, String anchor
    ) {
        if (giftScore == 0) return;
        try {
            java.time.LocalDateTime now = AdminLeaderboardPeriod.now();
            for (String period : List.of(
                    AdminLeaderboardPeriod.PERIOD_WEEK, AdminLeaderboardPeriod.PERIOD_MONTH)) {
                String periodKey = AdminLeaderboardPeriod.periodKey(period, now);
                jdbc.update("""
                    INSERT INTO leaderboard_score(
                        period, period_key, user_id, nickname, points, gift_score, anchor
                    ) VALUES(?, ?, ?, ?, 0, ?, ?)
                    ON DUPLICATE KEY UPDATE
                        gift_score = gift_score + ?,
                        nickname = CASE WHEN ? = '' THEN nickname ELSE ? END,
                        anchor = CASE WHEN ? = '' THEN anchor ELSE ? END,
                        updated_at = NOW()
                    """, period, periodKey, userId, nickname, giftScore, anchor,
                    giftScore, nickname, nickname, anchor, anchor);
            }
        } catch (Exception e) {
            System.err.println("[admin] 榜单送礼积分累计失败 user=" + userId + ": " + e.getMessage());
        }
    }

    /** 对账：DB 累计送礼分 vs Redis 局内贡献分（都是“分”，不是十分之一分）。 */
    public Map<String, Object> reconcile(String anchor, String openid) {
        String sql = "SELECT COALESCE(SUM(gift_score), 0) FROM viewer_gift_record WHERE user_id = ?";
        Object dbScore;
        if (anchor == null || anchor.isBlank()) {
            dbScore = jdbc.queryForObject(sql, Object.class, openid);
        } else {
            dbScore = jdbc.queryForObject(sql + " AND anchor = ?", Object.class, openid, anchor);
        }
        double db = dbScore == null ? 0 : ((Number) dbScore).doubleValue();

        double redisScore = 0;
        Double pool = null;
        try {
            String key = "pk:user_tenths:" + anchor;
            Double tenths = redis.opsForZSet().score(key, openid);
            if (tenths != null) redisScore = tenths / 10.0;
            String poolRaw = redis.opsForValue().get("pk:pool_tenths:" + anchor);
            if (poolRaw != null) pool = Double.parseDouble(poolRaw) / 10.0;
        } catch (Exception ignored) {
            // Redis 不可用不影响 DB 对账结果
        }

        Map<String, Object> out = new LinkedHashMap<>();
        out.put("openid", openid);
        out.put("anchor", safe(anchor));
        out.put("db_score", db);
        out.put("redis_score", redisScore);
        out.put("diff", Math.round((redisScore - db) * 10) / 10.0);
        out.put("pool", pool);
        return out;
    }

    private boolean syncLiveBoard(String anchor, String openid, String team, long giftScore) {
        if (anchor == null || anchor.isBlank()) return false;
        try {
            long tenths = Math.round(giftScore * 10.0);
            redis.opsForZSet().incrementScore("pk:user_tenths:" + anchor, openid, tenths);
            redis.opsForValue().increment("pk:pool_tenths:" + anchor, tenths);
            if (team != null && !team.isBlank()) {
                redis.opsForHash().putIfAbsent("pk:joined:" + anchor, openid, team);
            }
            return true;
        } catch (Exception e) {
            System.err.println("[admin] Redis 局内榜同步失败: " + e.getMessage());
            return false;
        }
    }

    private void audit(String operator, String action, String targetUser, String anchor, String detail) {
        try {
            jdbc.update("""
                INSERT INTO admin_operation_log(operator, action, target_user, anchor, detail, created_at)
                VALUES(?, ?, ?, ?, ?, NOW())
                """, safe(operator), action, safe(targetUser), safe(anchor), safe(detail));
        } catch (Exception e) {
            System.err.println("[admin] 审计日志写入失败: " + e.getMessage());
        }
    }

    private static String safe(String value) {
        return value == null ? "" : value;
    }
}
