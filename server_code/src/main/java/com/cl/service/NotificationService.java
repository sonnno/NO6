package com.cl.service;

import com.cl.entity.JiuzhentongzhiEntity;
import com.cl.entity.YishengyuyueEntity;
import com.cl.entity.YonghuEntity;
import com.cl.entity.YishengEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

/**
 * 通知服务类
 * 处理预约成功后的通知发送逻辑
 */
@Service
public class NotificationService {

    @Autowired
    private JiuzhentongzhiService jiuzhentongzhiService;
    
    @Autowired
    private YonghuService yonghuService;
    
    @Autowired
    private YishengService yishengService;
    
    // 最大重试次数
    private static final int MAX_RETRY_COUNT = 3;
    
    /**
     * 预约审核通过后，立即创建所有后续通知记录
     * @param yuyue 预约信息
     */
    @Transactional
    public void createNotifications(YishengyuyueEntity yuyue) {
        // 获取用户信息
        YonghuEntity yonghu = yonghuService.selectOne(
            new com.baomidou.mybatisplus.mapper.EntityWrapper<YonghuEntity>()
                .eq("zhanghao", yuyue.getZhanghao())
        );
        
        // 获取医生信息
        YishengEntity yisheng = yishengService.selectOne(
            new com.baomidou.mybatisplus.mapper.EntityWrapper<YishengEntity>()
                .eq("yishengzhanghao", yuyue.getYishengzhanghao())
        );
        
        String yonghuName = yonghu != null ? yonghu.getXingming() : yuyue.getZhanghao();
        String yishengName = yisheng != null ? yisheng.getYishengxingming() : yuyue.getYishengzhanghao();
        String shouji = yonghu != null ? yonghu.getShouji() : "";
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
        String yuyueTimeStr = yuyue.getYuyueshijian() != null ? sdf.format(yuyue.getYuyueshijian()) : "";
        
        Date now = new Date();
        Date yuyueTime = yuyue.getYuyueshijian();
        
        // 1. 创建预约成功通知（立即发送）
        JiuzhentongzhiEntity tongzhi1 = new JiuzhentongzhiEntity();
        tongzhi1.setYuyuebianhao(yuyue.getYuyuebianhao());
        tongzhi1.setYishengzhanghao(yuyue.getYishengzhanghao());
        tongzhi1.setZhanghao(yuyue.getZhanghao());
        tongzhi1.setShouji(shouji);
        tongzhi1.setDianhua(yuyue.getDianhua());
        tongzhi1.setTongzhileixing(1); // 预约成功通知
        tongzhi1.setTongzhibeizhu(String.format(
            "尊敬的%s，您已成功预约%s医生的就诊服务，预约时间：%s，请按时前往就诊。",
            yonghuName, yishengName, yuyueTimeStr
        ));
        tongzhi1.setChongshicishu(0);
        tongzhi1.setJieshouzhuangtai(0); // 未接收
        tongzhi1.setTongzhishijian(now); // 计划发送时间
        tongzhi1.setAddtime(now);
        
        // 立即发送预约成功通知
        boolean success = sendNotificationImmediately(tongzhi1, yonghuName, shouji);
        if (success) {
            tongzhi1.setFasongzhuangtai(1); // 发送成功
        } else {
            tongzhi1.setFasongzhuangtai(2); // 发送失败
            tongzhi1.setShibaiyuanyin("发送服务暂时不可用");
            tongzhi1.setChongshicishu(1);
        }
        jiuzhentongzhiService.insert(tongzhi1);
        
        // 2. 创建就诊前一天提醒
        if (yuyueTime != null) {
            Calendar cal = Calendar.getInstance();
            cal.setTime(yuyueTime);
            cal.add(Calendar.DAY_OF_MONTH, -1);
            cal.set(Calendar.HOUR_OF_DAY, 9); // 上午9点发送
            cal.set(Calendar.MINUTE, 0);
            cal.set(Calendar.SECOND, 0);
            Date oneDayBefore = cal.getTime();
            
            // 如果预约时间早于明天上午9点，则立即发送
            if (oneDayBefore.before(now)) {
                oneDayBefore = now;
            }
            
            JiuzhentongzhiEntity tongzhi2 = new JiuzhentongzhiEntity();
            tongzhi2.setYuyuebianhao(yuyue.getYuyuebianhao());
            tongzhi2.setYishengzhanghao(yuyue.getYishengzhanghao());
            tongzhi2.setZhanghao(yuyue.getZhanghao());
            tongzhi2.setShouji(shouji);
            tongzhi2.setDianhua(yuyue.getDianhua());
            tongzhi2.setTongzhileixing(2); // 就诊前一天提醒
            tongzhi2.setTongzhibeizhu(String.format(
                "尊敬的%s，提醒您明天（%s）有预约的就诊服务，医生：%s，请做好准备。",
                yonghuName, yuyueTimeStr, yishengName
            ));
            tongzhi2.setFasongzhuangtai(0); // 待发送
            tongzhi2.setChongshicishu(0);
            tongzhi2.setJieshouzhuangtai(0); // 未接收
            tongzhi2.setTongzhishijian(oneDayBefore);
            tongzhi2.setAddtime(now);
            jiuzhentongzhiService.insert(tongzhi2);
            
            // 3. 创建就诊当天提醒
            cal.setTime(yuyueTime);
            cal.set(Calendar.HOUR_OF_DAY, 8); // 上午8点发送
            cal.set(Calendar.MINUTE, 0);
            cal.set(Calendar.SECOND, 0);
            Date sameDay = cal.getTime();
            
            // 如果预约时间早于今天上午8点，则立即发送
            if (sameDay.before(now)) {
                sameDay = now;
            }
            
            JiuzhentongzhiEntity tongzhi3 = new JiuzhentongzhiEntity();
            tongzhi3.setYuyuebianhao(yuyue.getYuyuebianhao());
            tongzhi3.setYishengzhanghao(yuyue.getYishengzhanghao());
            tongzhi3.setZhanghao(yuyue.getZhanghao());
            tongzhi3.setShouji(shouji);
            tongzhi3.setDianhua(yuyue.getDianhua());
            tongzhi3.setTongzhileixing(3); // 就诊当天提醒
            tongzhi3.setTongzhibeizhu(String.format(
                "尊敬的%s，您今天（%s）有预约的就诊服务，医生：%s，请准时到达。",
                yonghuName, yuyueTimeStr, yishengName
            ));
            tongzhi3.setFasongzhuangtai(0); // 待发送
            tongzhi3.setChongshicishu(0);
            tongzhi3.setJieshouzhuangtai(0); // 未接收
            tongzhi3.setTongzhishijian(sameDay);
            tongzhi3.setAddtime(now);
            jiuzhentongzhiService.insert(tongzhi3);
        }
    }
    
    /**
     * 立即发送通知（不更新数据库，只执行发送逻辑）
     * @param tongzhi 通知记录
     * @param yonghuName 用户姓名
     * @param shouji 手机号
     * @return 是否发送成功
     */
    private boolean sendNotificationImmediately(JiuzhentongzhiEntity tongzhi, String yonghuName, String shouji) {
        try {
            if (shouji == null || shouji.isEmpty()) {
                return false;
            }
            
            // 模拟发送通知（实际项目中这里应该是调用短信接口、推送服务等）
            boolean success = simulateSend(shouji, tongzhi.getTongzhibeizhu());
            
            if (success) {
                tongzhi.setShibaiyuanyin(null);
            }
            
            return success;
            
        } catch (Exception e) {
            tongzhi.setShibaiyuanyin(e.getMessage());
            return false;
        }
    }
    
    /**
     * 发送通知（用于定时任务，会更新数据库状态）
     * @param tongzhi 通知记录
     * @return 是否发送成功
     */
    public boolean sendNotification(JiuzhentongzhiEntity tongzhi) {
        try {
            // 获取用户信息
            YonghuEntity yonghu = yonghuService.selectOne(
                new com.baomidou.mybatisplus.mapper.EntityWrapper<YonghuEntity>()
                    .eq("zhanghao", tongzhi.getZhanghao())
            );
            
            if (yonghu == null) {
                throw new RuntimeException("用户不存在");
            }
            
            // 模拟发送通知（实际项目中这里应该是调用短信接口、推送服务等）
            // 这里模拟发送逻辑，随机模拟成功或失败
            boolean success = simulateSend(yonghu.getShouji(), tongzhi.getTongzhibeizhu());
            
            if (success) {
                tongzhi.setFasongzhuangtai(1); // 发送成功
                tongzhi.setShibaiyuanyin(null);
            } else {
                throw new RuntimeException("发送服务暂时不可用");
            }
            
            jiuzhentongzhiService.updateById(tongzhi);
            return success;
            
        } catch (Exception e) {
            tongzhi.setFasongzhuangtai(2); // 发送失败
            tongzhi.setShibaiyuanyin(e.getMessage());
            tongzhi.setChongshicishu(tongzhi.getChongshicishu() + 1);
            jiuzhentongzhiService.updateById(tongzhi);
            return false;
        }
    }
    
    /**
     * 模拟发送通知
     * 实际项目中应替换为真实的短信/推送服务调用
     */
    private boolean simulateSend(String phone, String content) {
        // 实际项目中这里调用短信API或推送服务
        // 例如：阿里云短信、腾讯云短信、极光推送等
        System.out.println("发送通知到手机[" + phone + "]: " + content);
        // 模拟90%成功率
        return Math.random() > 0.1;
    }
    
    /**
     * 定时任务：处理待发送的通知
     * 每5分钟执行一次
     */
    @Scheduled(fixedRate = 300000) // 5分钟
    public void processPendingNotifications() {
        Date now = new Date();
        
        // 查询所有待发送且计划发送时间已到的通知
        List<JiuzhentongzhiEntity> pendingList = jiuzhentongzhiService.selectList(
            new com.baomidou.mybatisplus.mapper.EntityWrapper<JiuzhentongzhiEntity>()
                .eq("fasongzhuangtai", 0) // 待发送
                .le("tongzhishijian", now) // 计划发送时间已到（使用tongzhishijian字段）
        );
        
        for (JiuzhentongzhiEntity tongzhi : pendingList) {
            sendNotification(tongzhi);
        }
    }
    
    /**
     * 定时任务：重试发送失败的通知
     * 每10分钟执行一次
     */
    @Scheduled(fixedRate = 600000) // 10分钟
    public void retryFailedNotifications() {
        // 查询发送失败且重试次数未达上限的通知
        List<JiuzhentongzhiEntity> failedList = jiuzhentongzhiService.selectList(
            new com.baomidou.mybatisplus.mapper.EntityWrapper<JiuzhentongzhiEntity>()
                .eq("fasongzhuangtai", 2) // 发送失败
                .lt("chongshicishu", MAX_RETRY_COUNT) // 重试次数未达上限
        );
        
        for (JiuzhentongzhiEntity tongzhi : failedList) {
            // 重置为待发送状态
            tongzhi.setFasongzhuangtai(0);
            jiuzhentongzhiService.updateById(tongzhi);
        }
    }
}
