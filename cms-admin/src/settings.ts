import { LanguageEnum } from '@/enums/LanguageEnum';
import { NavTypeEnum } from '@/enums/NavTypeEnum';

const setting: DefaultSettings = {
  /**
   * 网页标题
   */
  title: import.meta.env.VITE_APP_TITLE,

  theme: '#78a7ff',

  /**
   * 侧边栏主题 theme-dark / theme-light
   */
  sideTheme: 'theme-dark',
  /**
   * 是否显示设置面板
   */
  showSettings: false,

  /**
   * 默认布局
   */
  navType: NavTypeEnum.LEFT,

  /**
   * 是否显示 tagsView
   */
  tagsView: true,

  /**
   * 是否显示标签图标
   */
  tagsIcon: false,

  /**
   * 是否固定头部
   */
  fixedHeader: true,

  /**
   * 是否显示 logo
   */
  sidebarLogo: true,

  /**
   * 是否启用动态标题
   */
  dynamicTitle: false,

  /**
   * 是否开启页面切换动画
   */
  animationEnable: false,

  /**
   * 是否暗黑模式
   */
  dark: false,

  /**
   * 默认语言
   */
  language: LanguageEnum.zh_CN,

  /**
   * 默认尺寸
   */
  size: 'default',

  /**
   * 默认布局缓存
   */
  layout: '',

  /**
   * 页面圆角大小
   */
  radiusBase: 18
};
export default setting;
