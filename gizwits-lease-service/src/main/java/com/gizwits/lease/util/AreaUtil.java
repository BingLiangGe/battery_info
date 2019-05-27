package com.gizwits.lease.util;

import com.baomidou.mybatisplus.enums.SqlLike;
import com.baomidou.mybatisplus.mapper.Wrapper;
import org.apache.commons.lang.StringUtils;

import java.util.Date;
import java.util.Objects;

/**
 * @author yuqing
 * @date 2018-04-18
 */
public class AreaUtil {

    public static String cutSuffix(String area) {
        return  area.endsWith("省") || area.endsWith("市") ? area.substring(0, area.length() - 1) : area;
    }

    public static Wrapper wrapLike(Wrapper wrapper, String province, String city) {
        if (StringUtils.isBlank(province) || StringUtils.isBlank(city)) return wrapper;
        return wrapper.like("province", cutSuffix(province), SqlLike.RIGHT).like("city", cutSuffix(city), SqlLike.RIGHT);
    }
}
