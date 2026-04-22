package com.zixishi.server.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zixishi.server.entity.SeatShare;
import java.util.List;
import java.util.Map;

public interface SeatShareService extends IService<SeatShare> {
    
    SeatShare createShare(SeatShare share, Long sharerId);
    
    SeatShare createTemporaryShare(Long reservationId, Long sharerId, String note);
    
    SeatShare createTransfer(Long reservationId, Long sharerId, String note);
    
    List<SeatShare> getAvailableShares(Long roomId, Integer page, Integer size);
    
    List<SeatShare> getMyShares(Long studentId, Integer page, Integer size);
    
    List<SeatShare> getMyClaims(Long studentId, Integer page, Integer size);
    
    SeatShare claimShare(Long shareId, Long studentId);
    
    boolean cancelShare(Long shareId, Long sharerId);
    
    Map<String, Object> getShareStatistics(Long studentId);
    
    void checkExpiredShares();
}
