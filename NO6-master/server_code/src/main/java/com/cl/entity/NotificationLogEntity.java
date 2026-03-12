package com.cl.entity;

import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableName;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.lang.reflect.InvocationTargetException;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.apache.commons.beanutils.BeanUtils;
import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.enums.FieldFill;
import com.baomidou.mybatisplus.enums.IdType;


/**
 * 通知发送日志
 * 数据库通用操作实体类（普通增删改查）
 * @author
 * @email
 * @date 2025-03-27 15:44:15
 */
@TableName("notification_log")
public class NotificationLogEntity<T> implements Serializable {
	private static final long serialVersionUID = 1L;


	public NotificationLogEntity() {

	}

	public NotificationLogEntity(T t) {
		try {
			BeanUtils.copyProperties(this, t);
		} catch (IllegalAccessException | InvocationTargetException e) {
			e.printStackTrace();
		}
	}

	/**
	 * 主键id
	 */
	@TableId(type = IdType.AUTO)
	private Long id;

	/**
	 * 关联的通知ID
	 */
	private Long notificationId;

	/**
	 * 通知类型
	 */
	private Integer notifyType;

	/**
	 * 操作类型：发送/重试/接收确认
	 */
	private String operation;

	/**
	 * 操作结果状态：0-失败，1-成功
	 */
	private Integer status;

	/**
	 * 操作信息/错误信息
	 */
	private String message;

	@JsonFormat(locale="zh", timezone="GMT+8", pattern="yyyy-MM-dd HH:mm:ss")
	@DateTimeFormat
	private Date addtime;

	public Date getAddtime() {
		return addtime;
	}
	public void setAddtime(Date addtime) {
		this.addtime = addtime;
	}
	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}
	/**
	 * 设置：关联的通知ID
	 */
	public void setNotificationId(Long notificationId) {
		this.notificationId = notificationId;
	}
	/**
	 * 获取：关联的通知ID
	 */
	public Long getNotificationId() {
		return notificationId;
	}
	/**
	 * 设置：通知类型
	 */
	public void setNotifyType(Integer notifyType) {
		this.notifyType = notifyType;
	}
	/**
	 * 获取：通知类型
	 */
	public Integer getNotifyType() {
		return notifyType;
	}
	/**
	 * 设置：操作类型
	 */
	public void setOperation(String operation) {
		this.operation = operation;
	}
	/**
	 * 获取：操作类型
	 */
	public String getOperation() {
		return operation;
	}
	/**
	 * 设置：操作结果状态
	 */
	public void setStatus(Integer status) {
		this.status = status;
	}
	/**
	 * 获取：操作结果状态
	 */
	public Integer getStatus() {
		return status;
	}
	/**
	 * 设置：操作信息
	 */
	public void setMessage(String message) {
		this.message = message;
	}
	/**
	 * 获取：操作信息
	 */
	public String getMessage() {
		return message;
	}

}
