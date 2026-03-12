package com.cl.service;

import com.cl.entity.JiuzhentongzhiEntity;
import com.cl.entity.NotificationLogEntity;
import com.cl.entity.YishengyuyueEntity;
import com.baomidou.mybatisplus.mapper.EntityWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

/**
 * 通知服务类
 * 负责处理就诊通知的生成、发送、重试等逻辑
 */
@Service
public class NotificationService {

    @Autowired
    private JiuzhentongzhiService jiuzhentongzhiService;

    @Autowired
    private NotificationLogService notificationLogService;

    // 通知类型常量
    public static final int NOTIFY_TYPE_BOOKING_SUCCESS = 1;  // 预约成功通知
    public static final int NOTIFY_TYPE_ONE_DAY_BEFORE = 2;   // 就诊前一天提醒
    public static final int NOTIFY_TYPE_ONE_HOUR_BEFORE = 3;  // 就诊前一小时提醒

    // 发送状态常量
    public static final int SEND_STATUS_PENDING = 0;      // 待发送
    public static final int SEND_STATUS_SENDING = 1;      // 发送中
    public static final int SEND_STATUS_SUCCESS = 2;      // 发送成功
    public static final int SEND_STATUS_FAILED = 3;       // 发送失败

    // 接收状态常量
    public static final int RECEIVE_STATUS_UNRECEIVED = 0;  // 未接收
    public static final int RECEIVE_STATUS_RECEIVED = 1;    // 已接收
    public static final int RECEIVE_STATUS_READ = 2;        // 已读

    // 最大重试次数
    private static final int MAX_RETRY_COUNT = 3;

    /**
     * 预约审核通过后，立即生成所有后续通知
     * @param yuyue 预约信息
     */
    @Transactional
    public void createAllNotifications(YishengyuyueEntity yuyue) {
        if (yuyue == null || yuyue.getYuyueshijian() == null) {
            return;
        }

        Date yuyueTime = yuyue.getYuyueshijian();
        Date now = new Date();

        // 1. 创建预约成功通知（立即发送）
        createNotification(yuyue, NOTIFY_TYPE_BOOKING_SUCCESS, now,
                "预约成功通知", "您的预约已成功确认，就诊时间为：" + formatDateTime(yuyueTime));

        // 2. 创建就诊前一天提醒
        Calendar oneDayBefore = Calendar.getInstance();
        oneDayBefore.setTime(yuyueTime);
        oneDayBefore.add(Calendar.DAY_OF_YEAR, -1);
        oneDayBefore.set(Calendar.HOUR_OF_DAY, 9);
        oneDayBefore.set(Calendar.MINUTE, 0);
        oneDayBefore.set(Calendar.SECOND, 0);

        // 如果提醒时间已过，则不创建
        if (oneDayBefore.getTime().after(now)) {
            createNotification(yuyue, NOTIFY_TYPE_ONE_DAY_BEFORE, oneDayBefore.getTime(),
                    "就诊前一天提醒", "提醒您明天有预约就诊，就诊时间为：" + formatDateTime(yuyueTime));
        }

        // 3. 创建就诊前一小时提醒
        Calendar oneHourBefore = Calendar.getInstance();
        oneHourBefore.setTime(yuyueTime);
        oneHourBefore.add(Calendar.HOUR_OF_DAY, -1);

        // 如果提醒时间已过，则不创建
        if (oneHourBefore.getTime().after(now)) {
            createNotification(yuyue, NOTIFY_TYPE_ONE_HOUR_BEFORE, oneHourBefore.getTime(),
                    "就诊前一小时提醒", "提醒您一小时后有预约就诊，请做好准备，就诊时间为：" + formatDateTime(yuyueTime));
        }
    }

    /**
     * 创建单个通知
     */
    private void createNotification(YishengyuyueEntity yuyue, int notifyType, Date tongzhiTime,
                                    String title, String content) {
        JiuzhentongzhiEntity notification = new JiuzhentongzhiEntity();
        notification.setTongzhibianhao(generateNotifyNo());
        notification.setYishengzhanghao(yuyue.getYishengzhanghao());
        notification.setDianhua(yuyue.getDianhua());
        notification.setJiuzhenshijian(yuyue.getYuyueshijian());
        notification.setTongzhishijian(tongzhiTime);
        notification.setZhanghao(yuyue.getZhanghao());
        notification.setShouji(yuyue.getShouji());
        notification.setTongzhibeizhu(title + "：" + content);
        notification.setNotifyType(notifyType);
        notification.setSendStatus(SEND_STATUS_PENDING);
        notification.setReceiveStatus(RECEIVE_STATUS_UNRECEIVED);
        notification.setRetryCount(0);
        notification.setMaxRetryCount(MAX_RETRY_COUNT);
        notification.setAddtime(new Date());

        jiuzhentongzhiService.insert(notification);
    }

    /**
     * 发送通知（实际发送逻辑）
     * @param notification 通知实体
     * @return 是否发送成功
     */
    public boolean sendNotification(JiuzhentongzhiEntity notification) {
        if (notification == null) {
            return false;
        }

        try {
            // 更新为发送中状态
            notification.setSendStatus(SEND_STATUS_SENDING);
            jiuzhentongzhiService.updateById(notification);

            // 模拟发送通知（这里可以集成短信、推送等实际发送渠道）
            boolean sendSuccess = doSend(notification);

            if (sendSuccess) {
                // 发送成功
                notification.setSendStatus(SEND_STATUS_SUCCESS);
                notification.setSendTime(new Date());
                notification.setFailReason(null);
                jiuzhentongzhiService.updateById(notification);

                // 记录日志
                saveLog(notification.getId(), notification.getNotifyType(), "发送", 1, "发送成功");
            } else {
                // 发送失败
                handleSendFailure(notification, "发送渠道返回失败");
            }

            return sendSuccess;
        } catch (Exception e) {
            handleSendFailure(notification, e.getMessage());
            return false;
        }
    }

    /**
     * 实际发送逻辑（模拟）
     * 实际项目中这里应该调用短信网关、推送服务等
     */
    private boolean doSend(JiuzhentongzhiEntity notification) {
        // TODO: 集成实际的短信/推送服务
        // 这里模拟发送成功
        // 例如：调用阿里云短信服务、极光推送等

        String phone = notification.getShouji();
        String content = notification.getTongzhibeizhu();

        // 模拟发送逻辑
        System.out.println("【发送通知】手机号：" + phone + "，内容：" + content);

        // 返回true表示发送成功，false表示失败
        return true;
    }

    /**
     * 处理发送失败
     */
    private void handleSendFailure(JiuzhentongzhiEntity notification, String errorMsg) {
        notification.setSendStatus(SEND_STATUS_FAILED);
        notification.setFailReason(errorMsg);
        notification.setRetryCount(notification.getRetryCount() + 1);
        jiuzhentongzhiService.updateById(notification);

        // 记录日志
        saveLog(notification.getId(), notification.getNotifyType(), "发送", 0,
                "发送失败：" + errorMsg + "，重试次数：" + notification.getRetryCount());
    }

    /**
     * 重试发送失败的通知
     */
    public void retryFailedNotifications() {
        // 查询发送失败且未达到最大重试次数的通知
        EntityWrapper<JiuzhentongzhiEntity> wrapper = new EntityWrapper<>();
        wrapper.eq("send_status", SEND_STATUS_FAILED);
        wrapper.lt("retry_count", MAX_RETRY_COUNT);

        List<JiuzhentongzhiEntity> failedNotifications = jiuzhentongzhiService.selectList(wrapper);

        for (JiuzhentongzhiEntity notification : failedNotifications) {
            // 检查是否达到重试间隔（5分钟）
            if (notification.getSendTime() != null) {
                long lastSendTime = notification.getSendTime().getTime();
                long now = System.currentTimeMillis();
                if (now - lastSendTime < 5 * 60 * 1000) {
                    continue; // 未达到重试间隔，跳过
                }
            }

            // 记录重试日志
            saveLog(notification.getId(), notification.getNotifyType(), "重试", 1,
                    "第" + (notification.getRetryCount() + 1) + "次重试");

            // 重新发送
            sendNotification(notification);
        }
    }

    /**
     * 处理用户接收确认
     * @param notificationId 通知ID
     * @param receiveType 接收类型（1-已接收，2-已读）
     */
    public void confirmReceive(Long notificationId, int receiveType) {
        JiuzhentongzhiEntity notification = jiuzhentongzhiService.selectById(notificationId);
        if (notification == null) {
            return;
        }

        notification.setReceiveStatus(receiveType);
        notification.setReceiveTime(new Date());
        jiuzhentongzhiService.updateById(notification);

        String operation = receiveType == RECEIVE_STATUS_RECEIVED ? "接收确认" : "已读确认";
        saveLog(notificationId, notification.getNotifyType(), operation, 1, "用户" + operation);
    }

    /**
     * 手动重试发送通知（管理员使用）
     * @param notificationId 通知ID
     * @return 是否发送成功
     */
    public boolean manualRetry(Long notificationId) {
        JiuzhentongzhiEntity notification = jiuzhentongzhiService.selectById(notificationId);
        if (notification == null) {
            return false;
        }

        // 重置重试次数
        notification.setRetryCount(0);
        notification.setSendStatus(SEND_STATUS_PENDING);
        jiuzhentongzhiService.updateById(notification);

        // 记录手动重试日志
        saveLog(notificationId, notification.getNotifyType(), "手动重试", 1, "管理员手动触发重试");

        return sendNotification(notification);
    }

    /**
     * 保存日志
     */
    private void saveLog(Long notificationId, Integer notifyType, String operation,
                         Integer status, String message) {
        try {
            NotificationLogEntity log = new NotificationLogEntity();
            log.setNotificationId(notificationId);
            log.setNotifyType(notifyType);
            log.setOperation(operation);
            log.setStatus(status);
            log.setMessage(message);
            log.setAddtime(new Date());
            notificationLogService.insert(log);
        } catch (Exception e) {
            // 日志保存失败不影响主流程
            System.err.println("保存通知日志失败：" + e.getMessage());
        }
    }

    /**
     * 生成通知编号
     */
    private String generateNotifyNo() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmmss");
        return "TZ" + sdf.format(new Date()) + System.currentTimeMillis() % 1000;
    }

    /**
     * 格式化日期时间
     */
    private String formatDateTime(Date date) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
        return sdf.format(date);
    }
}
