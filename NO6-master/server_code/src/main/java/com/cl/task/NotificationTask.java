package com.cl.task;

import com.cl.entity.JiuzhentongzhiEntity;
import com.cl.service.JiuzhentongzhiService;
import com.cl.service.NotificationService;
import com.baomidou.mybatisplus.mapper.EntityWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.List;

/**
 * 通知定时任务
 * 负责定时发送通知和重试失败的通知
 */
@Component
public class NotificationTask {

    @Autowired
    private JiuzhentongzhiService jiuzhentongzhiService;

    @Autowired
    private NotificationService notificationService;

    /**
     * 定时发送待发送的通知
     * 每分钟执行一次
     */
    @Scheduled(cron = "0 * * * * ?")
    public void sendPendingNotifications() {
        // 查询待发送且通知时间已到的通知
        EntityWrapper<JiuzhentongzhiEntity> wrapper = new EntityWrapper<>();
        wrapper.eq("send_status", NotificationService.SEND_STATUS_PENDING);
        wrapper.le("tongzhishijian", new Date()); // 通知时间小于等于当前时间

        List<JiuzhentongzhiEntity> pendingNotifications = jiuzhentongzhiService.selectList(wrapper);

        for (JiuzhentongzhiEntity notification : pendingNotifications) {
            notificationService.sendNotification(notification);
        }
    }

    /**
     * 定时重试发送失败的通知
     * 每5分钟执行一次
     */
    @Scheduled(cron = "0 */5 * * * ?")
    public void retryFailedNotifications() {
        notificationService.retryFailedNotifications();
    }

    /**
     * 清理过期的待发送通知
     * 每天凌晨2点执行
     * 清理就诊时间已过但仍未发送的通知
     */
    @Scheduled(cron = "0 0 2 * * ?")
    public void cleanExpiredNotifications() {
        EntityWrapper<JiuzhentongzhiEntity> wrapper = new EntityWrapper<>();
        wrapper.eq("send_status", NotificationService.SEND_STATUS_PENDING);
        wrapper.lt("jiuzhenshijian", new Date()); // 就诊时间已过

        List<JiuzhentongzhiEntity> expiredNotifications = jiuzhentongzhiService.selectList(wrapper);

        for (JiuzhentongzhiEntity notification : expiredNotifications) {
            // 将过期通知标记为失败
            notification.setSendStatus(NotificationService.SEND_STATUS_FAILED);
            notification.setFailReason("就诊时间已过，通知未发送");
            jiuzhentongzhiService.updateById(notification);
        }
    }
}
