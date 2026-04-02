package com.cl.entity.view;

import com.cl.entity.TongzhiSendRecordEntity;

import com.baomidou.mybatisplus.annotations.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import java.util.Date;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
 

@TableName("tongzhi_send_record")
public class TongzhiSendRecordView  extends TongzhiSendRecordEntity implements Serializable {
	private static final long serialVersionUID = 1L;

	public TongzhiSendRecordView(){
	}
 
}
