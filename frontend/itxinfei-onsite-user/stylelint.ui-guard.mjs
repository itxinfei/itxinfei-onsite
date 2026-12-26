/**
 * UI 守卫层（本仓 DESIGN.md 是 UI 唯一真源，token 值见 src/style/tokens.scss）
 *
 * 让 DESIGN.md 里的 token 变成"写了就报错"：按「文件+规则+声明文本」生成指纹，
 * 基线内放行、新增即失败，门禁是 `pnpm ui:check`（scripts/ui-style.mjs）。
 *
 * 说明：原配置 extends 了 stylelint-config-prettier，但 stylelint 16+ 已删除
 * indentation / linebreaks 等排版规则，prettier 配置里这些条目会变成满屏
 * "Unknown rule" 假违规；这里不再 extends 它，规则集保持精简。
 */
export default {
  plugins: ["stylelint-declaration-strict-value"],
  overrides: [
    { files: ["**/*.vue"], customSyntax: "postcss-html" },
    { files: ["**/*.scss"], customSyntax: "postcss-scss" }
  ],
  rules: {
    "scale-unlimited/declaration-strict-value": [
      [
        "/color$/", "background", "fill", "stroke", "box-shadow", "border-radius", "font-size",
        "padding", "padding-top", "padding-right", "padding-bottom", "padding-left",
        "margin", "margin-top", "margin-right", "margin-bottom", "margin-left",
        "gap", "row-gap", "column-gap"
      ],
      {
        ignoreValues: ["transparent", "currentColor", "inherit", "none", "auto", "unset", "initial", "0", "0px", "100%", "50%"],
        severity: "warning",
        message: "禁止裸值：颜色 var(--color-*)、间距 var(--space-*)、圆角 var(--radius-*)、字号 var(--text-*)"
      }
    ],
    "declaration-no-important": [true, {
      severity: "warning",
      message: "不要用 !important：改用设计令牌或组件属性覆盖"
    }]
  },
  ignoreFiles: ["src/style/**", "src/styles/**", "node_modules/**", "dist/**", "unpackage/**", "**/*.min.css"]
};
