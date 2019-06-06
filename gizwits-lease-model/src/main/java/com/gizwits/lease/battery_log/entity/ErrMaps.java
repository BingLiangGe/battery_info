package com.gizwits.lease.battery_log.entity;

import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.activerecord.Model;
import com.baomidou.mybatisplus.annotations.TableName;
import java.io.Serializable;

/**
 * <p>
 * 注意：表中的id须预留1000作为电容测试故障
999为所有故障(电池列表筛选)
 * </p>
 *
 * @author fuzball
 * @since 2019-06-04
 */
@TableName("err_maps")
public class ErrMaps extends Model<ErrMaps> {

    private static final long serialVersionUID = 1L;

    /**
     * 故障代码
     */
    @TableId("err_code")
	private Integer errCode;
	@TableField("err_desc")
	private String errDesc;
    /**
     * 优先级 0 -最高 
     */
	private Integer priority;
	@TableField("func_name")
	private String funcName;
	private String remark;
    /**
     * 是否禁用(默认否)
     */
	private String banned;
	/**
	 * 故障级别
	 */
	private Integer level;

	public Integer getErrCode() {
		return errCode;
	}

	public void setErrCode(Integer errCode) {
		this.errCode = errCode;
	}

	public String getErrDesc() {
		return errDesc;
	}

	public void setErrDesc(String errDesc) {
		this.errDesc = errDesc;
	}

	public Integer getPriority() {
		return priority;
	}

	public void setPriority(Integer priority) {
		this.priority = priority;
	}

	public String getFuncName() {
		return funcName;
	}

	public void setFuncName(String funcName) {
		this.funcName = funcName;
	}

	public String getRemark() {
		return remark;
	}

	public void setRemark(String remark) {
		this.remark = remark;
	}

	public String getBanned() {
		return banned;
	}

	public void setBanned(String banned) {
		this.banned = banned;
	}

	@Override
	protected Serializable pkVal() {
		return this.errCode;
	}

	public Integer getLevel() {
		return level;
	}

	public void setLevel(Integer level) {
		this.level = level;
	}
}
