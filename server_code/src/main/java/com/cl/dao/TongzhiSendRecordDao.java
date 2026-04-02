package com.cl.dao;

import com.cl.entity.TongzhiSendRecordEntity;
import com.baomidou.mybatisplus.mapper.BaseMapper;
import java.util.List;
import java.util.Map;
import com.baomidou.mybatisplus.mapper.Wrapper;
import com.baomidou.mybatisplus.plugins.pagination.Pagination;

import org.apache.ibatis.annotations.Param;
import com.cl.entity.view.TongzhiSendRecordView;


public interface TongzhiSendRecordDao extends BaseMapper<TongzhiSendRecordEntity> {
	
	List<TongzhiSendRecordView> selectListView(@Param("ew") Wrapper<TongzhiSendRecordEntity> wrapper);

	List<TongzhiSendRecordView> selectListView(Pagination page,@Param("ew") Wrapper<TongzhiSendRecordEntity> wrapper);
	
	TongzhiSendRecordView selectView(@Param("ew") Wrapper<TongzhiSendRecordEntity> wrapper);
	

}
