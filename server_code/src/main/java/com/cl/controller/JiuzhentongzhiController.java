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
import com.cl.service.NotificationService;
import com.cl.service.TokenService;
import com.cl.utils.PageUtils;
import com.cl.utils.R;
import com.cl.utils.MPUtil;
import com.cl.utils.MapUtils;
import com.cl.utils.CommonUtil;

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
    private NotificationService notificationService;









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
     * 更新接收状态
     */
    @RequestMapping("/updateReceiveStatus/{id}")
    @Transactional
    @SysLog("更新接收状态")
    public R updateReceiveStatus(@PathVariable("id") Long id, @RequestParam Integer status){
        JiuzhentongzhiEntity jiuzhentongzhi = jiuzhentongzhiService.selectById(id);
        if(jiuzhentongzhi == null){
            return R.error("通知记录不存在");
        }
        jiuzhentongzhi.setJieshouzhuangtai(status);
        jiuzhentongzhi.setJieshoushijian(new Date());
        jiuzhentongzhiService.updateById(jiuzhentongzhi);
        return R.ok();
    }
    
    /**
     * 手动重试发送失败的通知
     */
    @RequestMapping("/retry/{id}")
    @Transactional
    @SysLog("重试发送通知")
    public R retry(@PathVariable("id") Long id){
        JiuzhentongzhiEntity jiuzhentongzhi = jiuzhentongzhiService.selectById(id);
        if(jiuzhentongzhi == null){
            return R.error("通知记录不存在");
        }
        if(jiuzhentongzhi.getFasongzhuangtai() != 2){
            return R.error("只有发送失败的通知才能重试");
        }
        // 重置状态为待发送
        jiuzhentongzhi.setFasongzhuangtai(0);
        jiuzhentongzhi.setShibaiyuanyin(null);
        jiuzhentongzhiService.updateById(jiuzhentongzhi);
        return R.ok("已加入重试队列");
    }
    
    /**
     * 批量重试
     */
    @RequestMapping("/retryBatch")
    @Transactional
    @SysLog("批量重试发送通知")
    public R retryBatch(@RequestBody Long[] ids){
        List<JiuzhentongzhiEntity> list = new ArrayList<>();
        for(Long id : ids) {
            JiuzhentongzhiEntity jiuzhentongzhi = jiuzhentongzhiService.selectById(id);
            if(jiuzhentongzhi != null && jiuzhentongzhi.getFasongzhuangtai() == 2){
                jiuzhentongzhi.setFasongzhuangtai(0);
                jiuzhentongzhi.setShibaiyuanyin(null);
                list.add(jiuzhentongzhi);
            }
        }
        if(list.isEmpty()){
            return R.error("没有可重试的通知记录");
        }
        jiuzhentongzhiService.updateBatchById(list);
        return R.ok("批量重试成功，共" + list.size() + "条记录");
    }

    /**
     * 手动推送通知（立即发送）
     */
    @RequestMapping("/sendNow/{id}")
    @Transactional
    @SysLog("手动推送通知")
    public R sendNow(@PathVariable("id") Long id){
        JiuzhentongzhiEntity jiuzhentongzhi = jiuzhentongzhiService.selectById(id);
        if(jiuzhentongzhi == null){
            return R.error("通知记录不存在");
        }
        if(jiuzhentongzhi.getFasongzhuangtai() == 1){
            return R.error("该通知已发送成功，无需重复推送");
        }
        
        // 调用通知服务立即发送
        boolean success = notificationService.sendNotification(jiuzhentongzhi);
        
        if(success){
            return R.ok("通知推送成功");
        } else {
            return R.error("通知推送失败，原因：" + jiuzhentongzhi.getShibaiyuanyin());
        }
    }

    /**
     * 批量手动推送通知
     */
    @RequestMapping("/sendNowBatch")
    @Transactional
    @SysLog("批量手动推送通知")
    public R sendNowBatch(@RequestBody Long[] ids){
        int successCount = 0;
        int failCount = 0;
        List<String> failMessages = new ArrayList<>();
        
        for(Long id : ids) {
            JiuzhentongzhiEntity jiuzhentongzhi = jiuzhentongzhiService.selectById(id);
            if(jiuzhentongzhi == null){
                failCount++;
                continue;
            }
            if(jiuzhentongzhi.getFasongzhuangtai() == 1){
                continue; // 已发送成功的跳过
            }
            
            // 调用通知服务立即发送
            boolean success = notificationService.sendNotification(jiuzhentongzhi);
            if(success){
                successCount++;
            } else {
                failCount++;
                failMessages.add("ID:" + id + " - " + jiuzhentongzhi.getShibaiyuanyin());
            }
        }
        
        String msg = "推送完成：成功" + successCount + "条，失败" + failCount + "条";
        if(failCount > 0 && !failMessages.isEmpty()){
            msg += "；失败原因：" + String.join("；", failMessages.subList(0, Math.min(3, failMessages.size())));
        }
        
        return R.ok(msg);
    }

}
