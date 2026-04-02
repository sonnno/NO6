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


import com.cl.dao.TongzhiSendRecordDao;
import com.cl.entity.TongzhiSendRecordEntity;
import com.cl.service.TongzhiSendRecordService;
import com.cl.entity.view.TongzhiSendRecordView;

@Service("tongzhiSendRecordService")
public class TongzhiSendRecordServiceImpl extends ServiceImpl<TongzhiSendRecordDao, TongzhiSendRecordEntity> implements TongzhiSendRecordService {

    @Override
    public PageUtils queryPage(Map<String, Object> params) {
        Page<TongzhiSendRecordEntity> page = this.selectPage(
                new Query<TongzhiSendRecordEntity>(params).getPage(),
                new EntityWrapper<TongzhiSendRecordEntity>()
        );
        return new PageUtils(page);
    }
    
    @Override
	public PageUtils queryPage(Map<String, Object> params, Wrapper<TongzhiSendRecordEntity> wrapper) {
		  Page<TongzhiSendRecordView> page =new Query<TongzhiSendRecordView>(params).getPage();
	        page.setRecords(baseMapper.selectListView(page,wrapper));
	    	PageUtils pageUtil = new PageUtils(page);
	    	return pageUtil;
 	}
    
	@Override
	public List<TongzhiSendRecordView> selectListView(Wrapper<TongzhiSendRecordEntity> wrapper) {
		return baseMapper.selectListView(wrapper);
	}

	@Override
	public TongzhiSendRecordView selectView(Wrapper<TongzhiSendRecordEntity> wrapper) {
		return baseMapper.selectView(wrapper);
	}


}
