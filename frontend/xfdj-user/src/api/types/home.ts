/** 首页 Banner（08 §2.2 GET /api/v1/user/home/banners，BannerResp） */
export interface IBanner {
  id: string
  imageUrl: string
  name: string
  linkUrl?: string | null
}

/** 服务类目节点（08 §2.2 GET /api/v1/user/home/categories，CategoryNodeResp） */
export interface ICategoryNode {
  id: string
  name: string
  icon: string
  sortOrder: number
  children: ICategoryNode[]
}

/** 已开通城市（08 §2.2 GET /api/v1/user/home/cities，CityResp） */
export interface ICity {
  cityId: number
  cityName: string
  merchantCount: number
  therapistCount: number
}

/** 推荐技师卡片（RecommendResp.RecommendTherapist） */
export interface IRecommendTherapist {
  id: string
  name: string
  avatar: string
  rating: number
  tags: string[]
}

/** 首页推荐响应（RecommendResp） */
export interface IRecommendResp {
  therapists: IRecommendTherapist[]
  services: unknown[]
}

/** 评价瀑布流服务摘要 */
export interface IReviewFeedService {
  name: string
  price: string // 分，出参 String
}

/** 评价瀑布流项（ReviewFeedResp） */
export interface IReviewFeedItem {
  reviewId: string
  nickname: string // 脱敏：姓+*
  avatar: string
  star: number
  tags: string[]
  content: string
  images: string[]
  service: IReviewFeedService
  time: string
}

/** 首页服务入口（KingkongSlotResp） */
export interface IKingkongSlot {
  id: number
  icon: string
  badge?: string | null
  title: string
  subtitle?: string | null
  route: string
}

/** 首页场景运营位（SceneSlotResp） */
export interface ISceneSlot {
  id: number
  type: 'solar_term' | 'audience'
  label: string
  title: string
  cta: string
  route: string
}

/** 首页运营位公开配置（HomeOperationSlotsResp） */
export interface IHomeOperationSlotsResp {
  kingkongSlots: IKingkongSlot[]
  sceneSlots: ISceneSlot[]
}

/** 公告/消息（AnnouncementResp） */
export interface IAnnouncement {
  id: string
  title: string
  content?: string
  type?: number
  time?: string
}
