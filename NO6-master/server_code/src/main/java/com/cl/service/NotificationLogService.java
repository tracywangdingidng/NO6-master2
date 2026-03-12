package com.cl.service;

import com.baomidou.mybatisplus.mapper.Wrapper;
import com.baomidou.mybatisplus.service.IService;
import com.cl.utils.PageUtils;
import com.cl.entity.NotificationLogEntity;
import java.util.List;
import java.util.Map;
import org.apache.ibatis.annotations.Param;
import com.cl.entity.view.NotificationLogView;


/**
 * 通知发送日志
 *
 * @author
 * @email
 * @date 2025-03-27 15:44:15
 */
public interface NotificationLogService extends IService<NotificationLogEntity> {

    PageUtils queryPage(Map<String, Object> params);

   	List<NotificationLogView> selectListView(Wrapper<NotificationLogEntity> wrapper);
   	
   	NotificationLogView selectView(@Param("ew") Wrapper<NotificationLogEntity> wrapper);
   	
   	PageUtils queryPage(Map<String, Object> params,Wrapper<NotificationLogEntity> wrapper);

}
