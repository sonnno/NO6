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

import com.cl.entity.TongzhiSendRecordEntity;
import com.cl.entity.view.TongzhiSendRecordView;

import com.cl.service.TongzhiSendRecordService;
import com.cl.service.JiuzhentongzhiService;
import com.cl.service.TokenService;
import com.cl.utils.PageUtils;
import com.cl.utils.R;
import com.cl.utils.MPUtil;
import com.cl.utils.MapUtils;
import com.cl.utils.CommonUtil;

@RestController
@RequestMapping("/tongzhisendrecord")
public class TongzhiSendRecordController {
    @Autowired
    private TongzhiSendRecordService tongzhiSendRecordService;
    
    @Autowired
    private JiuzhentongzhiService jiuzhentongzhiService;

    @RequestMapping("/page")
    public R page(@RequestParam Map<String, Object> params,TongzhiSendRecordEntity tongzhisendrecord,
    		HttpServletRequest request){
        EntityWrapper<TongzhiSendRecordEntity> ew = new EntityWrapper<TongzhiSendRecordEntity>();
    	PageUtils page = tongzhiSendRecordService.queryPage(params, MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, tongzhisendrecord), params), params));
        return R.ok().put("data", page);
    }

	@IgnoreAuth
    @RequestMapping("/list")
    public R list(@RequestParam Map<String, Object> params,TongzhiSendRecordEntity tongzhisendrecord, 
		HttpServletRequest request){
        EntityWrapper<TongzhiSendRecordEntity> ew = new EntityWrapper<TongzhiSendRecordEntity>();
    	PageUtils page = tongzhiSendRecordService.queryPage(params, MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, tongzhisendrecord), params), params));
        return R.ok().put("data", page);
    }

	@RequestMapping("/lists")
    public R list( TongzhiSendRecordEntity tongzhisendrecord){
       	EntityWrapper<TongzhiSendRecordEntity> ew = new EntityWrapper<TongzhiSendRecordEntity>();
      	ew.allEq(MPUtil.allEQMapPre( tongzhisendrecord, "tongzhisendrecord")); 
        return R.ok().put("data", tongzhiSendRecordService.selectListView(ew));
    }

	@RequestMapping("/query")
    public R query(TongzhiSendRecordEntity tongzhisendrecord){
        EntityWrapper< TongzhiSendRecordEntity> ew = new EntityWrapper< TongzhiSendRecordEntity>();
 		ew.allEq(MPUtil.allEQMapPre( tongzhisendrecord, "tongzhisendrecord")); 
		TongzhiSendRecordView tongzhisendrecordView =  tongzhiSendRecordService.selectView(ew);
		return R.ok("查询通知发送记录成功").put("data", tongzhisendrecordView);
    }
	
    @RequestMapping("/info/{id}")
    public R info(@PathVariable("id") Long id){
        TongzhiSendRecordEntity tongzhisendrecord = tongzhiSendRecordService.selectById(id);
		tongzhisendrecord = tongzhiSendRecordService.selectView(new EntityWrapper<TongzhiSendRecordEntity>().eq("id", id));
        return R.ok().put("data", tongzhisendrecord);
    }

	@IgnoreAuth
    @RequestMapping("/detail/{id}")
    public R detail(@PathVariable("id") Long id){
        TongzhiSendRecordEntity tongzhisendrecord = tongzhiSendRecordService.selectById(id);
		tongzhisendrecord = tongzhiSendRecordService.selectView(new EntityWrapper<TongzhiSendRecordEntity>().eq("id", id));
        return R.ok().put("data", tongzhisendrecord);
    }
    
    @RequestMapping("/save")
    @SysLog("新增通知发送记录")
    public R save(@RequestBody TongzhiSendRecordEntity tongzhisendrecord, HttpServletRequest request){
    	tongzhiSendRecordService.insert(tongzhisendrecord);
        return R.ok();
    }
    
    @IgnoreAuth
    @SysLog("新增通知发送记录")
    @RequestMapping("/add")
    public R add(@RequestBody TongzhiSendRecordEntity tongzhisendrecord, HttpServletRequest request){
    	tongzhiSendRecordService.insert(tongzhisendrecord);
        return R.ok();
    }

    @RequestMapping("/update")
    @Transactional
    @SysLog("修改通知发送记录")
    public R update(@RequestBody TongzhiSendRecordEntity tongzhisendrecord, HttpServletRequest request){
        tongzhiSendRecordService.updateById(tongzhisendrecord);
        return R.ok();
    }

    @RequestMapping("/delete")
    @SysLog("删除通知发送记录")
    public R delete(@RequestBody Long[] ids){
        tongzhiSendRecordService.deleteBatchIds(Arrays.asList(ids));
        return R.ok();
    }
    
    @RequestMapping("/retry")
    @Transactional
    @SysLog("重试发送通知")
    public R retry(@RequestBody Long[] ids, HttpServletRequest request){
        for(Long id : ids) {
            TongzhiSendRecordEntity record = tongzhiSendRecordService.selectById(id);
            if(record != null && "失败".equals(record.getSendStatus())) {
                try {
                    sendNotification(record);
                    record.setSendStatus("成功");
                    record.setRetryCount(record.getRetryCount() + 1);
                    record.setLastSendTime(new Date());
                    record.setErrorMessage(null);
                } catch (Exception e) {
                    record.setRetryCount(record.getRetryCount() + 1);
                    record.setLastSendTime(new Date());
                    record.setErrorMessage(e.getMessage());
                }
                tongzhiSendRecordService.updateById(record);
            }
        }
        return R.ok();
    }
    
    private void sendNotification(TongzhiSendRecordEntity record) {
        System.out.println("模拟发送通知到: " + record.getShouji() + ", 内容: 就诊提醒通知");
    }
    
}
