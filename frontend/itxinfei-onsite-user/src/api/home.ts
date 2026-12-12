import type { IPageResult } from './types/common'
import type { IAnnouncement, IBanner, ICategoryNode, ICity, IHomeOperationSlotsResp, IRecommendResp, IReviewFeedItem } from './types/home'
import { http } from '@/utils/request'

/** 首页 Banner 列表（08 §2.2） */
export function getBanners() {
  return http.get<IBanner[]>('/api/v1/user/home/banners')
}

/** 服务类目树（08 §2.2） */
export function getCategories() {
  return http.get<ICategoryNode[]>('/api/v1/user/home/categories')
}

/** 已开通城市列表（08 §2.2） */
export function getCities() {
  return http.get<ICity[]>('/api/v1/user/home/cities')
}

/** 推荐技师/项目（08 §2.2） */
export function getRecommend(cityId?: number, pageSize = 10) {
  return http.get<IRecommendResp>('/api/v1/user/home/recommend', { cityId, pageSize })
}

/** 首页评价瀑布流（08 §2.2） */
export function getReviewFeed(cityId: number, page = 1, pageSize = 10) {
  return http.get<IPageResult<IReviewFeedItem>>('/api/v1/user/home/review-feed', { cityId, page, pageSize })
}

/** 首页服务入口与场景运营位（08 §2.2，匿名公开配置） */
export function getHomeOperationSlots() {
  return http.get<IHomeOperationSlotsResp>('/api/v1/user/home/operation-slots')
}

/** 公告/消息（08 §2.2，需登录态） */
export function getAnnouncements() {
  return http.get<IAnnouncement[]>('/api/v1/user/home/announcements')
}
