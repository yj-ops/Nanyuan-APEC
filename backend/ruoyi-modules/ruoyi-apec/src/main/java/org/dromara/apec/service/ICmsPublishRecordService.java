package org.dromara.apec.service;

public interface ICmsPublishRecordService {

    void record(Long streetId, String bizType, Long bizId, String publishAction, Object snapshot, String remark);
}
