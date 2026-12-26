/* eslint-disable no-console -- 构建/运维脚本（Node 侧），日志为正常输出；no-console 红线只约束运行时 src/ */
import path from 'node:path'
import process from 'node:process'
import { readFileSync, writeFileSync, mkdirSync } from 'node:fs'
import { fileURLToPath, URL } from 'node:url'
import { parseJson } from '@dcloudio/uni-cli-shared/dist/json/json.js'
import Uni from '@uni-helper/plugin-uni'
import { isMpWeixin } from '@uni-helper/uni-env'
import UniComponents from '@uni-helper/vite-plugin-uni-components'
// @see https://uni-helper.js.org/vite-plugin-uni-layouts
import UniLayouts from '@uni-helper/vite-plugin-uni-layouts'
// @see https://github.com/uni-helper/vite-plugin-uni-manifest
import UniManifest from '@uni-helper/vite-plugin-uni-manifest'
// @see https://uni-helper.js.org/vite-plugin-uni-pages
import UniPages from '@uni-helper/vite-plugin-uni-pages'
import { WotResolver } from './wot-ui-resolver'
// @see https://github.com/uni-helper/vite-plugin-uni-platform
// 需要与 @uni-helper/vite-plugin-uni-pages 插件一起使用
import UniPlatform from '@uni-helper/vite-plugin-uni-platform'

/**
 * 分包优化、模块异步跨包调用、组件异步跨包引用
 * @see https://github.com/uni-ku/bundle-optimizer
 */
import UniOptimization from '@uni-ku/bundle-optimizer'
// https://github.com/uni-ku/root
import UniKuRoot from '@uni-ku/root'
import dayjs from 'dayjs'
import { visualizer } from 'rollup-plugin-visualizer'
import UnoCSS from 'unocss/vite'
import AutoImport from 'unplugin-auto-import/vite'
import { defineConfig, loadEnv } from 'vite'
import ViteRestart from 'vite-plugin-restart'
/**
 * 自动生成vite的define配置的类型声明文件
 * @see https://npmx.dev/package/vite-plugin-define-types-dts
 */
import { defineTypesPlugin } from 'vite-plugin-define-types-dts'
import openDevTools from './scripts/open-dev-tools'
import vitePluginEruda from './scripts/vite-plugin-eruda'
import { createCopyNativeResourcesPlugin } from './vite-plugins/copy-native-resources'
import syncManifestPlugin from './vite-plugins/sync-manifest-plugins'

const pkg = JSON.parse(readFileSync(fileURLToPath(new URL('./package.json', import.meta.url)), 'utf8'))

// https://vitejs.dev/config/
export default defineConfig(({ command, mode }) => {
  // @see https://unocss.dev/
  // const UnoCSS = (await import('unocss/vite')).default
  // console.log(mode === process.env.NODE_ENV) // true

  // mode: 区分生产环境还是开发环境
  console.log('command, mode -> ', command, mode)
  // pnpm dev:h5 时得到 => serve development
  // pnpm build:h5 时得到 => build production
  // pnpm dev:mp-weixin 时得到 => build development (注意区别，command为build)
  // pnpm build:mp-weixin 时得到 => build production
  // pnpm dev:app 时得到 => build development (注意区别，command为build)
  // pnpm build:app 时得到 => build production
  // dev 和 build 命令可以分别使用 .env.development 和 .env.production 的环境变量
  // 非 H5 端 dev 也是 build command，最终加载哪个 env 文件以实际 mode 为准。

  const { UNI_PLATFORM, SKIP_OPEN_DEVTOOLS } = process.env
  console.log('UNI_PLATFORM -> ', UNI_PLATFORM) // 得到 mp-weixin, h5, app 等

  const envDir = path.resolve(process.cwd(), 'env')
  const env = loadEnv(mode, envDir)
  const localEnv = loadEnv(mode, envDir, '')
  const {
    VITE_APP_PORT,
    VITE_SERVER_BASEURL,
    VITE_APP_TITLE,
    VITE_DELETE_CONSOLE,
    VITE_APP_PUBLIC_BASE,
    VITE_APP_PROXY_ENABLE,
    VITE_APP_PROXY_PREFIX,
    VITE_COPY_NATIVE_RES_ENABLE,
  } = env
  const { WECHAT_DEVTOOLS_CLI_PATH } = localEnv
  console.log('环境变量 env -> ', env)

  // 代理开关：VITE_APP_PROXY_ENABLE 缺失或非合法 JSON 时回退 false，
  // 避免 JSON.parse('undefined') 抛错阻断 dev 启动（不改变正常配置下的代理行为）。
  const proxyEnabled = (() => {
    if (!VITE_APP_PROXY_ENABLE)
      return false
    try {
      return Boolean(JSON.parse(VITE_APP_PROXY_ENABLE))
    }
    catch {
      return false
    }
  })()

  return defineConfig({
    envDir: './env', // 自定义env目录
    base: VITE_APP_PUBLIC_BASE,
    plugins: [
      // Vite 8(Rolldown) 不再为 `.json` 模块生成具名导出，`import { pages, subPackages } from '@/pages.json'`
      // 会被 Rolldown 静默外部化导致构建失败。改为：buildStart 用 parseJson（含 uni 条件编译预处理）把
      // src/pages.json 生成为 ESM 模块；transform 把导入改写为 `\0onsite-pages-json` 虚拟 id；
      // resolveId/load 提供该虚拟模块。全程只依赖工程配置与 @dcloudio/uni-cli-shared，不改业务源码。
      {
        name: 'onsite-pages-json-esm',
        enforce: 'pre',
        buildStart() {
          const realPath = path.join(process.cwd(), 'src', 'pages.json')
          const obj = parseJson(readFileSync(realPath, 'utf8'), true, realPath)
          const keys = Object.keys(obj).filter(k => /^[A-Za-z_$][\w$]*$/.test(k))
          const code = [
            `const __json = ${JSON.stringify(obj)};`,
            ...keys.map(k => `export const ${k} = __json[${JSON.stringify(k)}];`),
            'export default __json;',
          ].join('\n')
          const outDir = path.join(process.cwd(), 'node_modules', '.cache', 'onsite')
          mkdirSync(outDir, { recursive: true })
          writeFileSync(path.join(outDir, 'pages-json.js'), code)
        },
        resolveId(source: string) {
          if (/^\0?onsite-pages-json(\.\w+)?$/.test(source)) {
            return '\0onsite-pages-json'
          }
        },
        load(id: string) {
          if (/^\0?onsite-pages-json(\.\w+)?$/.test(id)) {
            const file = path.join(process.cwd(), 'node_modules', '.cache', 'onsite', 'pages-json.js')
            return { code: readFileSync(file, 'utf8'), moduleType: 'js' }
          }
        },
        transform(code: string, id: string) {
          if (id.includes('\0') || !code.includes('@/pages.json')) {
            return
          }
          return code.replace(/@\/pages\.json/g, '\0onsite-pages-json')
        },
      },
      // UniXXX 需要在 Uni 之前引入
      UniLayouts({
        dts: 'src/types/uni-layouts.d.ts',
      }),
      UniPlatform(),
      UniManifest(),
      UniComponents({
        extensions: ['vue'],
        deep: true, // 是否递归扫描子目录，
        directoryAsNamespace: false, // 是否把目录名作为命名空间前缀，true 时组件名为 目录名+组件名，
        dts: 'src/types/components.d.ts', // 自动生成的组件类型声明文件路径（用于 TypeScript 支持）
        resolvers: [WotResolver()],
      }),
      UniPages({
        // _components/** 是页面私有子组件，不是页面：不加这条会生成 88 条空路由页
        // （构建产物多 88 个页面入口，误跳转会落到空白页）。
        exclude: ['**/components/**/**.*', '**/sections/**/**.*', '**/_components/**/**.*'],
        // pages 目录为 src/pages，分包目录不能配置在pages目录下！！
        // 是个数组，可以配置多个，但是不能为pages里面的目录！！
        // "src/pages-demo" 是unibest demo 预留的，方便后续插入demo示例
        subPackages: ['src/pages-demo'],
        dts: 'src/types/uni-pages.d.ts',
      }),
      // UniOptimization 插件需要 page.json 文件，故应在 UniPages 插件之后执行
      UniOptimization({
        enable: isMpWeixin,
        dts: {
          base: 'src/types',
        },
        logger: false,
      }),
      // 若存在改变 pages.json 的插件，请将 UniKuRoot 放置其后
      UniKuRoot({
        excludePages: ['**/components/**/**.*', '**/sections/**/**.*', '**/_components/**/**.*'],
      }),
      Uni(),
      {
        // 临时解决 dcloudio 官方的 @dcloudio/uni-mp-compiler 出现的编译 BUG
        // 参考 github issue: https://github.com/dcloudio/uni-app/issues/4952
        // 自定义插件禁用 vite:vue 插件的 devToolsEnabled，强制编译 vue 模板时 inline 为 true
        name: 'fix-vite-plugin-vue',
        configResolved(config) {
          const plugin = config.plugins.find(p => p.name === 'vite:vue')
          if (plugin && plugin.api && plugin.api.options) {
            plugin.api.options.devToolsEnabled = false
          }
        },
      },
      UnoCSS(),
      AutoImport({
        imports: ['vue', 'uni-app'],
        dts: 'src/types/auto-import.d.ts',
        dirs: ['src/hooks'], // 自动导入 hooks
        vueTemplate: true, // default false
      }),
      ViteRestart({
        // 通过这个插件，在修改vite.config.js文件则不需要重新运行也生效配置
        restart: ['vite.config.js'],
      }),
      // h5环境增加 BUILD_TIME 和 BUILD_BRANCH
      UNI_PLATFORM === 'h5' && {
        name: 'html-transform',
        transformIndexHtml(html) {
          return html
            .replace('%BUILD_TIME%', dayjs().format('YYYY-MM-DD HH:mm:ss'))
            .replace('%VITE_APP_TITLE%', VITE_APP_TITLE)
        },
      },
      // 打包体积分析（rollup-plugin-visualizer）：h5 + 生产环境才生成报告。
      // open 改为按需：默认不弹浏览器（原 open:true 每次生产构建都强开 stats.html）；
      // 需要看报告时显式开启：ANALYZE=1 pnpm build:h5:prod
      UNI_PLATFORM === 'h5'
      && mode === 'production'
      && visualizer({
        filename: './node_modules/.cache/visualizer/stats.html',
        open: process.env.ANALYZE === '1',
        gzipSize: true,
        brotliSize: true,
      }),
      // 原生插件资源复制插件 - 仅在 app 平台且启用时生效
      createCopyNativeResourcesPlugin(
        UNI_PLATFORM === 'app' && VITE_COPY_NATIVE_RES_ENABLE === 'true',
        {
          verbose: mode === 'development', // 开发模式显示详细日志
        },
      ),
      syncManifestPlugin(),
      // eruda 悬浮球会遮挡底部 tabbar / 页面，默认关闭；需要调试时 ERUDA=1 pnpm dev:h5
      vitePluginEruda({
        open: UNI_PLATFORM === 'h5' && mode === 'development' && process.env.ERUDA === '1',
      }),
      // 自动打开开发者工具插件 (必须修改 .env 文件中的 VITE_WX_APPID)
      // 上传时通过 SKIP_OPEN_DEVTOOLS=true 跳过
      SKIP_OPEN_DEVTOOLS !== 'true' && openDevTools({
        mode,
        wechatDevtoolsCliPath: WECHAT_DEVTOOLS_CLI_PATH,
      }),
      // 自动生成vite的define配置的类型声明文件
      // outputPath: 声明文件的输出路径
      // apply: 插件生效阶段 可选serve或build (默认值：serve 开发环境)
      // 具体参考：https://npmx.dev/package/vite-plugin-define-types-dts#user-content-api
      defineTypesPlugin({
        outputPath: 'src/types/auto-vite-define-types.d.ts',
      }),
    ],
    define: {
      __VITE_APP_PROXY__: VITE_APP_PROXY_ENABLE,
      // 版本号从 package.json 注入（与样板一致，避免在源码里 import JSON）
      __APP_VERSION__: JSON.stringify(pkg.version),
    },
    css: {
      postcss: {
        plugins: [
          // autoprefixer({
          //   // 指定目标浏览器
          //   overrideBrowserslist: ['> 1%', 'last 2 versions'],
          // }),
        ],
      },
    },

    resolve: {
      alias: {
        '@': path.join(process.cwd(), './src'),
        '@img': path.join(process.cwd(), './src/static/images'),
      },
    },
    server: {
      host: '0.0.0.0',
      hmr: true,
      port: Number.parseInt(VITE_APP_PORT, 10),
      // 仅 H5 端生效，其他端不生效（其他端走build，不走devServer)
      proxy: proxyEnabled
        ? {
            [VITE_APP_PROXY_PREFIX]: {
              target: VITE_SERVER_BASEURL,
              changeOrigin: true,
              // 后端有/api前缀则不做处理，没有则需要去掉
              rewrite: path =>
                path.replace(new RegExp(`^${VITE_APP_PROXY_PREFIX}`), ''),
            },
          }
        : undefined,
    },
    esbuild: {
      drop: VITE_DELETE_CONSOLE === 'true' ? ['console', 'debugger'] : [],
    },
    build: {
      sourcemap: false,
      // 方便非h5端调试
      // sourcemap: VITE_SHOW_SOURCEMAP === 'true', // 默认是false
      target: 'es6',
      // 开发环境不用压缩
      minify: mode === 'development' ? false : 'esbuild',
    },
  })
})
