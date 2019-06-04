package com.gizwits.lease.battery_log.entity;

import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.activerecord.Model;
import com.baomidou.mybatisplus.annotations.TableName;
import java.io.Serializable;

/**
 * <p>
 * 
 * </p>
 *
 * @author fuzball
 * @since 2019-06-04
 */
@TableName("battery_ocv")
public class BatteryOcv extends Model<BatteryOcv> {

    private static final long serialVersionUID = 1L;

    @TableId("cell_number")
	private String cellNumber;
	private String ocv;
    /**
     * 电芯料号描述
     */
	@TableField("cell_number_desc")
	private String cellNumberDesc;


	public String getCellNumber() {
		return cellNumber;
	}

	public void setCellNumber(String cellNumber) {
		this.cellNumber = cellNumber;
	}

	public String getOcv() {
		return ocv;
	}

	public void setOcv(String ocv) {
		this.ocv = ocv;
	}

	public String getCellNumberDesc() {
		return cellNumberDesc;
	}

	public void setCellNumberDesc(String cellNumberDesc) {
		this.cellNumberDesc = cellNumberDesc;
	}

	@Override
	protected Serializable pkVal() {
		return this.cellNumber;
	}

}
