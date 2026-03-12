package com.cl.entity.view;

import com.cl.entity.NotificationLogEntity;
import com.baomidou.mybatisplus.annotations.TableName;
import java.util.Date;
import org.springframework.format.annotation.DateTimeFormat;
import com.fasterxml.jackson.annotation.JsonFormat;
import java.io.Serializable;

/**
 * 通知发送日志
 * 后端返回视图实体辅助类
 * （通常后端关联的表或者自定义的字段需要返回使用）
 */
@TableName("notification_log")
public class NotificationLogView extends NotificationLogEntity implements Serializable {
	private static final long serialVersionUID = 1L;

	public NotificationLogView(){

	}

}
