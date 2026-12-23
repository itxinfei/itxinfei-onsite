#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""生成 README 用的两张矢量图：系统架构图、订单主链路图。

用法：python build_diagrams.py
输出：同目录下 architecture.svg / order-flow.svg 及其发布用 PNG（宽度 1600/1200，README 展示宽度的 2 倍）。
SVG 只依赖中文字体（渲染 PNG 时由本机 Chrome 栅格化，不依赖阅读端字体）。
"""

import os
import subprocess

OUT = os.path.dirname(os.path.abspath(__file__))

# 只放免费可商用的字体：思源黑体（Noto Sans SC）优先，其次苹方 / 思源黑体别名；
# 渲染 PNG 由本机 Chrome 栅格化，本机已装 NotoSansSC-Regular.ttf。
FONT = "'Noto Sans SC','PingFang SC','Source Han Sans SC',sans-serif"

MINT = "#2BD79B"
MINT_SOFT = "#EAFBF4"
MINT_LINE = "#C6EEDC"
DEEP = "#084B39"
SUB = "#5E7A72"
WHITE = "#FFFFFF"
AMBER = "#F2A33C"
GRAY = "#B4C7C0"
PAGE = "#FFFFFF"


def esc(t):
    return t.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")


def tw(s, size):
    """估算串宽：全角字按 1em，半角按 0.55em。"""
    return sum(size if ord(c) > 127 else size * 0.55 for c in s)


def text(x, y, s, size=13, color=DEEP, weight="400", anchor="start", opacity=1):
    return (
        f'<text x="{x}" y="{y}" font-family="{FONT}" font-size="{size}" '
        f'font-weight="{weight}" fill="{color}" text-anchor="{anchor}" '
        f'opacity="{opacity}">{esc(s)}</text>'
    )


def rect(x, y, w, h, fill, stroke=None, r=10, dash=False, width=1.4):
    s = f'<rect x="{x}" y="{y}" width="{w}" height="{h}" rx="{r}" ry="{r}" fill="{fill}"'
    if stroke:
        s += f' stroke="{stroke}" stroke-width="{width}"'
    if dash:
        s += ' stroke-dasharray="6 5"'
    return s + " />"


def dot(x, y, color, r=4):
    return f'<circle cx="{x}" cy="{y}" r="{r}" fill="{color}" />'


def vline(x, y1, y2, color=MINT, w=2):
    """竖向连接线，末端带箭头。"""
    return (
        f'<line x1="{x}" y1="{y1}" x2="{x}" y2="{y2 - 9}" stroke="{color}" stroke-width="{w}" />'
        f'<polygon points="{x - 6},{y2 - 10} {x + 6},{y2 - 10} {x},{y2}" fill="{color}" />'
    )


def hline(x1, x2, y, color=MINT, w=2, left=False):
    """横向连接线，箭头方向由 left 控制。"""
    if left:
        return (
            f'<line x1="{x1 + 9}" y1="{y}" x2="{x2}" y2="{y}" stroke="{color}" stroke-width="{w}" />'
            f'<polygon points="{x1 + 10},{y - 6} {x1 + 10},{y + 6} {x1},{y}" fill="{color}" />'
        )
    return (
        f'<line x1="{x1}" y1="{y}" x2="{x2 - 9}" y2="{y}" stroke="{color}" stroke-width="{w}" />'
        f'<polygon points="{x2 - 10},{y - 6} {x2 - 10},{y + 6} {x2},{y}" fill="{color}" />'
    )


def svg_open(w, h):
    return (
        f'<svg xmlns="http://www.w3.org/2000/svg" width="{w}" height="{h}" '
        f'viewBox="0 0 {w} {h}" role="img">'
        f'<rect x="0" y="0" width="{w}" height="{h}" fill="{PAGE}" />'
    )


# ---------------------------------------------------------------- 架构图

def architecture():
    W, H = 1200, 800
    L, R = 48, 48
    inner_w = W - L - R
    out = [svg_open(W, H)]

    out.append(text(L, 52, "系统架构", 24, DEEP, "700"))
    out.append(text(L, 76, "模块化单体 · 四端接入 · 单部署单元", 12.5, SUB))

    # 客户端层
    clients = [
        ("用户端", "微信小程序 / H5", "uni-app · Vue 3 · TS", "M1 主场", MINT),
        ("技师端", "独立 App", "uni-app · Vue 3 · TS", "M2 启用", AMBER),
        ("商户端", "PC 后台", "Vue 3 · Element Plus", "M1 运营职能", MINT),
        ("运营端", "PC 后台", "Vue 3 · Element Plus", "M2 完整版", AMBER),
    ]
    gap = 22
    cw = (inner_w - gap * 3) / 4
    y0, ch = 100, 104
    for i, (name, form, stack, stage, color) in enumerate(clients):
        x = L + i * (cw + gap)
        out.append(rect(x, y0, cw, ch, "#FBFEFC", MINT_LINE))
        out.append(text(x + 20, y0 + 32, name, 16, DEEP, "700"))
        out.append(text(x + 20 + 54, y0 + 31, form, 12, SUB))
        out.append(text(x + 20, y0 + 56, stack, 11.5, SUB))
        out.append(dot(x + 24, y0 + 80, color, 3.5))
        out.append(text(x + 36, y0 + 84, stage, 11.5, SUB))

    # 客户端 → 接入层
    cy = y0 + ch
    out.append(vline(W / 2, cy + 6, cy + 44))
    out.append(text(W / 2 + 16, cy + 32, "HTTPS · JSON · Bearer Token", 11.5, SUB))

    # 接入层
    ay, ah = cy + 46, 96
    out.append(rect(L, ay, inner_w, ah, DEEP, None, r=12))
    out.append(text(L + 28, ay + 38, "接入层", 17, WHITE, "700"))
    out.append(text(L + 28, ay + 62, "Spring Boot 4.1.2 · 单部署单元 · :8080", 12, "#B7E6D5"))
    pills = ["/api/v1 统一前缀", "Sa-Token 鉴权", "统一响应体 + 错误码"]
    px = L + 300
    for p in pills:
        w = tw(p, 11.5) + 34
        out.append(rect(px, ay + 32, w, 32, "#0B5B45", "#2E7D65", r=16))
        out.append(text(px + w / 2, ay + 53, p, 11.5, "#D8F3E8", anchor="middle"))
        px += w + 14

    # 接入层 → 业务模块
    out.append(vline(W / 2, ay + ah + 4, ay + ah + 40))
    out.append(text(W / 2 + 16, ay + ah + 30, "领域服务调用", 11.5, SUB))
    out.append(text(L, ay + ah + 44, "业务模块", 15, DEEP, "700"))
    out.append(text(L + 86, ay + ah + 43, "Spring Modulith 强制边界 · 跨模块只走 api 包接口", 11.5, SUB))

    # 业务模块
    my = ay + ah + 54
    mh = 96
    modules = [
        ("认证", "auth", "已挂载", MINT),
        ("用户", "user", "已挂载", MINT),
        ("商户", "merchant", "在建", AMBER),
        ("订单", "order", "规划", GRAY),
        ("技师", "therapist", "规划", GRAY),
        ("财务", "finance", "规划", GRAY),
        ("内容", "content", "规划", GRAY),
    ]
    mgap = 14
    mw = (inner_w - mgap * 6) / 7
    for i, (cn, en, state, color) in enumerate(modules):
        x = L + i * (mw + mgap)
        out.append(rect(x, my, mw, mh, MINT_SOFT if color == MINT else "#FAFCFB", MINT_LINE))
        out.append(text(x + mw / 2, my + 38, cn, 16, DEEP, "700", "middle"))
        out.append(text(x + mw / 2, my + 58, en, 10.5, SUB, anchor="middle"))
        out.append(dot(x + mw / 2 - 22, my + 78, color, 3.5))
        out.append(text(x + mw / 2 - 12, my + 82, state, 10.5, SUB))

    # 业务模块 → 组件
    out.append(vline(W / 2, my + mh + 4, my + mh + 38))
    out.append(text(W / 2 + 16, my + mh + 28, "依赖注入", 11.5, SUB))

    # 技术组件
    ty = my + mh + 42
    th = 78
    comps = [
        ("MyBatis-Plus", "3.5.18"),
        ("Redisson", "4.8.0"),
        ("RocketMQ", "5.3.1 客户端"),
        ("MinIO", "S3 协议"),
        ("XXL-Job", "2.4.1 执行器"),
        ("springdoc", "3.2.0"),
    ]
    cgap = 14
    cw2 = (inner_w - cgap * 5) / 6
    out.append(text(L, ty - 12, "技术组件（itxinfei-onsite-starter 薄封装）", 12.5, DEEP, "700"))
    for i, (a, b) in enumerate(comps):
        x = L + i * (cw2 + cgap)
        out.append(rect(x, ty, cw2, th, "#F7FCFA", MINT_LINE, r=9))
        out.append(text(x + cw2 / 2, ty + 34, a, 13, DEEP, "700", "middle"))
        out.append(text(x + cw2 / 2, ty + 56, b, 11, SUB, anchor="middle"))

    # 组件 → 基础设施
    out.append(vline(W / 2, ty + th + 4, ty + th + 36))

    # 基础设施
    iy = ty + th + 40
    ih = 92
    infras = [
        ("MySQL 8.0", "Flyway 迁移 · 金额分", "3306"),
        ("Redis 7.x", "缓存 / 锁 / GEO 派单", "6379"),
        ("RocketMQ", "事务消息 · 定时消息", "9876 / 10911"),
        ("MinIO", "图片与证件对象存储", "9100 / 9101"),
        ("XXL-Job", "超时取消 / 对账扫描", "8088"),
        ("Docker Compose", "dev 环境一键编排", "deploy/"),
    ]
    iw = (inner_w - cgap * 5) / 6
    for i, (a, b, port) in enumerate(infras):
        x = L + i * (iw + cgap)
        out.append(rect(x, iy, iw, ih, WHITE, "#DCEFE6", r=9))
        out.append(text(x + iw / 2, iy + 34, a, 13.5, DEEP, "700", "middle"))
        out.append(text(x + iw / 2, iy + 56, b, 10.5, SUB, anchor="middle"))
        out.append(text(x + iw / 2, iy + 76, port, 10.5, "#3FAE8C", anchor="middle"))

    out.append(text(L, H - 22, "一期为模块化单体，网关、注册中心、分布式事务与微服务拆分属 M4 规划；后端按业务域分包，边界由单测校验。", 11.5, SUB))
    out.append("</svg>")
    return "".join(out)


# ------------------------------------------------------------ 订单主链路

def order_flow():
    W, H = 1200, 600
    L = 48
    inner_w = W - 96
    out = [svg_open(W, H)]

    out.append(text(L, 52, "订单主链路", 24, DEEP, "700"))
    out.append(text(L, 76, "从用户下单到结算售后的完整流转，支付在 M1 为 Mock 通道", 12.5, SUB))

    steps = [
        ("定位选人", "用户端 · 小程序", "LBS 就近技师、筛选排序"),
        ("费用试算", "用户端", "时长 / 加钟 / 优惠合并计价"),
        ("下单支付", "用户端 · 服务端", "预支付 + 回调（M1 Mock）"),
        ("商户派单", "商户端", "指派 / 改派，超时兜底"),
        ("上门履约", "技师侧", "到达、服务开始、过程留痕"),
        ("完成服务", "服务端", "服务结束、金额确认"),
        ("结算分账", "服务端 · 财务", "T+1 结算，M2 接收付通"),
        ("评价售后", "用户端 · 客服", "评价、工单、退款处理"),
    ]

    gap = 30
    cw = (inner_w - gap * 3) / 4
    ch = 116
    row1_y, row2_y = 110, 300

    def draw_card(idx, cx, cy):
        name, owner, detail = steps[idx]
        num = idx + 1
        out.append(rect(cx, cy, cw, ch, "#FBFEFC", MINT_LINE, r=11))
        out.append(f'<circle cx="{cx + 26}" cy="{cy + 28}" r="14" fill="{MINT}" />')
        out.append(text(cx + 26, cy + 33, str(num), 13, WHITE, "700", "middle"))
        out.append(text(cx + 50, cy + 33, name, 16, DEEP, "700"))
        out.append(text(cx + 20, cy + 68, owner, 11, MINT if idx % 2 == 0 else SUB, "700" if idx % 2 else "400"))
        out.append(text(cx + 20, cy + 90, detail, 11, SUB))

    for i in range(4):
        draw_card(i, L + i * (cw + gap), row1_y)
    for i in range(4):
        draw_card(i + 4, L + i * (cw + gap), row2_y)

    # 行内箭头：第一行向右
    for i in range(3):
        x_end = L + i * (cw + gap) + cw
        out.append(hline(x_end, x_end + gap, row1_y + ch / 2))
    # 第一行末端折返到第二行末端
    x_right = L + 3 * (cw + gap) + cw / 2
    out.append(vline(x_right, row1_y + ch + 6, row2_y - 6))
    # 第二行箭头向左，只在卡片之间的间隙里走
    for i in range(3):
        x_from = L + (i + 1) * (cw + gap)
        x_to = L + i * (cw + gap) + cw
        out.append(hline(x_from, x_to, row2_y + ch / 2, left=True))

    # 底部说明
    ny = row2_y + ch + 44
    out.append(rect(L, ny, inner_w, 78, MINT_SOFT, MINT_LINE, r=10))
    out.append(text(L + 24, ny + 32, "状态机驱动", 13, DEEP, "700"))
    out.append(text(L + 24, ny + 56, "每次状态迁移写留痕表；非法流转直接拒绝，不做隐式跳转。", 11.5, SUB))
    out.append(text(W / 2 + 20, ny + 32, "M1 边界", 13, DEEP, "700"))
    out.append(text(W / 2 + 20, ny + 56, "支付走 Mock，技师端操作由商户后台代行；真实分账与独立技师 App 属 M2。", 11.5, SUB))

    out.append("</svg>")
    return "".join(out)


# ---------------------------------------------------------------- 渲染

HTML = """<!doctype html>
<html><head><meta charset="utf-8">
<style>html,body{margin:0;padding:0;background:#fff}img{display:block}</style>
</head><body><img src="__SRC__" width="__W__" height="__H__"></body></html>
"""


def render_png(svg_name, w, h, scale=2):
    html_path = os.path.join(OUT, "_render.html")
    png_path = os.path.join(OUT, svg_name.replace(".svg", ".png"))
    with open(html_path, "w", encoding="utf-8") as f:
        f.write(HTML.replace("__SRC__", svg_name).replace("__W__", str(w)).replace("__H__", str(h)))
    chrome = r"C:\Program Files\Google\Chrome\Application\chrome.exe"
    subprocess.run(
        [
            chrome,
            "--headless",
            "--disable-gpu",
            "--hide-scrollbars",
            "--force-device-scale-factor=%s" % round(scale, 3),
            "--window-size=%d,%d" % (w, h),
            "--screenshot=%s" % png_path,
            "file:///%s" % os.path.join(OUT, html_path).replace("\\", "/"),
        ],
        check=True,
        stdout=subprocess.DEVNULL,
        stderr=subprocess.DEVNULL,
        timeout=120,
    )
    os.remove(html_path)
    return png_path


def main():
    targets = [("architecture.svg", architecture(), 1200, 800, 4 / 3),
               ("order-flow.svg", order_flow(), 1200, 600, 1)]
    for name, body, w, h, scale in targets:
        with open(os.path.join(OUT, name), "w", encoding="utf-8") as f:
            f.write(body)
        png = render_png(name, w, h, scale)
        print("ok", name, os.path.getsize(os.path.join(OUT, name)))
        print("ok", os.path.basename(png), os.path.getsize(png))


if __name__ == "__main__":
    main()
