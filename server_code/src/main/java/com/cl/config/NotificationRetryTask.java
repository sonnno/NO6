package com.cl.config;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.cl.entity.JiuzhentongzhiEntity;
import com.cl.entity.TongzhiSendRecordEntity;
import com.cl.service.JiuzhentongzhiService;
import com.cl.service.TongzhiSendRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.List;

@Component
public class NotificationRetryTask {
    
    @Autowired
    private JiuzhentongzhiService jiuzhentongzhiService;
    
    @Autowired
    private TongzhiSendRecordService tongzhiSendRecordService;
    
    @Scheduled(cron = "0 0/30 * * * ?")
    public void retryFailedNotifications() {
        System.out.println("开始执行失败通知重试任务...");
        
        EntityWrapper<JiuzhentongzhiEntity> wrapper = new EntityWrapper<>();
        wrapper.eq("send_status", "失败");
        wrapper.lt("retry_count", 5);
        
        List<JiuzhentongzhiEntity> failedList = jiuzhentongzhiService.selectList(wrapper);
        
        for(JiuzhentongzhiEntity tongzhi : failedList) {
            retrySendNotification(tongzhi);
        }
        
        System.out.println("失败通知重试任务执行完成，共处理 " + failedList.size() + " 条记录");
    }
    
    private void retrySendNotification(JiuzhentongzhiEntity tongzhi) {
        EntityWrapper<TongzhiSendRecordEntity> recordWrapper = new EntityWrapper<>();
        recordWrapper.eq("tongzhi_id", tongzhi.getId());
        recordWrapper.orderBy("id", false);
        recordWrapper.last("LIMIT 1");
        
        TongzhiSendRecordEntity record = tongzhiSendRecordService.selectOne(recordWrapper);
        
        if(record == null) {
            record = new TongzhiSendRecordEntity();
            record.setTongzhiId(tongzhi.getId());
            record.setTongzhibianhao(tongzhi.getTongzhibianhao());
            record.setZhanghao(tongzhi.getZhanghao());
            record.setShouji(tongzhi.getShouji());
            record.setRetryCount(0);
            record.setSendType(tongzhi.getTongzhiType());
            record.setAddtime(new Date());
        }
        
        record.setSendStatus("重试中");
        record.setLastSendTime(new Date());
        
        try {
            boolean success = doSendNotification(tongzhi);
            
            if(success) {
                tongzhi.setSendStatus("成功");
                tongzhi.setRetryCount(tongzhi.getRetryCount() + 1);
                record.setSendStatus("成功");
                record.setErrorMessage(null);
            } else {
                tongzhi.setRetryCount(tongzhi.getRetryCount() + 1);
                record.setSendStatus("失败");
                record.setErrorMessage("重试发送失败");
            }
        } catch (Exception e) {
            tongzhi.setRetryCount(tongzhi.getRetryCount() + 1);
            record.setSendStatus("失败");
            record.setErrorMessage(e.getMessage());
            e.printStackTrace();
        }
        
        record.setRetryCount(tongzhi.getRetryCount());
        
        jiuzhentongzhiService.updateById(tongzhi);
        
        if(record.getId() == null) {
            tongzhiSendRecordService.insert(record);
        } else {
            tongzhiSendRecordService.updateById(record);
        }
    }
    
    private boolean doSendNotification(JiuzhentongzhiEntity tongzhi) {
        System.out.println("正在重试发送通知到: " + tongzhi.getShouji());
        System.out.println("通知类型: " + tongzhi.getTongzhiType());
        return true;
    }
}
