package com.zhimian.notification.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zhimian.common.BizException;
import com.zhimian.common.ErrorCode;
import com.zhimian.common.PageVO;
import com.zhimian.notification.entity.SysNotification;
import com.zhimian.notification.mapper.SysNotificationMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class NotificationService {

    private final SysNotificationMapper notificationMapper;
    private final JdbcTemplate jdbcTemplate;

    public NotificationService(SysNotificationMapper notificationMapper, JdbcTemplate jdbcTemplate) {
        this.notificationMapper = notificationMapper;
        this.jdbcTemplate = jdbcTemplate;
    }

    public PageVO<SysNotification> list(Long userId, int pageNo, int size, boolean unreadOnly) {
        LambdaQueryWrapper<SysNotification> qw = new LambdaQueryWrapper<SysNotification>()
                .eq(SysNotification::getUserId, userId)
                .orderByDesc(SysNotification::getCreatedAt);
        if (unreadOnly) {
            qw.eq(SysNotification::getIsRead, false);
        }
        Page<SysNotification> page = notificationMapper.selectPage(new Page<>(pageNo, size), qw);
        return PageVO.of(page.getRecords(), page.getTotal(), pageNo, size);
    }

    public Map<String, Long> unreadCounts(Long userId) {
        Long notifications = notificationMapper.selectCount(new LambdaQueryWrapper<SysNotification>()
                .eq(SysNotification::getUserId, userId)
                .eq(SysNotification::getIsRead, false));
        Long invitations = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM invitation WHERE seeker_id = ? AND status = 'PENDING' AND expires_at > NOW()",
                Long.class, userId);
        Map<String, Long> m = new LinkedHashMap<>();
        m.put("notification", notifications == null ? 0L : notifications);
        m.put("invitation", invitations == null ? 0L : invitations);
        return m;
    }

    public void markRead(Long userId, Long id) {
        SysNotification n = notificationMapper.selectById(id);
        if (n == null || !n.getUserId().equals(userId)) {
            throw new BizException(ErrorCode.NOT_FOUND, "通知不存在");
        }
        notificationMapper.update(null, new LambdaUpdateWrapper<SysNotification>()
                .eq(SysNotification::getId, id)
                .set(SysNotification::getIsRead, true));
    }

    public void readAll(Long userId) {
        notificationMapper.update(null, new LambdaUpdateWrapper<SysNotification>()
                .eq(SysNotification::getUserId, userId)
                .eq(SysNotification::getIsRead, false)
                .set(SysNotification::getIsRead, true));
    }
}