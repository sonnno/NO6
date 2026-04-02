package com.cl.service;

import com.baomidou.mybatisplus.mapper.Wrapper;
import com.baomidou.mybatisplus.service.IService;
import com.cl.utils.PageUtils;
import com.cl.entity.TongzhiSendRecordEntity;
import java.util.List;
import java.util.Map;
import org.apache.ibatis.annotations.Param;
import com.cl.entity.view.TongzhiSendRecordView;


public interface TongzhiSendRecordService extends IService<TongzhiSendRecordEntity> {

    PageUtils queryPage(Map<String, Object> params);
    
   	List<TongzhiSendRecordView> selectListView(Wrapper<TongzhiSendRecordEntity> wrapper);
   	
   	TongzhiSendRecordView selectView(@Param("ew") Wrapper<TongzhiSendRecordEntity> wrapper);
   	
   	PageUtils queryPage(Map<String, Object> params,Wrapper<TongzhiSendRecordEntity> wrapper);
   	

}
