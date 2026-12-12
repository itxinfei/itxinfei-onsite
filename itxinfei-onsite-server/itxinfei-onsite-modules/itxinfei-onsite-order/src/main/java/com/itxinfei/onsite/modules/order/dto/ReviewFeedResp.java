/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：首页评价瀑布流项（08 §2.2 `GET /api/v1/user/home/review-feed`）。
 */
package com.itxinfei.onsite.modules.order.dto;

import java.time.LocalDateTime;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonFormat;

/**
 * 首页评价瀑布流项（08 §2.2 `GET /api/v1/user/home/review-feed`）。
 *
 * <p>露出最小化（PIPL，19 §数据分级）：昵称脱敏（姓+*）+ 默认头像，
 * 不露订单号 / 地址 / 技师个人联系方式。ID / 金额出参 String（AGENTS §3.8 / 10 §1）。
 *
 * @param reviewId  评价 ID
 * @param nickname  评价者昵称（脱敏：姓+*，如"王*"）
 * @param avatar    默认头像 URL（不露评价者真实头像）
 * @param star      总体评分 1-5
 * @param tags      标签列表
 * @param content   评价正文
 * @param images    图片列表
 * @param service   关联服务摘要（name + price）
 * @param time      评价时间
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record ReviewFeedResp(

        String reviewId,

        String nickname,

        String avatar,

        Integer star,

        List<String> tags,

        String content,

        List<String> images,

        ServiceBrief service,

        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime time
) {

    /**
     * 关联服务摘要（08 行 162：service: { name, price }）。
     *
     * @param name  服务名（取自订单主项目 order.service_id → service.name）
     * @param price 价格（分，出参 String，10 §1）
     */
    public record ServiceBrief(String name, String price) {
    }
}