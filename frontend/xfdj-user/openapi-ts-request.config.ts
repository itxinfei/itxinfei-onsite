// unibest 脚手架自带的 OpenAPI 代码生成配置，原指向作者部署在 Laf 云函数上的演示 JSON：
//   https://ukw0y1.laf.run/unibest-opapi-test.json（只含 /user/listAll、/user/info 两个假接口）
// 与本项目接口无关。本项目请求代码在 src/api/ 手写维护，不跑代码生成，故整块停用。
//
// 需要启用时：取消下面的注释，把 schemaPath 换成自己的 Swagger JSON
// （Springdoc 默认 http://<后端>/v3/api-docs），并把 serversPath 改成 ./src/api；
// 注意生成物会与手写文件冲突，建议先输出到临时目录比对。
//
// import { defineConfig } from 'openapi-ts-request'
// export default defineConfig([
//   {
//     describe: 'unibest-openapi-test',
//     schemaPath: 'https://ukw0y1.laf.run/unibest-opapi-test.json',
//     serversPath: './src/service',
//     requestLibPath: `import request from '@/http/vue-query';\n import { CustomRequestOptions_ } from '@/http/types';`,
//     requestOptionsType: 'CustomRequestOptions_',
//     isGenReactQuery: false,
//     reactQueryMode: 'vue',
//     isGenJavaScript: false,
//   },
// ])
