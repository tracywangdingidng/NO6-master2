package com.cl.service.impl;

import org.springframework.stereotype.Service;
import java.util.Map;
import java.util.List;

import com.baomidou.mybatisplus.mapper.Wrapper;
import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.plugins.Page;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.cl.utils.PageUtils;
import com.cl.utils.Query;


import com.cl.dao.NotificationLogDao;
import com.cl.entity.NotificationLogEntity;
import com.cl.service.NotificationLogService;
import com.cl.entity.view.NotificationLogView;

@Service("notificationLogService")
public class NotificationLogServiceImpl extends ServiceImpl<NotificationLogDao, NotificationLogEntity> implements NotificationLogService {


    @Override
    public PageUtils queryPage(Map<String, Object> params) {
        Page<NotificationLogEntity> page = this.selectPage(
                new Query<NotificationLogEntity>(params).getPage(),
                new EntityWrapper<NotificationLogEntity>()
        );
        return new PageUtils(page);
    }

    @Override
	public PageUtils queryPage(Map<String, Object> params, Wrapper<NotificationLogEntity> wrapper) {
		  Page<NotificationLogView> page =new Query<NotificationLogView>(params).getPage();
	        page.setRecords(baseMapper.selectListView(page,wrapper));
	    	PageUtils pageUtil = new PageUtils(page);
	    	return pageUtil;
 	}

	@Override
	public List<NotificationLogView> selectListView(Wrapper<NotificationLogEntity> wrapper) {
		return baseMapper.selectListView(wrapper);
	}

	@Override
	public NotificationLogView selectView(Wrapper<NotificationLogEntity> wrapper) {
		return baseMapper.selectView(wrapper);
	}



}
