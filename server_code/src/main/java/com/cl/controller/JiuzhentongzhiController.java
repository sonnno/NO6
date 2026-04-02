package com.cl.controller;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.text.ParseException;
import java.util.*;
import javax.servlet.http.HttpServletRequest;
import java.io.IOException;

import com.cl.utils.ValidatorUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.mapper.Wrapper;
import com.cl.annotation.IgnoreAuth;
import com.cl.annotation.SysLog;

import com.cl.entity.JiuzhentongzhiEntity;
import com.cl.entity.view.JiuzhentongzhiView;

import com.cl.service.JiuzhentongzhiService;
import com.cl.service.TokenService;
import com.cl.utils.PageUtils;
import com.cl.utils.R;
import com.cl.utils.MPUtil;
import com.cl.utils.MapUtils;
import com.cl.utils.CommonUtil;
import com.cl.service.TongzhiSendRecordService;
import com.cl.entity.TongzhiSendRecordEntity;

/**
 * 就诊通知
 * 后端接口
 * @author 
 * @email 
 * @date 2025-03-27 15:44:15
 */
@RestController
@RequestMapping("/jiuzhentongzhi")
public class JiuzhentongzhiController {
    @Autowired
    private JiuzhentongzhiService jiuzhentongzhiService;
    
    @Autowired
    private TongzhiSendRecordService tongzhiSendRecordService;









    /**
     * 后台列表
     */
    @RequestMapping("/page")
    public R page(@RequestParam Map<String, Object> params,JiuzhentongzhiEntity jiuzhentongzhi,
                                                                                                                                                    HttpServletRequest request){
                    String tableName = request.getSession().getAttribute("tableName").toString();
                                                                        if(tableName.equals("yisheng")) {
                    jiuzhentongzhi.setYishengzhanghao((String)request.getSession().getAttribute("username"));
                                    }
                                                                                                                                                                    if(tableName.equals("yonghu")) {
                    jiuzhentongzhi.setZhanghao((String)request.getSession().getAttribute("username"));
                                    }
                                                                                                                        EntityWrapper<JiuzhentongzhiEntity> ew = new EntityWrapper<JiuzhentongzhiEntity>();
                                                                                                                                                                                                                                
        
        
        PageUtils page = jiuzhentongzhiService.queryPage(params, MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, jiuzhentongzhi), params), params));
        return R.ok().put("data", page);
    }







    /**
     * 前端列表
     */
	@IgnoreAuth
    @RequestMapping("/list")
    public R list(@RequestParam Map<String, Object> params,JiuzhentongzhiEntity jiuzhentongzhi,
		HttpServletRequest request){
        EntityWrapper<JiuzhentongzhiEntity> ew = new EntityWrapper<JiuzhentongzhiEntity>();

		PageUtils page = jiuzhentongzhiService.queryPage(params, MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, jiuzhentongzhi), params), params));
        return R.ok().put("data", page);
    }

	/**
     * 列表
     */
    @RequestMapping("/lists")
    public R list( JiuzhentongzhiEntity jiuzhentongzhi){
       	EntityWrapper<JiuzhentongzhiEntity> ew = new EntityWrapper<JiuzhentongzhiEntity>();
      	ew.allEq(MPUtil.allEQMapPre( jiuzhentongzhi, "jiuzhentongzhi")); 
        return R.ok().put("data", jiuzhentongzhiService.selectListView(ew));
    }

	 /**
     * 查询
     */
    @RequestMapping("/query")
    public R query(JiuzhentongzhiEntity jiuzhentongzhi){
        EntityWrapper< JiuzhentongzhiEntity> ew = new EntityWrapper< JiuzhentongzhiEntity>();
 		ew.allEq(MPUtil.allEQMapPre( jiuzhentongzhi, "jiuzhentongzhi")); 
		JiuzhentongzhiView jiuzhentongzhiView =  jiuzhentongzhiService.selectView(ew);
		return R.ok("查询就诊通知成功").put("data", jiuzhentongzhiView);
    }
	
    /**
     * 后端详情
     */
    @RequestMapping("/info/{id}")
    public R info(@PathVariable("id") Long id){
        JiuzhentongzhiEntity jiuzhentongzhi = jiuzhentongzhiService.selectById(id);
		jiuzhentongzhi = jiuzhentongzhiService.selectView(new EntityWrapper<JiuzhentongzhiEntity>().eq("id", id));
        return R.ok().put("data", jiuzhentongzhi);
    }

    /**
     * 前端详情
     */
	@IgnoreAuth
    @RequestMapping("/detail/{id}")
    public R detail(@PathVariable("id") Long id){
        JiuzhentongzhiEntity jiuzhentongzhi = jiuzhentongzhiService.selectById(id);
		jiuzhentongzhi = jiuzhentongzhiService.selectView(new EntityWrapper<JiuzhentongzhiEntity>().eq("id", id));
        return R.ok().put("data", jiuzhentongzhi);
    }
    



    /**
     * 后端保存
     */
    @RequestMapping("/save")
    @SysLog("新增就诊通知")
    public R save(@RequestBody JiuzhentongzhiEntity jiuzhentongzhi, HttpServletRequest request){
    	//ValidatorUtils.validateEntity(jiuzhentongzhi);
        jiuzhentongzhiService.insert(jiuzhentongzhi);
        return R.ok();
    }
    
    /**
     * 前端保存
     */
    @SysLog("新增就诊通知")
    @RequestMapping("/add")
    public R add(@RequestBody JiuzhentongzhiEntity jiuzhentongzhi, HttpServletRequest request){
    	//ValidatorUtils.validateEntity(jiuzhentongzhi);
        jiuzhentongzhiService.insert(jiuzhentongzhi);
        return R.ok();
    }



    /**
     * 修改
     */
    @RequestMapping("/update")
    @Transactional
    @SysLog("修改就诊通知")
    public R update(@RequestBody JiuzhentongzhiEntity jiuzhentongzhi, HttpServletRequest request){
        //ValidatorUtils.validateEntity(jiuzhentongzhi);
        jiuzhentongzhiService.updateById(jiuzhentongzhi);//全部更新
        return R.ok();
    }



    

    /**
     * 删除
     */
    @RequestMapping("/delete")
    @SysLog("删除就诊通知")
    public R delete(@RequestBody Long[] ids){
        jiuzhentongzhiService.deleteBatchIds(Arrays.asList(ids));
        return R.ok();
    }
    
    /**
     * 手动发送通知
     */
    @RequestMapping("/manualSend/{id}")
    @Transactional
    @SysLog("手动发送通知")
    public R manualSend(@PathVariable("id") Long id){
        JiuzhentongzhiEntity tongzhi = jiuzhentongzhiService.selectById(id);
        if(tongzhi == null) {
            return R.error("通知不存在");
        }
        
        sendNotification(tongzhi);
        
        return R.ok("发送完成");
    }
    
    /**
     * 批量手动发送通知
     */
    @RequestMapping("/manualSendBatch")
    @Transactional
    @SysLog("批量手动发送通知")
    public R manualSendBatch(@RequestBody Long[] ids){
        for(Long id : ids) {
            JiuzhentongzhiEntity tongzhi = jiuzhentongzhiService.selectById(id);
            if(tongzhi != null) {
                sendNotification(tongzhi);
            }
        }
        return R.ok("批量发送完成");
    }
    
    private void sendNotification(JiuzhentongzhiEntity tongzhi) {
        tongzhi.setTongzhishijian(new Date());
        
        TongzhiSendRecordEntity record = new TongzhiSendRecordEntity();
        record.setTongzhiId(tongzhi.getId());
        record.setTongzhibianhao(tongzhi.getTongzhibianhao());
        record.setZhanghao(tongzhi.getZhanghao());
        record.setShouji(tongzhi.getShouji());
        record.setSendStatus("发送中");
        record.setRetryCount(tongzhi.getRetryCount() == null ? 0 : tongzhi.getRetryCount() + 1);
        record.setLastSendTime(new Date());
        record.setSendType(tongzhi.getTongzhiType());
        record.setAddtime(new Date());
        
        tongzhiSendRecordService.insert(record);
        
        try {
            boolean success = doSendNotification(tongzhi);
            
            if(success) {
                tongzhi.setSendStatus("成功");
                record.setSendStatus("成功");
                record.setErrorMessage(null);
            } else {
                tongzhi.setSendStatus("失败");
                record.setSendStatus("失败");
                record.setErrorMessage("发送失败");
            }
        } catch (Exception e) {
            tongzhi.setSendStatus("失败");
            Integer retryCount = tongzhi.getRetryCount() == null ? 1 : tongzhi.getRetryCount() + 1;
            tongzhi.setRetryCount(retryCount);
            record.setSendStatus("失败");
            record.setErrorMessage(e.getMessage());
            e.printStackTrace();
        }
        
        jiuzhentongzhiService.updateById(tongzhi);
        tongzhiSendRecordService.updateById(record);
    }
    
    private boolean doSendNotification(JiuzhentongzhiEntity tongzhi) {
        System.out.println("正在发送通知到: " + tongzhi.getShouji());
        System.out.println("通知类型: " + tongzhi.getTongzhiType());
        System.out.println("就诊时间: " + tongzhi.getJiuzhenshijian());
        return true;
    }
    

}
