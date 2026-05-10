package org.dromara.apec.service;

import org.dromara.apec.domain.vo.PoiVo;

import java.util.List;

public interface IPoiService {

    /**
     * 查询所有启用的点位
     * @param category 可选，apec / nanyuan
     */
    List<PoiVo> listEnabled(String category);

    /**
     * 查询单个点位详情
     */
    PoiVo getDetail(Long id);
}
