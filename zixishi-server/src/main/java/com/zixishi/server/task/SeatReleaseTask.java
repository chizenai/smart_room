package com.zixishi.server.task;

import com.zixishi.server.service.ReservationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 座位释放定时任务
 * 每分钟执行一次，自动释放超时未签到的预约
 */
@Slf4j
@Component
@RequiredArgsConstructor
@EnableScheduling
public class SeatReleaseTask {

    private final ReservationService reservationService;

    /**
     * 每分钟执行一次，自动释放超时未签到的预约
     * 执行时间：每分钟的0秒
     */
    @Scheduled(cron = "0 * * * * ?")
    public void releaseOverdueReservations() {
        try {
            log.info("开始执行超时预约释放任务...");

            int releasedCount = reservationService.releaseOverdueReservations();

            if (releasedCount > 0) {
                log.warn("自动释放超时预约完成，共释放 {} 个预约", releasedCount);
            } else {
                log.debug("未发现需要释放的超时预约");
            }

        } catch (Exception e) {
            log.error("执行超时预约释放任务时发生异常", e);
        }
    }
}