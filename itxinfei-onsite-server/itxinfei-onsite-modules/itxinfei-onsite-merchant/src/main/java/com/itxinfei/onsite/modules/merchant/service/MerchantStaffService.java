/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：商户子账号管理服务（08 §4.7 staff CRUD）。
 */
package com.itxinfei.onsite.modules.merchant.service;

import java.util.List;

import com.itxinfei.onsite.modules.merchant.dto.StaffResp;
import com.itxinfei.onsite.modules.merchant.dto.StaffSaveReq;

/**
 * 商户子账号管理服务（08 §4.7 staff CRUD）。
 *
 * <p>所有操作以当前登录商户为边界，merchantId 由 Controller 从会话取，防止越权。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public interface MerchantStaffService {

    /** 列出本商户全部子账号。 */
    List<StaffResp> list(Long merchantId);

    /** 新增子账号（password 必填，BCrypt 哈希落库，O-113）。 */
    StaffResp create(Long merchantId, StaffSaveReq req);

    /** 编辑子账号（password null=不改密码）。 */
    void update(Long merchantId, Long staffId, StaffSaveReq req);

    /** 删除子账号（禁止删除自己；禁止删除最后一个店长）。 */
    void delete(Long merchantId, Long staffId);
}