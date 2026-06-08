package org.dromara.apec.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.RequiredArgsConstructor;
import org.dromara.apec.domain.CmsPublishRecord;
import org.dromara.apec.mapper.CmsPublishRecordMapper;
import org.dromara.apec.service.ICmsPublishRecordService;
import org.dromara.common.core.utils.StringUtils;
import org.dromara.common.json.utils.JsonUtils;
import org.dromara.common.satoken.utils.LoginHelper;
import org.springframework.stereotype.Service;

import java.util.Date;

@Service
@RequiredArgsConstructor
public class CmsPublishRecordServiceImpl implements ICmsPublishRecordService {

    private final CmsPublishRecordMapper publishRecordMapper;

    @Override
    public void record(Long streetId, String bizType, Long bizId, String publishAction, Object snapshot, String remark) {
        CmsPublishRecord record = new CmsPublishRecord();
        record.setStreetId(streetId);
        record.setBizType(bizType);
        record.setBizId(bizId);
        record.setPublishAction(publishAction);
        record.setSnapshotJson(toJson(snapshot));
        record.setVersionNo(nextVersion(streetId, bizType, bizId));
        record.setPublishBy(LoginHelper.getUserId());
        record.setPublishTime(new Date());
        record.setRemark(remark);
        publishRecordMapper.insert(record);
    }

    private Integer nextVersion(Long streetId, String bizType, Long bizId) {
        CmsPublishRecord latest = publishRecordMapper.selectOne(Wrappers.<CmsPublishRecord>lambdaQuery()
            .select(CmsPublishRecord::getVersionNo)
            .eq(CmsPublishRecord::getStreetId, streetId)
            .eq(CmsPublishRecord::getBizType, bizType)
            .eq(CmsPublishRecord::getBizId, bizId)
            .orderByDesc(CmsPublishRecord::getVersionNo)
            .last("limit 1"));
        return latest == null || latest.getVersionNo() == null ? 1 : latest.getVersionNo() + 1;
    }

    private String toJson(Object snapshot) {
        if (snapshot == null) {
            return null;
        }
        if (snapshot instanceof String text) {
            return StringUtils.isBlank(text) ? null : text;
        }
        return JsonUtils.toJsonString(snapshot);
    }
}
